package pewdoloco.tldb;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

public interface RailwayLocomotive {
    boolean railwayParked();
    boolean railwayArmorVisible();
    void railwaySetArmorVisible(boolean visible);
    Vec3 railwayThrust();
    void railwayApplyBrake();
    void railwayToggleBrake(ServerPlayer player);
    void railwayRefuel(ServerPlayer player, ItemStack fuel);
    void railwayShowStatus(ServerPlayer player);

    static boolean isFuel(ItemStack stack) {
        return stack.is(Items.COAL) || stack.is(Items.CHARCOAL);
    }
}
