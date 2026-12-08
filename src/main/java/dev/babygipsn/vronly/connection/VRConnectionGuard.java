package dev.babygipsn.vronly.connection;

import dev.babygipsn.vronly.config.VROnlyConfigService;
import dev.babygipsn.vronly.permission.BypassPermissionService;
import dev.babygipsn.vronly.provider.VRManager;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import org.slf4j.Logger;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Enforces VR-only access after the configured post-login handshake delay.
 */
public final class VRConnectionGuard {
    private final VROnlyConfigService configService;
    private final BypassPermissionService permissionService;
    private final VRManager vrManager;
    private final Logger logger;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(runnable -> {
        var thread = new Thread(runnable, "VROnly handshake scheduler");
        thread.setDaemon(true);
        return thread;
    });
    private final Map<UUID, PlayerVRState> states = new ConcurrentHashMap<>();

    public VRConnectionGuard(
        VROnlyConfigService configService,
        BypassPermissionService permissionService,
        VRManager vrManager,
        Logger logger
    ) {
        this.configService = configService;
        this.permissionService = permissionService;
        this.vrManager = vrManager;
        this.logger = logger;
    }

    public void registerEvents() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> onJoin(handler.player, server));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            states.put(handler.player.getUUID(), new PlayerVRState(VRConnectionStatus.DISCONNECTED, Optional.empty()));
        });
    }

    public PlayerVRState state(ServerPlayer player) {
        return states.getOrDefault(player.getUUID(), PlayerVRState.pending());
    }

    private void onJoin(ServerPlayer player, MinecraftServer server) {
        var config = configService.current();
        states.put(player.getUUID(), PlayerVRState.pending());

        if (config.logConnections()) {
            logger.info("player joined {}", player.getDisplayName().getString());
            logger.info("handshake started {} delay={}ms", player.getDisplayName().getString(), config.handshakeDelay());
        }

        scheduler.schedule(
            () -> server.execute(() -> enforce(server, player.getUUID())),
            config.handshakeDelay(),
            TimeUnit.MILLISECONDS
        );
    }

    private void enforce(MinecraftServer server, UUID playerId) {
        var player = server.getPlayerList().getPlayer(playerId);
        if (player == null) {
            return;
        }

        var config = configService.current();
        if (!config.enabled()) {
            states.put(playerId, new PlayerVRState(VRConnectionStatus.BYPASSED, Optional.empty()));
            return;
        }

        if (permissionService.canBypass(player, config.enableBypassPermission())) {
            states.put(playerId, new PlayerVRState(VRConnectionStatus.BYPASSED, Optional.empty()));
            logger.info("player bypassed {}", player.getDisplayName().getString());
            return;
        }

        if (config.allowSpectatorFallback() && player.gameMode.getGameModeForPlayer() == GameType.SPECTATOR) {
            states.put(playerId, new PlayerVRState(VRConnectionStatus.SPECTATOR_FALLBACK, Optional.empty()));
            logger.info("player spectator fallback {}", player.getDisplayName().getString());
            return;
        }

        var detection = vrManager.detect(player);
        if (detection.isPresent()) {
            states.put(playerId, new PlayerVRState(VRConnectionStatus.VERIFIED, detection));
            return;
        }

        states.put(playerId, new PlayerVRState(VRConnectionStatus.FAILED, Optional.empty()));
        logger.info("kick {}", player.getDisplayName().getString());
        player.connection.disconnect(Component.literal(config.kickMessage()));
    }
}
