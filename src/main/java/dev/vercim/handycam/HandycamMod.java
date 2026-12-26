package dev.vercim.handycam;

import com.mojang.logging.LogUtils;
import dev.vercim.handycam.config.HandycamConfig;
import dev.vercim.handycam.internal.telemetrika.HandycamTelemetry;
import dev.vercim.handycam.internal.telemetrika.Telemetry;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

public final class HandycamMod {

    public static final String MOD_ID = "handycam";
    private static final Logger LOG = LogUtils.getLogger();

    public static Path configDir;
    private static volatile LoaderMetadata pendingTelemetry;
    private static Telemetry telemetry;

    public static void initClient(Path dir, String loader, String modVersion) {
        configDir = dir;
        HandycamConfig.load(dir);
        pendingTelemetry = new LoaderMetadata(loader, modVersion);
    }

    public static void startTelemetry(Minecraft client) {
        LoaderMetadata metadata = pendingTelemetry;
        if (metadata == null) return;
        pendingTelemetry = null;

        HandycamConfig config = HandycamConfig.get();
        try {
            String override = System.getProperty("handycam.telemetry.endpoint");
            String endpoint = override == null ? packagedTelemetryEndpoint() : override.strip();
            if (endpoint.isBlank()) {
                LOG.info("Handycam telemetry disabled: empty {}", override == null ? "packaged endpoint" : "JVM override");
                return;
            }
            URI receiver = URI.create(endpoint);

            Path stateDirectory = override == null ? configDir : configDir.resolve("handycam-telemetry-test");
            Telemetry.Builder builder = Telemetry.builder(MOD_ID)
                    .endpoint(receiver)
                    .stateDirectory(stateDirectory)
                    .collectionExecutor(client::execute)
                    .field("minecraft_version", HandycamMod::minecraftVersion)
                    .field("loader", metadata::loader)
                    .field("mod_version", metadata::modVersion);
            telemetry = HandycamTelemetry.build(HandycamTelemetrySettings.register(builder, config),
                    () -> config.telemetryEnabled);
            String source = override == null ? "packaged endpoint" : "JVM override";
            boolean local = "127.0.0.1".equals(receiver.getHost()) || "localhost".equalsIgnoreCase(receiver.getHost())
                    || "[::1]".equals(receiver.getHost());
            LOG.info("Handycam telemetry initialized ({} receiver, {})", local ? "local" : "remote", source);
            telemetry.start();
        } catch (IOException | IllegalArgumentException ex) {
            LOG.warn("Handycam telemetry not started: invalid or unavailable endpoint");
        }
    }

    public static void stopTelemetry() {
        pendingTelemetry = null;
        if (telemetry != null) {
            telemetry.close();
            telemetry = null;
        }
    }

    private static String packagedTelemetryEndpoint() throws IOException {
        try (var resource = HandycamMod.class.getResourceAsStream("/handycam-telemetry-endpoint.txt")) {
            return resource == null ? "" : new String(resource.readAllBytes(), StandardCharsets.UTF_8).strip();
        }
    }

    private static String minecraftVersion() {
        //? if >=1.21.10 {
        return SharedConstants.getCurrentVersion().name();
        //?} else {
        /*return SharedConstants.getCurrentVersion().getName();
        *///?}
    }

    private record LoaderMetadata(String loader, String modVersion) {}
}
