import org.gradle.language.jvm.tasks.ProcessResources
import java.net.URI

val relocatedCore = rootProject.tasks.named("relocateTelemetrika")
val coreClasses = files(relocatedCore)
val telemetryEndpoint = providers.gradleProperty("telemetrikaEndpoint").orElse("https://telemetrika-receiver.vercim.workers.dev/v1/snapshots").map { value ->
    if (value.isNotEmpty()) {
        val endpoint = runCatching { URI(value) }.getOrNull()
        require(endpoint != null && endpoint.scheme.equals("https", ignoreCase = true) && endpoint.host != null &&
            endpoint.rawPath == "/v1/snapshots" && endpoint.rawUserInfo == null &&
            endpoint.rawQuery == null && endpoint.rawFragment == null) {
            "telemetrikaEndpoint must be an HTTPS /v1/snapshots URL without credentials, a query, or a fragment."
        }
    }
    value
}

dependencies.add("compileOnly", coreClasses)

tasks.withType<JavaExec>().matching { it.name == "runClient" }.configureEach {
    val enabled = providers.gradleProperty("telemetry").orNull != "false"
    val endpoint = providers.gradleProperty("telemetryEndpoint").orNull
        ?: if (enabled) "https://127.0.0.1:8787/v1/snapshots" else ""
    systemProperty("handycam.telemetry.endpoint", endpoint)
    val store = providers.gradleProperty("telemetryTrustStore").orNull
        ?: ".gradle/telemetry-local/game-cacerts".takeIf {
            endpoint.startsWith("https://127.0.0.1:") && rootProject.file(it).isFile
        }
    store?.let { path ->
        val trustStore = rootProject.file(path)
        require(trustStore.isFile) { "telemetryTrustStore does not point to a file: $trustStore" }
        systemProperty("javax.net.ssl.trustStore", trustStore.absolutePath)
    }
}

tasks.named<ProcessResources>("processResources") {
    dependsOn(relocatedCore)
    from(coreClasses.elements.map { zipTree(it.single().asFile) }) {
        include("dev/vercim/handycam/internal/telemetrika/**", "META-INF/LICENSE-Telemetrika")
    }
    inputs.property("telemetrikaEndpoint", telemetryEndpoint)
    filesMatching("handycam-telemetry-endpoint.txt") {
        expand(mapOf("telemetrikaEndpoint" to telemetryEndpoint.get()))
    }
}
