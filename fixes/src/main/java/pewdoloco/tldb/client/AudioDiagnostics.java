package pewdoloco.tldb.client;

/** Read-only report from the initialized OpenAL device, not just the requested option. */
public final class AudioDiagnostics {
    public static volatile String status = "Звуковое устройство ещё не проверено";
    public static volatile Boolean enabled;
    private AudioDiagnostics() {}

    public static void initialized(long device, String name, boolean requested) {
        if (!org.lwjgl.openal.ALC10.alcIsExtensionPresent(device, "ALC_SOFT_HRTF")) {
            enabled = false;
            status = "HRTF не поддерживается устройством";
        } else {
            int code = org.lwjgl.openal.ALC10.alcGetInteger(device, org.lwjgl.openal.SOFTHRTF.ALC_HRTF_STATUS_SOFT);
            int active = org.lwjgl.openal.ALC10.alcGetInteger(device, org.lwjgl.openal.SOFTHRTF.ALC_HRTF_SOFT);
            enabled = active != 0;
            status = switch (code) {
                case org.lwjgl.openal.SOFTHRTF.ALC_HRTF_DISABLED_SOFT -> "HRTF выключен";
                case org.lwjgl.openal.SOFTHRTF.ALC_HRTF_ENABLED_SOFT -> "HRTF включён";
                case org.lwjgl.openal.SOFTHRTF.ALC_HRTF_DENIED_SOFT -> "HRTF отклонён звуковой системой";
                case org.lwjgl.openal.SOFTHRTF.ALC_HRTF_REQUIRED_SOFT -> "HRTF принудительно включён звуковой системой";
                case org.lwjgl.openal.SOFTHRTF.ALC_HRTF_HEADPHONES_DETECTED_SOFT -> "HRTF включён: обнаружены наушники";
                case org.lwjgl.openal.SOFTHRTF.ALC_HRTF_UNSUPPORTED_FORMAT_SOFT -> "HRTF недоступен для текущего формата вывода";
                default -> "HRTF: код состояния " + code;
            };
            status += " · фактически " + (enabled ? "вкл." : "выкл.");
        }
        com.mojang.logging.LogUtils.getLogger().info("[TLDB AUDIO] DEVICE requested={} actual={} status={} device={}",
                requested, enabled, status, name);
    }
}
