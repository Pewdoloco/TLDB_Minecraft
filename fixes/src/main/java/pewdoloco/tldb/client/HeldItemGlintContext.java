package pewdoloco.tldb.client;

import net.minecraft.world.entity.LivingEntity;

/** Owner of the current held-item render, scoped and restored even on renderer failure. */
public final class HeldItemGlintContext {
    private static final ThreadLocal<LivingEntity> OWNER = new ThreadLocal<>();
    private HeldItemGlintContext() {}
    public static LivingEntity owner() { return OWNER.get(); }
    public static void set(LivingEntity owner) {
        if (owner == null) OWNER.remove(); else OWNER.set(owner);
    }
    public static boolean allow(boolean original) {
        var owner = owner();
        return owner == null ? original : MobArmorGlint.allowHeld(owner, original);
    }
}
