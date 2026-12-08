package dev.babygipsn.vronly.connection;

import dev.babygipsn.vronly.provider.VRDetection;

import java.util.Optional;

/**
 * Stored status for a player's current server connection.
 */
public record PlayerVRState(VRConnectionStatus status, Optional<VRDetection> detection) {
    public static PlayerVRState pending() {
        return new PlayerVRState(VRConnectionStatus.HANDSHAKE_PENDING, Optional.empty());
    }
}
