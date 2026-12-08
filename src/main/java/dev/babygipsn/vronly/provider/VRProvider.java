package dev.babygipsn.vronly.provider;

import net.minecraft.server.level.ServerPlayer;

/**
 * Detects whether a server player is connected with a supported VR implementation.
 */
public interface VRProvider {
    String name();

    boolean isAvailable();

    VRDetection detect(ServerPlayer player);
}
