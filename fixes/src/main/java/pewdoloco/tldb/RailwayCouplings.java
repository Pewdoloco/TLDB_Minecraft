package pewdoloco.tldb;

import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.Minecart;
import net.minecraft.world.entity.vehicle.MinecartChest;
import net.minecraft.world.entity.vehicle.MinecartFurnace;
import net.minecraft.world.entity.vehicle.MinecartHopper;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.Vec3;

public final class RailwayCouplings {
    private static final int MAX_TRAIN = 5;
    private static final double COUPLING_RANGE_SQ = 2.5 * 2.5;
    private static final double RUNNING_RANGE_SQ = 4.0 * 4.0;
    private static final double STRAIN_LIMIT = 3.5;
    private static final double COUPLED_GAP = 1.2;
    private static final Map<ServerPlayer, UUID> selected = new WeakHashMap<>();
    private static final Map<AbstractMinecart, WeakReference<RailwayChainDisplay>> chains = new WeakHashMap<>();
    private static final Map<MinecartFurnace, ObstructionCheck> obstructions = new WeakHashMap<>();

    private record RailStep(BlockPos position, Direction firstDirection, int depth) {}
    private record ObstructionCheck(long tick, boolean tightTurn) {}

    private RailwayCouplings() {}

    public static boolean supports(AbstractMinecart cart) {
        return cart instanceof Minecart || cart instanceof MinecartFurnace
                || cart instanceof MinecartChest || cart instanceof MinecartHopper;
    }

    public static void interact(ServerPlayer player, ServerLevel level, AbstractMinecart cart) {
        if (!GameplayModules.enabled(level, "#railway")) {
            refuseCoupling(player, null, cart, "Сцепка отключена на сервере.");
            return;
        }
        if (!player.isShiftKeyDown()) {
            refuseCoupling(player, null, cart, "Для сцепки присядь и нажми ПКМ с цепью.");
            return;
        }
        if (!supports(cart)) {
            refuseCoupling(player, null, cart, "Этот тип вагонетки не поддерживает сцепку.");
            return;
        }
        UUID previous = selected.remove(player);
        AbstractMinecart first = find(level, previous);
        RailwayLinks links = RailwayLinks.in(level);
        if (first == null) {
            selected.put(player, cart.getUUID());
            String prefix = previous == null ? "Выбрана: " : "Прежняя вагонетка недоступна · выбрана: ";
            RailwayNotices.coupling(player, Component.literal(prefix).append(cart.getName())
                    .append(" · ПКМ по следующей с цепью"));
            return;
        }
        if (first == cart) {
            UUID ahead = links.ahead(cart.getUUID());
            UUID behind = links.behind(cart.getUUID());
            boolean detached = find(level, ahead) == null && links.disconnect(ahead, cart.getUUID());
            detached |= find(level, behind) == null && links.disconnect(cart.getUUID(), behind);
            message(player, detached ? "Связь с недоступной вагонеткой снята." : "Выбор вагонетки снят.");
            return;
        }
        UUID front = first.getUUID();
        UUID rear = cart.getUUID();
        if (links.disconnect(front, rear) || links.disconnect(rear, front)) {
            message(player, "Вагонетка отцеплена.");
            return;
        }
        if (!onTrack(level, first.getCurrentRailPosition()) || !onTrack(level, cart.getCurrentRailPosition())) {
            refuseCoupling(player, first, cart, "Одна из вагонеток стоит вне рельсов.");
            return;
        }
        if (first.distanceToSqr(cart) > COUPLING_RANGE_SQ) {
            refuseCoupling(player, first, cart, "Вагонетки дальше 2,5 блока друг от друга.");
            return;
        }
        if (pullDirection(level, cart, first) == null) {
            refuseCoupling(player, first, cart, "Между вагонетками нет непрерывного пути по рельсам.");
            return;
        }
        if (cart instanceof MinecartFurnace) {
            refuseCoupling(player, first, cart, "Локомотив ставится во главе. Выбери его первым.");
            return;
        }
        if (links.behind(front) != null || links.ahead(rear) != null) {
            refuseCoupling(player, first, cart, "Точка сцепки занята. Выбери хвост переднего состава, затем голову заднего.");
            return;
        }
        int length = 2;
        for (UUID part = links.ahead(front); part != null; part = links.ahead(part)) {
            if (part.equals(rear)) {
                refuseCoupling(player, first, cart, "Состав нельзя замкнуть в кольцо.");
                return;
            }
            length++;
        }
        for (UUID part = links.behind(rear); part != null; part = links.behind(part)) {
            length++;
        }
        if (length > MAX_TRAIN) {
            refuseCoupling(player, first, cart, "В составе может быть до " + MAX_TRAIN + " вагонеток.");
            return;
        }
        if (!links.connect(front, rear)) {
            refuseCoupling(player, first, cart, "Не удалось сохранить сцепку. Выбери пару заново.");
            return;
        }
        showChain(level, first, cart);
        RailwayNotices.coupling(player, first.getName().copy().append(" → ")
                .append(cart.getName()).append(" · вагонов: " + length));
    }

