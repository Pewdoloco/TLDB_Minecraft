package pewdoloco.tldb;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class RailwayRam {
    private static final float SIDE_DAMAGE = 16.0f;
    private static final float FORWARD_DAMAGE = 100.0f;
    private static final int HIT_INTERVAL = 20;
    private static final double CLEARANCE = 0.002;
    private static final Map<Mob, Contact> contacts = new WeakHashMap<>();

    private record Contact(long tick, long nextHit) {}

    private RailwayRam() {}

    public static void clearAhead(AbstractMinecart cart, ServerLevel level, Vec3 movement) {
        if (movement.horizontalDistanceSqr() < 1.0e-8 || !active(cart, level)) return;

        Vec3 direction = movement.multiply(1, 0, 1).normalize();
        Vec3 sideways = new Vec3(-direction.z, 0, direction.x);
        AABB box = cart.getBoundingBox();
        AABB nextBox = box.move(movement);
        var forward = new ArrayList<Mob>();
        double distance = 0;
        for (Mob mob : ahead(level, box, movement, direction)) {
            if (shoveAside(level, mob, nextBox, sideways)) {
                hit(level, mob, false);
            } else {
                forward.add(mob);
                distance = Math.max(distance, edge(nextBox, direction, true)
                        - edge(mob.getBoundingBox(), direction, false) + CLEARANCE);
            }
        }
        if (!forward.isEmpty()) pushCrowd(level, forward, direction, Math.min(distance, 1.5));
    }

    public static boolean handlesContact(AbstractMinecart cart, Entity other) {
        return other instanceof Mob mob && eligible(mob) && cart.level() instanceof ServerLevel level && active(cart, level);
    }

    private static boolean active(AbstractMinecart cart, ServerLevel level) {
        var engine = RailwayCouplings.trainEngine(cart, level);
        return engine != null && RailwayArmor.active(engine, level);
    }

    private static boolean eligible(Mob mob) {
        return mob instanceof Enemy && !(mob instanceof NeutralMob)
                && mob.isAlive() && !mob.isPassenger() && !mob.isVehicle();
    }

    private static List<Mob> ahead(ServerLevel level, AABB box, Vec3 movement, Vec3 direction) {
        double center = box.getCenter().dot(direction);
        return level.getEntitiesOfClass(Mob.class, box.expandTowards(movement).inflate(CLEARANCE),
                mob -> eligible(mob) && mob.getBoundingBox().getCenter().dot(direction) > center);
    }

    private static boolean shoveAside(ServerLevel level, Mob mob, AABB cart, Vec3 sideways) {
        AABB box = mob.getBoundingBox();
        double positive = edge(cart, sideways, true) - edge(box, sideways, false) + CLEARANCE;
        double negative = edge(box, sideways, true) - edge(cart, sideways, false) + CLEARANCE;
        Vec3 first = positive <= negative ? sideways.scale(positive) : sideways.scale(-negative);
        if (trySide(level, mob, first)) return true;
        box = mob.getBoundingBox();
        double opposite = positive <= negative
                ? edge(cart, sideways, false) - edge(box, sideways, true) - CLEARANCE
                : edge(cart, sideways, true) - edge(box, sideways, false) + CLEARANCE;
        return trySide(level, mob, sideways.scale(opposite));
    }

    private static boolean trySide(ServerLevel level, Mob mob, Vec3 step) {
        AABB box = mob.getBoundingBox();
        if (step.horizontalDistanceSqr() > 2.25 || !level.getWorldBorder().isWithinBounds(box.move(step))
                || level.getBlockCollisions(mob, box.expandTowards(step)).iterator().hasNext()) return false;
        Vec3 previous = mob.position();
        mob.move(MoverType.SELF, step);
        if (mob.position().subtract(previous).subtract(step).horizontalDistanceSqr() > 0.0001) return false;
        mob.push(step.x * 0.22, 0.05, step.z * 0.22);
        return true;
    }

    private static void pushCrowd(ServerLevel level, List<Mob> crowd, Vec3 direction, double distance) {
        Vec3 step = direction.scale(distance);
        var affected = new HashSet<>(crowd);
        for (int i = 0; i < crowd.size(); i++) {
            for (Mob neighbor : ahead(level, crowd.get(i).getBoundingBox(), step, direction)) {
                if (affected.add(neighbor)) crowd.add(neighbor);
            }
        }
        // Move the leading mobs first so those behind can use the space they actually cleared.
        crowd.sort(Comparator.<Mob>comparingDouble(mob -> mob.position().dot(direction)).reversed());
        for (Mob mob : crowd) {
            AABB box = mob.getBoundingBox();
            double space = distance;
            double nose = edge(box, direction, true);
            for (Mob neighbor : ahead(level, box, step, direction)) {
                space = Math.min(space, edge(neighbor.getBoundingBox(), direction, false) - nose);
            }
            Vec3 push = direction.scale(Math.max(0, space));
            if (space > 1.0e-6 && level.getWorldBorder().isWithinBounds(box.move(push))) {
                mob.move(MoverType.SELF, push);
            }
            hit(level, mob, true);
        }
    }

    private static double edge(AABB box, Vec3 axis, boolean front) {
        double radius = (box.getXsize() * Math.abs(axis.x) + box.getZsize() * Math.abs(axis.z)) * 0.5;
        return box.getCenter().dot(axis) + (front ? radius : -radius);
    }

    private static void hit(ServerLevel level, Mob mob, boolean forward) {
        long tick = level.getGameTime();
        Contact previous = contacts.get(mob);
        if (previous != null && tick - previous.tick() < HIT_INTERVAL && (!forward || tick < previous.nextHit())) {
            contacts.put(mob, new Contact(tick, previous.nextHit()));
            return;
        }
        contacts.put(mob, new Contact(tick, tick + HIT_INTERVAL));
        var sources = level.damageSources();
        float damage = forward ? FORWARD_DAMAGE : SIDE_DAMAGE;
        float before = mob.getHealth();
        mob.hurt(forward ? sources.cramming() : sources.flyIntoWall(), damage);
        if (mob.getTags().contains("tldb.test11.railway_mob")) {
            Dev.log(level.getServer(), "[tldb railway] {}: {} ({} HP → {} HP, удар {})",
                    mob.getName().getString(), forward ? "толчок вперёд" : "отталкивание", before, mob.getHealth(), damage);
        }
    }
}
