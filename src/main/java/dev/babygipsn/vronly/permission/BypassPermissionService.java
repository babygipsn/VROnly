package dev.babygipsn.vronly.permission;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;

import java.lang.reflect.InvocationTargetException;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Checks {@code vronly.bypass} through Fabric Permissions API when present,
 * falling back to Minecraft's OP level 4.
 */
public final class BypassPermissionService {
    public static final String BYPASS_PERMISSION = "vronly.bypass";
    private static final int FALLBACK_OP_LEVEL = 4;

    private final Logger logger;
    private final Map<UUID, BypassDuration> temporaryBypasses = new ConcurrentHashMap<>();
    private final BypassDurationParser durationParser = new BypassDurationParser();

    public BypassPermissionService(Logger logger) {
        this.logger = logger;
    }

    public boolean canBypass(ServerPlayer player, boolean permissionEnabled) {
        if (!permissionEnabled) {
            return false;
        }
        if (temporaryBypassActive(player.getUUID())) {
            return true;
        }
        return checkFabricPermissions(player).orElseGet(() -> hasFallbackPermission(player));
    }

    public boolean canRunAdminCommand(CommandSourceStack source) {
        return checkFabricPermissions(source).orElseGet(() -> hasFallbackPermission(source));
    }

    private java.util.Optional<Boolean> checkFabricPermissions(ServerPlayer player) {
        try {
            return checkFabricPermissions(player.createCommandSourceStack());
        } catch (RuntimeException exception) {
            logger.warn("permission API source creation failed for {}", player.getDisplayName().getString(), exception);
            return java.util.Optional.empty();
        }
    }

    private boolean hasFallbackPermission(ServerPlayer player) {
        try {
            var method = ServerPlayer.class.getMethod("hasPermissions", int.class);
            return (boolean) method.invoke(player, FALLBACK_OP_LEVEL);
        } catch (NoSuchMethodException exception) {
            return isOperator(player);
        } catch (ReflectiveOperationException exception) {
            logger.warn("fallback permission check failed for {}", player.getDisplayName().getString(), exception);
            return false;
        }
    }

    private boolean hasFallbackPermission(CommandSourceStack source) {
        try {
            var method = CommandSourceStack.class.getMethod("hasPermission", int.class);
            return (boolean) method.invoke(source, FALLBACK_OP_LEVEL);
        } catch (NoSuchMethodException exception) {
            try {
                var levelMethod = CommandSourceStack.class.getMethod("getPermissionLevel");
                var level = ((Number) levelMethod.invoke(source)).intValue();
                return level >= FALLBACK_OP_LEVEL;
            } catch (ReflectiveOperationException innerException) {
                logger.warn("fallback command permission check failed", innerException);
                return false;
            }
        } catch (ReflectiveOperationException exception) {
            logger.warn("fallback command permission check failed", exception);
            return false;
        }
    }

    public String applyTemporaryBypass(ServerPlayer player, String durationText) {
        var parsed = durationParser.parse(durationText);
        if (parsed.isInfinite()) {
            temporaryBypasses.put(player.getUUID(), BypassDuration.infinite());
            return "infinite";
        }
        var expiresAt = Instant.now().plus(parsed.duration());
        temporaryBypasses.put(player.getUUID(), new BypassDuration(parsed.duration(), expiresAt));
        return parsed.duration().toString();
    }

    public void removeTemporaryBypass(UUID playerId) {
        temporaryBypasses.remove(playerId);
    }

    private boolean temporaryBypassActive(UUID playerId) {
        var bypass = temporaryBypasses.get(playerId);
        if (bypass == null) {
            return false;
        }
        if (bypass.isInfinite()) {
            return true;
        }
        if (bypass.expiresAt() != null && Instant.now().isAfter(bypass.expiresAt())) {
            temporaryBypasses.remove(playerId);
            return false;
        }
        return true;
    }

    private boolean isOperator(ServerPlayer player) {
        try {
            var serverField = ServerPlayer.class.getMethod("getServer");
            var server = serverField.invoke(player);
            if (server == null) {
                return false;
            }
            var method = server.getClass().getMethod("getOperatorUserPermissionLevel");
            var level = ((Number) method.invoke(server)).intValue();
            return level >= FALLBACK_OP_LEVEL;
        } catch (ReflectiveOperationException exception) {
            logger.warn("operator permission fallback failed for {}", player.getDisplayName().getString(), exception);
            return false;
        }
    }

    private java.util.Optional<Boolean> checkFabricPermissions(CommandSourceStack source) {
        try {
            var permissions = Class.forName("me.lucko.fabric.api.permissions.v0.Permissions");
            var method = permissions.getMethod("check", CommandSourceStack.class, String.class, int.class);
            return java.util.Optional.of((Boolean) method.invoke(null, source, BYPASS_PERMISSION, FALLBACK_OP_LEVEL));
        } catch (ClassNotFoundException exception) {
            return java.util.Optional.empty();
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException exception) {
            logger.warn("permission API check failed, falling back to OP level {}", FALLBACK_OP_LEVEL, exception);
            return java.util.Optional.empty();
        }
    }
}