    private static void refuseCoupling(ServerPlayer player, AbstractMinecart first, AbstractMinecart second, String reason) {
        message(player, "Сцепка · " + reason);
        Dev.log(player.getServer(), "[tldb railway] отказ сцепки {} → {} ({}): {}", first == null ? "—" : first.position(),
                second.position(), second.getType(), reason);
    }

    /** Применяется перед движением ведомой, чтобы сервер не оставлял её позади на поворотах. */
    public static void pull(AbstractMinecart cart, ServerLevel level) {
        if (!GameplayModules.enabled(level, "#railway")) return;
        RailwayLinks links = RailwayLinks.in(level);
        UUID leaderId = links.ahead(cart.getUUID());
        if (leaderId == null) return;
        AbstractMinecart leader = find(level, leaderId);
        if (leader == null) {
            stopHorizontal(cart);
            return;
        }
        AbstractMinecart head = find(level, trainHead(links, leaderId));
        if (head instanceof MinecartFurnace engine && blockedByTightTurn(engine, level)) {
            if (cart.distanceToSqr(leader) <= RUNNING_RANGE_SQ) showChain(level, leader, cart);
            stopHorizontal(cart);
            return;
        }
        if (cart.distanceToSqr(leader) > RUNNING_RANGE_SQ) {
            logTestSeparation(level, leader, cart, "разошлись дальше 4 блоков");
            breakLink(level, links, leaderId, cart.getUUID(), "вагоны разошлись дальше 4 блоков");
            return;
        }
        Vec3 direction = pullDirection(level, cart, leader);
        if (direction == null) {
            logTestSeparation(level, leader, cart, "не найден общий путь");
            breakLink(level, links, leaderId, cart.getUUID(), "вагонетки больше не на одном пути");
            return;
        }
        showChain(level, leader, cart);
        if (head == null || (head instanceof MinecartFurnace engine
                && (manuallyParked(engine, level) || !trainLoaded(engine, level)))) {
            stopHorizontal(cart);
            return;
        }
        boolean stopped = brakingRail(level, head.getCurrentRailPosition());
        Vec3 headVelocity = head.getDeltaMovement();
        double gap = cart.distanceTo(leader);
        double error = gap - COUPLED_GAP;
        if (error < -0.04) {
            cart.setDeltaMovement(direction.scale(Math.max(-0.20, error)).add(0, cart.getDeltaMovement().y, 0));
        } else if (brakingRail(level, cart.getCurrentRailPosition())) {
            stopHorizontal(cart);
        } else {
            double speed = Math.min(0.50, Math.min(error, stopped ? 0.10 : headVelocity.horizontalDistance() + 0.10));
            cart.setDeltaMovement(direction.scale(Math.max(0, speed)).add(0, cart.getDeltaMovement().y, 0));
        }
    }

