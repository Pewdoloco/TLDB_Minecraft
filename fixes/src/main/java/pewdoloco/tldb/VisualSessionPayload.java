package pewdoloco.tldb;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Confirms that the server saved the player's state before the camera may move. */
public record VisualSessionPayload() implements CustomPacketPayload {
    public static final VisualSessionPayload INSTANCE = new VisualSessionPayload();
    public static final Type<VisualSessionPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(TldbFixes.MOD_ID, "visual_session"));
    public static final StreamCodec<RegistryFriendlyByteBuf, VisualSessionPayload> CODEC = StreamCodec.unit(INSTANCE);

    @Override public Type<VisualSessionPayload> type() { return TYPE; }

    static void handle(VisualSessionPayload payload, IPayloadContext context) {
        pewdoloco.tldb.client.VisualChecks.confirmSession();
        pewdoloco.tldb.client.MobArmorGlint.confirmSession();
    }
}
