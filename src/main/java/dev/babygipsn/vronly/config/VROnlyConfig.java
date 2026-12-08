package dev.babygipsn.vronly.config;

/**
 * Runtime configuration for VROnly.
 */
public record VROnlyConfig(
    boolean enabled,
    long handshakeDelay,
    String kickMessage,
    boolean allowSpectatorFallback,
    boolean enableBypassPermission,
    boolean logConnections
) {
    public static VROnlyConfig defaults() {
        return new VROnlyConfig(
            true,
            3000L,
            "§cThis server is VR-only!\n\nPlease join using Vivecraft.",
            false,
            true,
            true
        );
    }

    public VROnlyConfig sanitized() {
        return new VROnlyConfig(
            enabled,
            Math.max(0L, handshakeDelay),
            kickMessage == null || kickMessage.isBlank() ? defaults().kickMessage() : kickMessage,
            allowSpectatorFallback,
            enableBypassPermission,
            logConnections
        );
    }
}
