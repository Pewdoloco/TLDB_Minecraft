package pewdoloco.tldb.mixin;

import com.mojang.math.Transformation;
import net.minecraft.world.entity.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = Display.class, remap = false)
public interface RailwayDisplayAccessor {
    @Invoker("setTransformation")
    void tldb$transform(Transformation transformation);
}
