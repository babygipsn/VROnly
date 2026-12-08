package dev.babygipsn.vronly.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Loads, creates, and reloads {@code config/vronly.json}.
 */
public final class VROnlyConfigService {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final Logger logger;
    private final Path configPath;
    private volatile VROnlyConfig current = VROnlyConfig.defaults();

    public VROnlyConfigService(Logger logger) {
        this.logger = logger;
        this.configPath = FabricLoader.getInstance().getConfigDir().resolve("vronly.json");
        reload();
    }

    public VROnlyConfig current() {
        return current;
    }

    public synchronized VROnlyConfig reload() {
        try {
            ensureExists();
            var json = Files.readString(configPath, StandardCharsets.UTF_8);
            var loaded = GSON.fromJson(json, VROnlyConfig.class);
            current = (loaded == null ? VROnlyConfig.defaults() : loaded).sanitized();
            logger.info("config loaded from {}", configPath);
        } catch (IOException | JsonSyntaxException exception) {
            logger.error("config load failed, using defaults from {}", configPath, exception);
            current = VROnlyConfig.defaults();
        }
        return current;
    }

    private void ensureExists() throws IOException {
        if (Files.exists(configPath)) {
            return;
        }
        Files.createDirectories(configPath.getParent());
        Files.writeString(configPath, GSON.toJson(VROnlyConfig.defaults()), StandardCharsets.UTF_8);
        logger.info("config created at {}", configPath);
    }
}
