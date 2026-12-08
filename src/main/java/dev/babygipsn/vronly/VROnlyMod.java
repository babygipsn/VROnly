package dev.babygipsn.vronly;

import dev.babygipsn.vronly.command.VROnlyCommands;
import dev.babygipsn.vronly.config.VROnlyConfigService;
import dev.babygipsn.vronly.connection.VRConnectionGuard;
import dev.babygipsn.vronly.permission.BypassPermissionService;
import dev.babygipsn.vronly.provider.VRManager;
import dev.babygipsn.vronly.provider.VivecraftProvider;
import net.fabricmc.api.DedicatedServerModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Server entrypoint for the VROnly Fabric mod.
 */
public final class VROnlyMod implements DedicatedServerModInitializer {
    public static final String MOD_ID = "vronly";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeServer() {
        var configService = new VROnlyConfigService(LOGGER);
        var permissionService = new BypassPermissionService(LOGGER);
        var vrManager = new VRManager(LOGGER);
        vrManager.register(new VivecraftProvider(LOGGER));

        var connectionGuard = new VRConnectionGuard(configService, permissionService, vrManager, LOGGER);
        connectionGuard.registerEvents();

        var commands = new VROnlyCommands(configService, permissionService, vrManager, connectionGuard, LOGGER);
        commands.register();

        LOGGER.info("VROnly initialized");
    }
}