    private static void logTestSeparation(ServerLevel level, AbstractMinecart front, AbstractMinecart rear, String reason) {
        if (rear.getTags().contains("tldb.test11") && front.getTags().contains("tldb.test11")) {
            Dev.log(level.getServer(), "[tldb railway] сцепка {} ({}) → {} ({}): {}", front.getType(),
                    front.position(), rear.getType(), rear.position(), reason);
        }
    }

    public static boolean towing(AbstractMinecart cart, ServerLevel level) {
        RailwayLinks links = RailwayLinks.in(level);
        UUID id = cart.getUUID();
        return links.ahead(id) == null && links.behind(id) != null;
    }

    public static Vec3 limitStretch(AbstractMinecart cart, ServerLevel level, Vec3 movement) {
        if (!GameplayModules.enabled(level, "#railway_protection") || movement.horizontalDistanceSqr() < 1.0e-8) return movement;
        AbstractMinecart rear = nextCart(cart, level);
        if (rear == null || !onTrack(level, rear.getCurrentRailPosition())) return movement;
        Vec3 separation = cart.position().subtract(rear.position());
        double gap = separation.length();
        double step = movement.horizontalDistance();
        if (gap + step <= STRAIN_LIMIT || separation.dot(movement) <= 0 || pullDirection(level, rear, cart) == null) {
            return movement;
        }
        double scale = Math.max(0, STRAIN_LIMIT - gap) / step;
        return movement.multiply(scale, 1, scale);
    }

    public static boolean trainStrained(MinecartFurnace engine, ServerLevel level) {
        if (!GameplayModules.enabled(level, "#railway_protection")) return false;
        for (AbstractMinecart front = engine, rear = nextCart(front, level);
                rear != null; front = rear, rear = nextCart(front, level)) {
            if (front.distanceToSqr(rear) >= (STRAIN_LIMIT - 0.05) * (STRAIN_LIMIT - 0.05)
                    && pullDirection(level, rear, front) != null) return true;
        }
        return false;
    }

    public static double clearance(AbstractMinecart cart, ServerLevel level) {
        RailwayLinks links = RailwayLinks.in(level);
        UUID front = links.ahead(cart.getUUID());
        UUID rear = links.behind(cart.getUUID());
        if (front == null && rear == null) return Double.POSITIVE_INFINITY;
        Vec3 heading = cart.getDeltaMovement().multiply(1, 0, 1).normalize();
        double ahead = clearance(cart, find(level, front), heading);
        double behind = clearance(cart, find(level, rear), heading);
        return Math.min(ahead, behind);
    }

    private static double clearance(AbstractMinecart cart, AbstractMinecart neighbor, Vec3 heading) {
        if (neighbor == null) return Double.POSITIVE_INFINITY;
        Vec3 gap = neighbor.position().subtract(cart.position());
        if (heading.dot(gap) <= 0) return Double.POSITIVE_INFINITY;
        // The movement cap applies independently to X and Z, so allow for diagonal motion.
        return Math.max(0, gap.length() - 1.05) / (Math.abs(heading.x) + Math.abs(heading.z));
    }

    public static boolean linked(AbstractMinecart leader, AbstractMinecart follower) {
        return leader.level() instanceof ServerLevel level
                && follower.getUUID().equals(RailwayLinks.in(level).behind(leader.getUUID()));
    }

    private static void showChain(ServerLevel level, AbstractMinecart leader, AbstractMinecart follower) {
        WeakReference<RailwayChainDisplay> existing = chains.get(follower);
        RailwayChainDisplay chain = existing == null ? null : existing.get();
        if (chain != null && !chain.isRemoved()) {
            if (chain.joins(leader)) return;
            chain.discard();
        }
        var display = new RailwayChainDisplay(level, leader, follower);
        if (level.addFreshEntity(display)) chains.put(follower, new WeakReference<>(display));
    }

