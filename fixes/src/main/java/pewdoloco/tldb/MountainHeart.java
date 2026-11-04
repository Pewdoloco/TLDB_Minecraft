package pewdoloco.tldb;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import pt.gif.cave_dweller.entity.CaveDwellerEntity;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * «Сердце горы» (сердце моря с custom_data tldb_heart, не уникальное). Лежит в замурованных тайниках под горными
 * пиками (структура tldb:mountain_heart, scripts/gen_mountain_heart.py).
 * <ul>
 *   <li>Спит, пока у хозяина больше одного сердца (tldb.hp &gt; 2). На последнем сердце просыпается: раскалённый
 *       вид и сердцебиение, слышное только хозяину.</li>
 *   <li>Окончательная смерть (последнее сердце, Hardcore Revival не перехватил — истёк таймер, добили, лава) —
 *       отменяется: Сердце рассыпается, враждебные мобы вокруг гибнут, Cave Dweller исчезает; боссы и Хранитель
 *       не затронуты. Не спасает от пустоты и /kill.</li>
 *   <li>Гора устаёт: спасения хозяина за последние 7 игровых дней (табло tldb.hs1/tldb.hs2, игровые секунды).
 *       0 — встаёшь с 3 сердцами, взрыв 12 бл.; 1 — 2 сердца, 8 бл.; 2+ — 1 сердце, 4 бл. Уставшее Сердце —
 *       тусклые трещины и тихое, медленное сердцебиение. custom_model_data: 3 спит, 4 проснулось, 5/6 — то же, устало.</li>
 *   <li>В инвентаре — не больше одного: второе не поднять (глухой каменный звук), лишнее из сундука выпадает.
 *       Не терпит переносных тайников: из эндер-сундука, шалкера и мешка в инвентаре выпадает.</li>
 *   <li>Тайник с Сердцем гудит сквозь камень в ~24 блоках (низкий гул и редкий аметистовый звон) — пока Сердце не взято.</li>
 *   <li>Сердца на складах зовут тьму — {@link HeartStashes}.</li>
 * </ul>
 */
public final class MountainHeart {
    /** Память горы о спасениях — 7 игровых дней, в игровых секундах. */
    private static final long MEMORY_S = 7 * 24000 / 20;
    /** Гул тайника слышен в 24 блоках (звук громкостью 1.8 — до ~29 блоков). */
    private static final int HUM_RANGE = 24;
    private static final ResourceKey<Structure> CACHE = ResourceKey.create(Registries.STRUCTURE,
            ResourceLocation.fromNamespaceAndPath("tldb", "mountain_heart"));
    private static final CustomModelData ASLEEP = new CustomModelData(3), AWAKE = new CustomModelData(4),
            ASLEEP_TIRED = new CustomModelData(5), AWAKE_TIRED = new CustomModelData(6);
    private static final Map<UUID, Long> REFUSED = new ConcurrentHashMap<>();

    private MountainHeart() {}

    public static boolean is(ItemStack s) {
        if (s.isEmpty()) return false;
        CustomData d = s.get(DataComponents.CUSTOM_DATA);
        return d != null && d.copyTag().getBoolean("tldb_heart");
    }

    private static final String LORE_CALM = "Тёплое. Будто ждёт.", LORE_HOT = "Скоро пробудится.";

    /** Надпись Сердца: обычная или раскалённая (склад закипает — HeartDetonation). Меняет, только если отличается. */
    public static void setLore(ItemStack s, boolean hot) {
        String want = hot ? LORE_HOT : LORE_CALM;
        var cur = s.get(DataComponents.LORE);
        if (cur != null && cur.lines().size() == 1 && want.equals(cur.lines().get(0).getString())) return;
        s.set(DataComponents.LORE, new net.minecraft.world.item.component.ItemLore(java.util.List.of(
                net.minecraft.network.chat.Component.literal(want).withStyle(net.minecraft.ChatFormatting.GRAY, net.minecraft.ChatFormatting.ITALIC))));
    }

