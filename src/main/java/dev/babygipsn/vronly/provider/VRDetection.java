package dev.babygipsn.vronly.provider;

/**
 * Result returned by a VR provider after checking a player.
 */
public record VRDetection(String providerName, boolean detected, String details) {
    public static VRDetection unavailable(String providerName, String details) {
        return new VRDetection(providerName, false, details);
    }
}