    public static void removeCart(AbstractMinecart cart, ServerLevel level) {
        RailwayLinks links = RailwayLinks.in(level);
        UUID id = cart.getUUID();
        breakLink(level, links, links.ahead(id), id, "вагон покинул состав");
        breakLink(level, links, id, links.behind(id), "вагон покинул состав");
    }

    private static void breakLink(ServerLevel level, RailwayLinks links, UUID front, UUID rear, String reason) {
        if (front == null || rear == null || !rear.equals(links.behind(front))) return;
        if (GameplayModules.enabled(level, "#railway") && find(level, trainHead(links, front)) instanceof MinecartFurnace engine) {
            boolean brake = controlsEnabled(level);
            if (brake) locomotive(engine).railwayApplyBrake();
            for (ServerPlayer rider : riders(engine, level)) {
                message(rider, "Сцепка разорвалась · " + reason + (brake ? " · поезд заторможен." : "."));
            }
        }
        links.disconnect(front, rear);
    }

    private static UUID trainHead(RailwayLinks links, UUID cart) {
        for (UUID previous = links.ahead(cart); previous != null; previous = links.ahead(previous)) cart = previous;
        return cart;
    }

    static MinecartFurnace trainEngine(AbstractMinecart cart, ServerLevel level) {
        if (cart instanceof MinecartFurnace engine) return engine;
        var links = RailwayLinks.in(level);
        return find(level, trainHead(links, cart.getUUID())) instanceof MinecartFurnace engine ? engine : null;
    }

    static MinecartFurnace passengerEngine(ServerPlayer player, Minecart seat) {
        ServerLevel level = player.serverLevel();
        RailwayLinks links = RailwayLinks.in(level);
        AbstractMinecart head = seat;
        for (UUID id = links.ahead(head.getUUID()); id != null; id = links.ahead(id)) {
            head = find(level, id);
            if (head == null) {
                message(player, "Часть состава перед тобой ещё не загружена.");
                return null;
            }
        }
        if (head instanceof MinecartFurnace engine) return engine;
        message(player, "Эта вагонетка не связана с локомотивом.");
        return null;
    }

    static AbstractMinecart nextCart(AbstractMinecart cart, ServerLevel level) {
        return find(level, RailwayLinks.in(level).behind(cart.getUUID()));
    }

    public static boolean trainLoaded(MinecartFurnace engine, ServerLevel level) {
        RailwayLinks links = RailwayLinks.in(level);
        for (UUID id = links.behind(engine.getUUID()); id != null; id = links.behind(id)) {
            if (find(level, id) == null) return false;
        }
        return true;
    }

    public static List<ServerPlayer> riders(MinecartFurnace engine, ServerLevel level) {
        RailwayLinks links = RailwayLinks.in(level);
        var result = new ArrayList<ServerPlayer>();
        for (UUID id = links.behind(engine.getUUID()); id != null; id = links.behind(id)) {
            AbstractMinecart cart = find(level, id);
            if (cart != null) {
                for (var rider : cart.getPassengers()) if (rider instanceof ServerPlayer player) result.add(player);
            }
        }
        return result;
    }

    public static boolean holding(MinecartFurnace engine, ServerLevel level) {
        return manuallyParked(engine, level) || brakingRail(level, engine.getCurrentRailPosition())
                || !trainLoaded(engine, level) || blockedByTightTurn(engine, level);
    }

    public static boolean heldOnTrack(AbstractMinecart cart, ServerLevel level) {
        RailwayLinks links = RailwayLinks.in(level);
        UUID head = trainHead(links, cart.getUUID());
        if (head.equals(cart.getUUID())) {
            return cart instanceof MinecartFurnace engine && holding(engine, level);
        }
        AbstractMinecart lead = find(level, head);
        return lead == null || (lead instanceof MinecartFurnace engine
                && (manuallyParked(engine, level) || !trainLoaded(engine, level)
                || blockedByTightTurn(engine, level)));
    }

