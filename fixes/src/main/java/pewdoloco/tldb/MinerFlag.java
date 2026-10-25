package pewdoloco.tldb;

/** Метка «у этого моба есть цель Enhanced AI „копать к цели“» (ставит {@code EaiMinerMemoryMixin}, читает {@code MobMinerSensesMixin}). */
public interface MinerFlag {
    void tldb$markMiner();

    boolean tldb$isMiner();
}
