package pewdoloco.tldb.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** HT 2.7 uses this supplier exclusively for LIT_SOUL_LANTERN (15 instead of vanilla 10).
 * Fix at registration so block states, Lamb and Iris all read the same native emission.
 */
@Pseudo
@Mixin(targets = "com.github.wolfiewaffle.hardcore_torches.init.BlockInit", remap = false)
public abstract class HtSoulLanternLightMixin {
    @ModifyConstant(method = "lambda$static$5", constant = @Constant(intValue = 15), remap = false)
    private static int tldb$soulLanternLevel(int original) { return 10; }
}