    public static boolean has(Player p) {
        Inventory inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) if (is(inv.getItem(i))) return true;
        return false;
    }

    /** Максимум здоровья по «расколотым сердцам» (половинки), -1 — нет счёта. */
    private static int hp(ServerPlayer p) {
        Scoreboard sb = p.server.getScoreboard();
        Objective obj = sb.getObjective("tldb.hp");
        if (obj == null) return -1;
        ReadOnlyScoreInfo s = sb.getPlayerScoreInfo(p, obj);
        return s == null ? -1 : s.value();
    }

    /** Сколько раз Сердце спасало игрока за последние 7 игровых дней (0–2). */
    public static int fatigue(ServerPlayer p) {
        long now = p.serverLevel().getGameTime() / 20;
        int n = 0;
        for (String o : new String[]{"tldb.hs1", "tldb.hs2"}) {
            Objective obj = p.server.getScoreboard().getObjective(o);
            if (obj == null) continue;
            ReadOnlyScoreInfo s = p.server.getScoreboard().getPlayerScoreInfo(p, obj);
            if (s != null && s.value() > 0 && now - s.value() < MEMORY_S) n++;
        }
        return n;
    }

    private static Objective objective(Scoreboard sb, String name) {
        Objective obj = sb.getObjective(name);
        return obj != null ? obj : sb.addObjective(name, net.minecraft.world.scores.criteria.ObjectiveCriteria.DUMMY,
                net.minecraft.network.chat.Component.literal(name), net.minecraft.world.scores.criteria.ObjectiveCriteria.RenderType.INTEGER, false, null);
    }

    private static void rememberSave(ServerPlayer p) {
        Scoreboard sb = p.server.getScoreboard();
        Objective s1 = objective(sb, "tldb.hs1"), s2 = objective(sb, "tldb.hs2");
        ReadOnlyScoreInfo prev = sb.getPlayerScoreInfo(p, s1);
        sb.getOrCreatePlayerScore(p, s2).set(prev == null ? 0 : prev.value());
        sb.getOrCreatePlayerScore(p, s1).set((int) (p.serverLevel().getGameTime() / 20));
    }

    private static boolean lastHeart(ServerPlayer p) {
        int hp = hp(p);
        return hp > 0 && hp <= 2;
    }

    /** Из ServerLevel.tick: вид, сердцебиение, «не больше одного», гул тайников. */
    public static void tick(ServerLevel level) {
        long t = level.getGameTime();
        if (t % 10 != 5) return;
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator()) continue;
            Inventory inv = p.getInventory();
            evictFromPortable(level, p);
            boolean awake = lastHeart(p), found = false;
            int tired = fatigue(p);
            for (int i = 0; i < inv.getContainerSize(); i++) {
                ItemStack s = inv.getItem(i);
                if (!is(s)) continue;
                if (found || s.getCount() > 1) {
                    ItemStack extra = found ? inv.removeItemNoUpdate(i) : s.split(s.getCount() - 1);
                    p.drop(extra, false, false);
                    refuse(level, p);
                    if (found) continue;
                }
                found = true;
                CustomModelData want = tired > 0 ? (awake ? AWAKE_TIRED : ASLEEP_TIRED) : (awake ? AWAKE : ASLEEP);
                if (!want.equals(s.get(DataComponents.CUSTOM_MODEL_DATA))) s.set(DataComponents.CUSTOM_MODEL_DATA, want);
                setLore(s, false); // вынутое из закипающего склада — снова обычная надпись
            }
            // Сердцебиение: свежая гора — громко и часто, уставшая — тише и реже.
            int period = tired == 0 ? 30 : tired == 1 ? 40 : 60;
            if (found && awake && t % period == 5)
                p.connection.send(new ClientboundSoundPacket(h(SoundEvents.WARDEN_HEARTBEAT), SoundSource.PLAYERS,
                        p.getX(), p.getY(), p.getZ(), tired == 0 ? 0.7F : tired == 1 ? 0.45F : 0.3F,
                        tired == 0 ? 0.8F : tired == 1 ? 0.65F : 0.55F, level.random.nextLong()));
            // Гул — раз в 7 с (длина звука при пониженном тоне: чаще — копии накладываются и «плывут»),
            // между ними — редкий аметистовый звон, чтобы гул не сливался с пещерным фоном.
            // + спящее сердцебиение раз в 3,5 с — медленное, ниже, чем у проснувшегося Сердца.
            long ph = t % 140;
            if (level.dimension() == Level.OVERWORLD && (ph == 5 || ph == 75 || ph == 45 || ph == 115))
                hum(level, p, ph == 5 ? 0 : ph == 75 ? 1 : 2);
        }
    }

    /** Второе Сердце не берётся: глухой каменный звук (не чаще раза в 2 с). */
    public static void refuse(ServerLevel level, Player p) {
        long now = level.getGameTime();
        Long last = REFUSED.get(p.getUUID());
        if (last != null && now - last < 40) return;
        REFUSED.put(p.getUUID(), now);
        level.playSound(null, p.blockPosition(), SoundEvents.DEEPSLATE_BREAK, SoundSource.PLAYERS, 0.8F, 0.5F);
    }

    /** Сердца не лежат в переносных тайниках: эндер-сундук, шалкер и мешок в инвентаре — выпадают. */
    private static void evictFromPortable(ServerLevel level, ServerPlayer p) {
        var ender = p.getEnderChestInventory();
        for (int i = 0; i < ender.getContainerSize(); i++)
            if (is(ender.getItem(i))) {
                p.drop(ender.removeItemNoUpdate(i), false, false);
                ender.setChanged();
                refuse(level, p);
            }
        Inventory inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            var box = s.get(DataComponents.CONTAINER);
            if (box != null && box.stream().anyMatch(MountainHeart::is)) {
                net.minecraft.core.NonNullList<ItemStack> items = net.minecraft.core.NonNullList.withSize(27, ItemStack.EMPTY);
                box.copyInto(items);
                for (int k = 0; k < items.size(); k++)
                    if (is(items.get(k))) { p.drop(items.get(k), false, false); items.set(k, ItemStack.EMPTY); }
                s.set(DataComponents.CONTAINER, net.minecraft.world.item.component.ItemContainerContents.fromItems(items));
                refuse(level, p);
            }
            var bundle = s.get(DataComponents.BUNDLE_CONTENTS);
            if (bundle != null && bundle.itemCopyStream().anyMatch(MountainHeart::is)) {
                java.util.List<ItemStack> keep = new java.util.ArrayList<>();
                bundle.itemCopyStream().forEach(x -> { if (is(x)) p.drop(x, false, false); else keep.add(x); });
                s.set(DataComponents.BUNDLE_CONTENTS, new net.minecraft.world.item.component.BundleContents(keep));
                refuse(level, p);
            }
        }
    }

    /** Сердца в предмете (с вложенными шалкерами и мешками). */
    public static int count(ItemStack s) {
        if (s.isEmpty()) return 0;
        if (is(s)) return s.getCount();
        int n = 0;
        var box = s.get(DataComponents.CONTAINER);
        if (box != null) n += box.stream().mapToInt(MountainHeart::count).sum();
        var bundle = s.get(DataComponents.BUNDLE_CONTENTS);
        if (bundle != null) n += bundle.itemCopyStream().mapToInt(MountainHeart::count).sum();
        return n;
    }

    /**
     * Бочка тайника горы. Шаблон tldb:mountain_heart/chamber ставит её с меткой NeoForgeData{tldb_cache:1b};
     * у тайников, созданных до метки, — по записи структуры в чанке. Бочку игрока (даже на аметисте) не путаем.
     */
    public static boolean inCache(ServerLevel level, BlockPos pos) {
        var be = level.getBlockEntity(pos);
        if (!(be instanceof BarrelBlockEntity)) return false;
        if (be.getPersistentData().getBoolean("tldb_cache")) return true;
        Structure cache = level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(CACHE);
        return cache != null && level.structureManager().getStructureWithPieceAt(pos, cache).isValid();
    }

    private static final Map<UUID, Long> HUM_LOGGED = new ConcurrentHashMap<>();

    /** kind: 0 — гул, 1 — аметистовый звон, 2 — спящее сердцебиение. */
    private static void hum(ServerLevel level, ServerPlayer p, int kind) {
        int cx = p.getBlockX() >> 4, cz = p.getBlockZ() >> 4;
        for (int dx = -2; dx <= 2; dx++)
            for (int dz = -2; dz <= 2; dz++) {
                LevelChunk c = level.getChunkSource().getChunkNow(cx + dx, cz + dz);
                if (c == null) continue;
                for (var be : c.getBlockEntities().values()) {
                    if (!(be instanceof BarrelBlockEntity b)) continue;
                    BlockPos barrel = b.getBlockPos();
                    if (barrel.distSqr(p.blockPosition()) > HUM_RANGE * HUM_RANGE || !inCache(level, barrel)) continue;
                    boolean full = b.getLootTable() != null;
                    for (int i = 0; !full && i < b.getContainerSize(); i++) full = is(b.getItem(i));
                    if (!full) continue;
                    SoundEvent e = kind == 0 ? SoundEvents.BEACON_AMBIENT : kind == 1 ? SoundEvents.AMETHYST_BLOCK_RESONATE : SoundEvents.WARDEN_HEARTBEAT;
                    float vol = kind == 0 ? 1.8F : kind == 1 ? 1.6F : 1.0F;
                    float pitch = kind == 1 ? 0.5F + level.random.nextFloat() * 0.2F : kind == 2 ? 0.45F : 0.5F;
                    p.connection.send(new ClientboundSoundPacket(h(e), SoundSource.BLOCKS,
                            barrel.getX() + 0.5, barrel.getY() + 0.5, barrel.getZ() + 0.5, vol, pitch, level.random.nextLong()));
                    Long last = HUM_LOGGED.get(p.getUUID());
                    if (last == null || level.getGameTime() - last > 1200) {
                        HUM_LOGGED.put(p.getUUID(), level.getGameTime());
                        Dev.log(level.getServer(), "[tldb] гул тайника у {} слышит {} ({} бл.)", barrel.toShortString(),
                                p.getGameProfile().getName(), (int) Math.sqrt(barrel.distSqr(p.blockPosition())));
                    }
                }
            }
    }

    /** Из CommonHooks.onLivingDeath (смерть не отменена никем): true — Сердце спасло. */
    public static boolean trySave(ServerPlayer p, DamageSource src) {
        // Не спасает от пустоты и /kill. Таймер Hardcore Revival тоже «пробивает неуязвимость», поэтому не по тегу.
        if (src.is(net.minecraft.world.damagesource.DamageTypes.FELL_OUT_OF_WORLD) || src.is(net.minecraft.world.damagesource.DamageTypes.GENERIC_KILL) || !lastHeart(p)) return false;
        Inventory inv = p.getInventory();
        int slot = -1;
        for (int i = 0; i < inv.getContainerSize(); i++) if (is(inv.getItem(i))) { slot = i; break; }
        if (slot < 0) return false;
        inv.getItem(slot).shrink(1);
        ServerLevel level = p.serverLevel();
        int tired = fatigue(p);
        int riseHp = tired == 0 ? 6 : tired == 1 ? 4 : 2;
        double blast = tired == 0 ? 12 : tired == 1 ? 8 : 4;
        float fx = tired == 0 ? 1.0F : tired == 1 ? 0.6F : 0.3F;
        rememberSave(p);

        try {
            if (net.blay09.mods.hardcorerevival.HardcoreRevivalManager.isKnockedOut(p))
                net.blay09.mods.hardcorerevival.HardcoreRevivalManager.wakeup(p, false);
        } catch (RuntimeException | LinkageError ignored) {
        }
        Scoreboard sb = p.server.getScoreboard();
        Objective hpObj = sb.getObjective("tldb.hp"), heartsObj = sb.getObjective("tldb.hearts");
        if (hpObj != null) sb.getOrCreatePlayerScore(p, hpObj).set(riseHp);
        if (heartsObj != null) sb.getOrCreatePlayerScore(p, heartsObj).set(riseHp / 2);
        var maxHp = p.getAttribute(Attributes.MAX_HEALTH);
        if (maxHp != null) maxHp.setBaseValue(riseHp);
        p.setHealth(riseHp);
        p.clearFire();
        p.invulnerableTime = 60;
        p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 15 * 20, 0));

        int killed = 0;
        for (Mob m : level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(blast), m -> m.isAlive() && m instanceof Enemy)) {
            if (m instanceof Warden || m.getType().is(net.neoforged.neoforge.common.Tags.EntityTypes.BOSSES)) continue;
            if (m instanceof CaveDwellerEntity d) d.disappear();
            else m.kill();
            killed++;
        }
        // Чем сильнее устала гора, тем слабее вспышка.
        level.playSound(null, p.blockPosition(), SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), SoundSource.PLAYERS, 1.5F * fx, 0.6F);
        level.playSound(null, p.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1.2F * fx, 0.5F);
        level.playSound(null, p.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 2.0F * fx, 0.5F);
        BlockParticleOption dust = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.CALCITE.defaultBlockState());
        level.sendParticles(dust, p.getX(), p.getY() + 1, p.getZ(), (int) (250 * fx), blast / 3, 1.0, blast / 3, 0.2);
        level.sendParticles(ParticleTypes.EXPLOSION, p.getX(), p.getY() + 1, p.getZ(), (int) (12 * fx), blast / 3, 0.5, blast / 3, 0);
        level.sendParticles(ParticleTypes.FLAME, p.getX(), p.getY() + 1, p.getZ(), (int) (60 * fx), 0.6, 1.0, 0.6, 0.05);
        com.mojang.logging.LogUtils.getLogger().info("[tldb] сердце горы спасло {} ({}): спасений за 7 дней до этого {}, встал с {} серд., погибло мобов в {} бл.: {}",
                p.getGameProfile().getName(), src.getMsgId(), tired, riseHp / 2, (int) blast, killed);
        return true;
    }

    /** Для звуков, которые в 1.21.1 — Holder. */
    private static Holder<SoundEvent> h(SoundEvent e) {
        return Holder.direct(e);
    }
}
