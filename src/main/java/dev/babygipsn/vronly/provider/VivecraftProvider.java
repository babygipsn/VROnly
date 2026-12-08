package dev.babygipsn.vronly.provider;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.vivecraft.api.server.VRServerAPI;

/**
 * Vivecraft implementation backed by the official Vivecraft server API.
 */
public final class VivecraftProvider implements VRProvider {
    private static final String NAME = "Vivecraft";

    private final Logger logger;

    public VivecraftProvider(Logger logger) {
        this.logger = logger;
    }

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public boolean isAvailable() {
        return FabricLoader.getInstance().isModLoaded("vivecraft");
    }

    @Override
    public VRDetection detect(ServerPlayer player) {
        if (!isAvailable()) {
            return VRDetection.unavailable(NAME, "Vivecraft is not installed on the server");
        }

        try {
            var api = VRServerAPI.instance();
            if (!api.hasVivecraft(player)) {
                return new VRDetection(NAME, false, "Vivecraft handshake not present");
            }

            var version = api.getVivecraftVersion(player);
            var details = version == null
                ? "Vivecraft client detected"
                : "Vivecraft %d.%d.%d %s".formatted(
                    version.getMajor(),
                    version.getMinor(),
                    version.getPatch(),
                    version.getReleaseType()
                );
            return new VRDetection(NAME, true, details);
        } catch (RuntimeException exception) {
            logger.warn("provider failed {} for {}", NAME, player.getDisplayName().getString(), exception);
            return new VRDetection(NAME, false, exception.getMessage());
        }
    }
}
