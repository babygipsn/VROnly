package dev.babygipsn.vronly.provider;

import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Registry and dispatcher for all VR detection providers.
 */
public final class VRManager {
    private final List<VRProvider> providers = new ArrayList<>();
    private final Logger logger;

    public VRManager(Logger logger) {
        this.logger = logger;
    }

    public void register(VRProvider provider) {
        providers.add(provider);
        logger.info("registered VR provider {} available={}", provider.name(), provider.isAvailable());
    }

    public List<VRProvider> providers() {
        return List.copyOf(providers);
    }

    public Optional<VRDetection> detect(ServerPlayer player) {
        for (var provider : providers) {
            if (!provider.isAvailable()) {
                logger.info("provider failed {} unavailable for {}", provider.name(), player.getDisplayName().getString());
                continue;
            }

            var detection = provider.detect(player);
            if (detection.detected()) {
                logger.info("provider detected {} for {}", provider.name(), player.getDisplayName().getString());
                return Optional.of(detection);
            }

            logger.info("provider failed {} for {}: {}", provider.name(), player.getDisplayName().getString(), detection.details());
        }
        return Optional.empty();
    }
}
