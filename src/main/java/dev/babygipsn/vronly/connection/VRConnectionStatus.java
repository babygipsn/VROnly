package dev.babygipsn.vronly.connection;

/**
 * Current enforcement state for a connected player.
 */
public enum VRConnectionStatus {
    HANDSHAKE_PENDING,
    VERIFIED,
    BYPASSED,
    SPECTATOR_FALLBACK,
    FAILED,
    DISCONNECTED
}
