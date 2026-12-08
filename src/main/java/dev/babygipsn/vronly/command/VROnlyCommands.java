package dev.babygipsn.vronly.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import dev.babygipsn.vronly.config.VROnlyConfigService;
import dev.babygipsn.vronly.connection.VRConnectionGuard;
import dev.babygipsn.vronly.permission.BypassPermissionService;
import dev.babygipsn.vronly.provider.VRManager;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;

import java.util.UUID;

/**
 * Registers VROnly server commands.
 */
public final class VROnlyCommands {
    private final VROnlyConfigService configService;
    private final BypassPermissionService permissionService;
    private final VRManager vrManager;
    private final VRConnectionGuard connectionGuard;
    private final Logger logger;

    public VROnlyCommands(
        VROnlyConfigService configService,
        BypassPermissionService permissionService,
        VRManager vrManager,
        VRConnectionGuard connectionGuard,
        Logger logger
    ) {
        this.configService = configService;
        this.permissionService = permissionService;
        this.vrManager = vrManager;
        this.connectionGuard = connectionGuard;
        this.logger = logger;
    }

    public void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(Commands.literal("checkvr")
                .requires(source -> source.getEntity() != null || source.getPlayer() != null)
                .executes(context -> runVrCheck(context.getSource(), context.getSource().getPlayerOrException()))
                .then(Commands.argument("player", StringArgumentType.word())
                    .suggests((context, builder) -> {
                        var server = context.getSource().getServer();
                        for (var name : server.getPlayerNames()) {
                            builder.suggest(name);
                        }
                        return builder.buildFuture();
                    })
                    .executes(context -> {
                        var name = StringArgumentType.getString(context, "player");
                        var player = context.getSource().getServer().getPlayerList().getPlayerByName(name);
                        if (player == null) {
                            context.getSource().sendFailure(Component.literal("Player not found: " + name));
                            return 0;
                        }
                        return runVrCheck(context.getSource(), player);
                    })));

            dispatcher.register(Commands.literal("vrcheck")
                .requires(source -> source.getEntity() != null || source.getPlayer() != null)
                .executes(context -> runVrCheck(context.getSource(), context.getSource().getPlayerOrException()))
                .then(Commands.argument("player", StringArgumentType.word())
                    .suggests((context, builder) -> {
                        var server = context.getSource().getServer();
                        for (var name : server.getPlayerNames()) {
                            builder.suggest(name);
                        }
                        return builder.buildFuture();
                    })
                    .executes(context -> {
                        var name = StringArgumentType.getString(context, "player");
                        var player = context.getSource().getServer().getPlayerList().getPlayerByName(name);
                        if (player == null) {
                            context.getSource().sendFailure(Component.literal("Player not found: " + name));
                            return 0;
                        }
                        return runVrCheck(context.getSource(), player);
                    })));

            dispatcher.register(Commands.literal("vronly")
                .then(Commands.literal("help")
                    .executes(context -> {
                        context.getSource().sendSuccess(() -> Component.literal("VROnly commands: /checkvr, /vrcheck, /vronly reload, /vronly bypass <player> [duration], /vronly unbypass <player>, /vronly help"), false);
                        return 1;
                    }))
                .then(Commands.literal("?")
                    .executes(context -> {
                        context.getSource().sendSuccess(() -> Component.literal("VROnly commands: /checkvr, /vrcheck, /vronly reload, /vronly bypass <player> [duration], /vronly unbypass <player>, /vronly help"), false);
                        return 1;
                    }))
                .then(Commands.literal("reload")
                    .requires(permissionService::canRunAdminCommand)
                    .executes(context -> {
                        configService.reload();
                        logger.info("reload by {}", context.getSource().getTextName());
                        context.getSource().sendSuccess(() -> Component.translatable("commands.vronly.reload.success"), true);
                        return 1;
                    }))
                .then(Commands.literal("bypass")
                    .requires(permissionService::canRunAdminCommand)
                    .then(Commands.argument("player", StringArgumentType.word())
                        .then(Commands.argument("duration", StringArgumentType.greedyString())
                            .executes(context -> {
                                var targetName = StringArgumentType.getString(context, "player");
                                var durationText = StringArgumentType.getString(context, "duration");
                                return runBypass(context.getSource(), targetName, durationText, true);
                            }))
                        .executes(context -> {
                            var targetName = StringArgumentType.getString(context, "player");
                            return runBypass(context.getSource(), targetName, "inf", true);
                        })))
                .then(Commands.literal("unbypass")
                    .requires(permissionService::canRunAdminCommand)
                    .then(Commands.argument("player", StringArgumentType.word())
                        .executes(context -> {
                            var targetName = StringArgumentType.getString(context, "player");
                            return runBypass(context.getSource(), targetName, null, false);
                        }))));
        });
    }

    private int runBypass(CommandSourceStack source, String targetName, String durationText, boolean enable) {
        var server = source.getServer();
        var target = server.getPlayerList().getPlayerByName(targetName);
        if (target == null) {
            source.sendFailure(Component.literal("Player not found: " + targetName));
            return 0;
        }

        if (enable) {
            try {
                var duration = permissionService.applyTemporaryBypass(target, durationText);
                source.sendSuccess(() -> Component.literal("Bypass enabled for " + target.getDisplayName().getString() + " for " + duration), true);
                return 1;
            } catch (IllegalArgumentException exception) {
                source.sendFailure(Component.literal(exception.getMessage()));
                return 0;
            }
        }

        permissionService.removeTemporaryBypass(target.getUUID());
        source.sendSuccess(() -> Component.literal("Bypass removed for " + target.getDisplayName().getString()), true);
        return 1;
    }

    private int runVrCheck(CommandSourceStack source, ServerPlayer player) {
        var detection = vrManager.detect(player);
        var state = connectionGuard.state(player);
        var provider = detection.map(dev.babygipsn.vronly.provider.VRDetection::providerName)
            .or(() -> state.detection().map(dev.babygipsn.vronly.provider.VRDetection::providerName))
            .orElse("None");
        var detected = detection.map(result -> Boolean.toString(result.detected()))
            .or(() -> state.detection().map(result -> Boolean.toString(result.detected())))
            .orElse("false");

        source.sendSuccess(() -> Component.translatable("commands.vrcheck.header"), false);
        source.sendSuccess(() -> Component.translatable("commands.vrcheck.player", player.getDisplayName().getString()), false);
        source.sendSuccess(() -> Component.translatable("commands.vrcheck.provider", provider), false);
        source.sendSuccess(() -> Component.translatable("commands.vrcheck.detected", detected), false);
        source.sendSuccess(() -> Component.translatable("commands.vrcheck.connection", state.status().name()), false);
        return 1;
    }
}
