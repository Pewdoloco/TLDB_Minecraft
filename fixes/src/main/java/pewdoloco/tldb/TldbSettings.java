package pewdoloco.tldb;

import net.neoforged.neoforge.common.ModConfigSpec;

/** SERVER configs are synchronized to clients so mining prediction agrees with the server. */
public final class TldbSettings {
    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.DoubleValue EFFICIENCY_DIVISOR;

    static {
        var builder = new ModConfigSpec.Builder();
        EFFICIENCY_DIVISOR = builder.comment("Efficiency bonus divisor for tools weakened by their dimension. 1 restores the former bonus.")
                .translation("tldb.config.efficiency_divisor")
                .defineInRange("efficiencyDivisor", 2.0, 1.0, 3.0);
        SPEC = builder.build();
    }

    private TldbSettings() {}

    public static double efficiencyDivisor() {
        return SPEC.isLoaded() ? EFFICIENCY_DIVISOR.get() : 2.0;
    }
}