    public static boolean blockedByTightTurn(MinecartFurnace engine, ServerLevel level) {
        if (!GameplayModules.enabled(level, "#railway_protection")) return false;
        long tick = level.getGameTime();
        ObstructionCheck cached = obstructions.get(engine);
        if (cached != null && cached.tick() == tick) return cached.tightTurn();
        boolean result = trainOnTightTurn(engine, level);
        obstructions.put(engine, new ObstructionCheck(tick, result));
        return result;
    }

    private static boolean trainOnTightTurn(MinecartFurnace engine, ServerLevel level) {
        for (AbstractMinecart cart = engine; cart != null; cart = nextCart(cart, level)) {
            if (tightTurn(level, cart)) return true;
        }
        return false;
    }

    private static boolean tightTurn(ServerLevel level, AbstractMinecart cart) {
        BlockPos pos = cart.getCurrentRailPosition();
        var state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof BaseRailBlock rail)) return false;
        RailShape shape = rail.getRailDirection(state, level, pos, cart);
        if (!curve(shape)) return false;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (!exits(shape, direction)) continue;
            BlockPos next = connects(level, cart, pos.relative(direction), direction.getOpposite());
            if (next == null) continue;
            var neighbor = level.getBlockState(next);
            if (neighbor.getBlock() instanceof BaseRailBlock connected
                    && curve(connected.getRailDirection(neighbor, level, next, cart))) return true;
        }
        return false;
    }

    private static boolean curve(RailShape shape) {
        return switch (shape) {
            case NORTH_EAST, NORTH_WEST, SOUTH_EAST, SOUTH_WEST -> true;
            default -> false;
        };
    }

    public static boolean controlsEnabled(ServerLevel level) {
        return GameplayModules.enabled(level, "#railway_controls");
    }

    private static boolean manuallyParked(MinecartFurnace engine, ServerLevel level) {
        return locomotive(engine).railwayParked() && controlsEnabled(level);
    }

    private static RailwayLocomotive locomotive(MinecartFurnace engine) {
        return (RailwayLocomotive) (Object) engine;
    }

    private static AbstractMinecart find(ServerLevel level, UUID id) {
        return id != null && level.getEntity(id) instanceof AbstractMinecart cart && cart.isAlive() ? cart : null;
    }

    private static void message(ServerPlayer player, String text) {
        RailwayNotices.coupling(player, Component.literal(text));
    }

    public static void stopHorizontal(AbstractMinecart cart) {
        cart.setDeltaMovement(0, cart.getDeltaMovement().y, 0);
    }

    public static boolean brakingRail(ServerLevel level, BlockPos pos) {
        return brakingRail(level.getBlockState(pos));
    }

    public static boolean brakingRail(BlockState track) {
        return track.is(Blocks.POWERED_RAIL) && !track.getValue(PoweredRailBlock.POWERED);
    }

    public static boolean onTrack(ServerLevel level, BlockPos pos) {
        return level.hasChunkAt(pos) && level.getBlockState(pos).getBlock() instanceof BaseRailBlock;
    }

    public static Direction departureDirection(MinecartFurnace engine, ServerPlayer player, ServerLevel level) {
        BlockPos pos = engine.getCurrentRailPosition();
        var state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof BaseRailBlock rail)) return null;
        RailShape shape = rail.getRailDirection(state, level, pos, engine);
        AbstractMinecart rear = find(level, RailwayLinks.in(level).behind(engine.getUUID()));
        Vec3 backwards = rear == null ? null : pullDirection(level, engine, rear);
        if (rear != null && backwards == null) return null;
        Vec3 away = backwards == null ? engine.position().subtract(player.position()) : backwards.scale(-1);
        Direction best = null;
        double highest = Double.NEGATIVE_INFINITY;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (!exits(shape, direction)) continue;
            Vec3 axis = Vec3.atLowerCornerOf(direction.getNormal());
            double score = away.dot(axis);
            if (backwards != null && score < 0) continue;
            if (backwards == null && Math.abs(score) < 0.01) score = player.getLookAngle().dot(axis) * 0.01;
            if (score > highest) {
                highest = score;
                best = direction;
            }
        }
        if (best == null) return null;
        BlockPos side = pos.relative(best).above(rises(shape, best) ? 1 : 0);
        return connects(level, engine, side, best.getOpposite()) != null ? best : null;
    }

    private static BlockPos connects(ServerLevel level, AbstractMinecart cart, BlockPos side, Direction reverse) {
        for (int drop = 0; drop <= 1; ++drop) {
            BlockPos next = side.below(drop);
            if (!level.hasChunkAt(next)) continue;
            var state = level.getBlockState(next);
            if (!(state.getBlock() instanceof BaseRailBlock rail)) continue;
            RailShape shape = rail.getRailDirection(state, level, next, cart);
            if (exits(shape, reverse) && rises(shape, reverse) == (drop == 1)) return next;
        }
        return null;
    }

    private static Vec3 pullDirection(ServerLevel level, AbstractMinecart cart, AbstractMinecart leader) {
        BlockPos start = cart.getCurrentRailPosition();
        BlockPos end = leader.getCurrentRailPosition();
        if (!level.hasChunkAt(start) || !(level.getBlockState(start).getBlock() instanceof BaseRailBlock)
                || !level.hasChunkAt(end) || !(level.getBlockState(end).getBlock() instanceof BaseRailBlock)) {
            return null;
        }
        if (start.equals(end)) return leader.position().subtract(cart.position()).multiply(1, 0, 1).normalize();
        var frontier = new ArrayDeque<RailStep>();
        var visited = new HashSet<BlockPos>();
        frontier.add(new RailStep(start, null, 0));
        visited.add(start);
        while (!frontier.isEmpty()) {
            RailStep step = frontier.remove();
            if (step.position().equals(end)) return Vec3.atLowerCornerOf(step.firstDirection().getNormal());
            if (step.depth() >= 5) continue;
            var state = level.getBlockState(step.position());
            if (!(state.getBlock() instanceof BaseRailBlock rail)) continue;
            RailShape shape = rail.getRailDirection(state, level, step.position(), cart);
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                if (!exits(shape, direction)) continue;
                BlockPos side = step.position().relative(direction).above(rises(shape, direction) ? 1 : 0);
                BlockPos next = connects(level, cart, side, direction.getOpposite());
                if (next != null && visited.add(next)) {
                    Direction first = step.firstDirection() == null ? direction : step.firstDirection();
                    frontier.add(new RailStep(next, first, step.depth() + 1));
                }
            }
        }
        return null;
    }

    private static boolean exits(RailShape shape, Direction direction) {
        return switch (shape) {
            case EAST_WEST, ASCENDING_EAST, ASCENDING_WEST -> direction.getAxis() == Direction.Axis.X;
            case NORTH_SOUTH, ASCENDING_NORTH, ASCENDING_SOUTH -> direction.getAxis() == Direction.Axis.Z;
            case NORTH_EAST -> direction == Direction.NORTH || direction == Direction.EAST;
            case NORTH_WEST -> direction == Direction.NORTH || direction == Direction.WEST;
            case SOUTH_EAST -> direction == Direction.SOUTH || direction == Direction.EAST;
            case SOUTH_WEST -> direction == Direction.SOUTH || direction == Direction.WEST;
        };
    }

    private static boolean rises(RailShape shape, Direction direction) {
        return switch (shape) {
            case ASCENDING_EAST -> direction == Direction.EAST;
            case ASCENDING_WEST -> direction == Direction.WEST;
            case ASCENDING_NORTH -> direction == Direction.NORTH;
            case ASCENDING_SOUTH -> direction == Direction.SOUTH;
            default -> false;
        };
    }
}
