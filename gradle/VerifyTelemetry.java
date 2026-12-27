import com.sun.net.httpserver.HttpsConfigurator;
import com.sun.net.httpserver.HttpsServer;
import dev.vercim.handycam.internal.telemetrika.Telemetry;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.time.Duration;
import java.util.Comparator;
import java.util.Properties;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

class VerifyTelemetry {
    public static void main(String[] args) throws Exception {
        Path directory = Files.createTempDirectory(Path.of(".").toAbsolutePath(), "probe-");
        try {
            verify(directory);
        } finally {
            try (var files = Files.walk(directory)) {
                for (Path file : files.sorted(Comparator.reverseOrder()).toList()) Files.delete(file);
            }
        }
    }

    private static void verify(Path directory) throws Exception {
        var tls = createTls(directory.resolve("loopback.p12"));
        var server = HttpsServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.setHttpsConfigurator(new HttpsConfigurator(tls));
        var accepted = new CompletableFuture<Boolean>();
        server.createContext("/v1/snapshots", exchange -> {
            try (exchange) {
                String body = new String(exchange.getRequestBody().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
                boolean valid = exchange.getRequestMethod().equals("POST") && body.contains("delivery_probe")
                        && body.contains("installation_id") && body.contains("test");
                exchange.sendResponseHeaders(valid ? 204 : 400, -1);
                accepted.complete(valid);
            }
        });
        server.start();
        try (var sdk = Telemetry.builder("test")
                .endpoint(URI.create("https://127.0.0.1:" + server.getAddress().getPort() + "/v1/snapshots"))
                .stateDirectory(directory)
                .field("delivery_probe", () -> true)
                .build()) {
            sdk.start();
            if (!accepted.get(15, TimeUnit.SECONDS)) throw new AssertionError("Invalid snapshot");
            long deadline = System.nanoTime() + Duration.ofSeconds(5).toNanos();
            while (!saved(directory)) {
                if (System.nanoTime() >= deadline) throw new AssertionError("Missing delivery timestamp");
                Thread.sleep(50);
            }
            System.out.println("Verified local HTTPS delivery, HTTP 204 and saved delivery state.");
        } finally {
            server.stop(0);
        }
    }

    private static boolean saved(Path directory) throws Exception {
        try (var files = Files.newDirectoryStream(directory.resolve("telemetrika"), "*.properties")) {
            for (Path file : files) {
                var state = new Properties();
                try (var input = Files.newInputStream(file)) {
                    state.load(input);
                }
                if (state.containsKey("last_success")) return true;
            }
        }
        return false;
    }

    private static SSLContext createTls(Path store) throws Exception {
        String keytool = Path.of(System.getProperty("java.home"), "bin", "keytool").toString();
        String password = "local-probe";
        var tool = new ProcessBuilder(keytool, "-genkeypair", "-alias", "probe", "-keyalg", "EC",
                "-dname", "CN=localhost", "-ext", "SAN=ip:127.0.0.1", "-validity", "1",
                "-storetype", "PKCS12", "-keystore", store.toString(), "-storepass", password)
                .redirectErrorStream(true).start();
        byte[] output = tool.getInputStream().readAllBytes();
        if (tool.waitFor() != 0) throw new IllegalStateException(new String(output));
        System.setProperty("javax.net.ssl.trustStore", store.toString());
        System.setProperty("javax.net.ssl.trustStorePassword", password);
        var keys = KeyStore.getInstance(store.toFile(), password.toCharArray());
        var managers = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        managers.init(keys, password.toCharArray());
        var context = SSLContext.getInstance("TLS");
        context.init(managers.getKeyManagers(), null, null);
        return context;
    }
}
