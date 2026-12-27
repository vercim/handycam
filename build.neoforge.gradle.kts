import org.gradle.api.tasks.Copy
import org.gradle.api.tasks.bundling.AbstractArchiveTask

plugins {
    java
    id("net.neoforged.moddev")
    id("me.modmuss50.mod-publish-plugin")
}

apply(from = rootProject.file("gradle/telemetrika.gradle.kts"))

val minecraftVersion = stonecutter.current.version
val modVersion = project.property("mod_version") as String
val publicModVersion = modVersion.substringBefore('-')
val publishVersion = "$publicModVersion+$minecraftVersion"
val javaVersion = (project.property("java_version") as String).toInt()
val releaseType = providers.gradleProperty("release_type")
    .orElse(if ("-alpha" in modVersion) "alpha" else if ("-beta" in modVersion) "beta" else "release")
    .get()

group = project.property("mod_group") as String
version = "$modVersion+$minecraftVersion-neoforge"
base.archivesName = project.property("mod_id") as String

java {
    toolchain.languageVersion = JavaLanguageVersion.of(javaVersion)
    withSourcesJar()
}

neoForge {
    version = project.property("neoforge_version") as String

    runs {
        register("client") {
            client()
            gameDirectory = file("run")
            programArgument("--username=Dev")
            ideName = "Handycam NeoForge Client"
        }
    }

    mods {
        register(project.property("mod_id") as String) {
            sourceSet(sourceSets["main"])
        }
    }
}

repositories {
    mavenCentral()
    maven("https://maven.shedaniel.me/") { name = "Shedaniel" }
}

dependencies {
    implementation("me.shedaniel.cloth:cloth-config-neoforge:${project.property("cloth_config_version")}")
}

tasks.processResources {
    val metadata = mapOf(
        "version" to modVersion,
        "minecraft_version" to minecraftVersion,
        "neoforge_version" to project.property("neoforge_version"),
        "neoforge_loader_version_range" to project.property("neoforge_loader_version_range"),
        "minecraft_version_range" to project.property("minecraft_version_range"),
        "cloth_config_version_range" to project.property("cloth_config_version_range"),
        "neoforge_icon_file_key" to project.property("neoforge_icon_file_key"),
        "neoforge_icon_blur_key" to project.property("neoforge_icon_blur_key"),
        "mixin_compatibility_level" to project.property("mixin_compatibility_level")
    )
    inputs.properties(metadata)
    filesMatching(listOf("META-INF/neoforge.mods.toml", "handycam.mixins.json")) { expand(metadata) }
    exclude("fabric.mod.json", "META-INF/mods.toml", "pack.mcmeta")
}

tasks.withType<JavaCompile>().configureEach {
    options.release = javaVersion
}

tasks.named("createMinecraftArtifacts") {
    dependsOn(tasks.named("stonecutterGenerate"))
}

tasks.named("verifyTelemetry") {
    inputs.file(tasks.named<AbstractArchiveTask>("jar").flatMap { it.archiveFile })
}

tasks.register<Copy>("buildAndCollect") {
    group = "build"
    description = "Builds NeoForge and copies its release JAR to the root build directory."
    val releaseJar = tasks.named<AbstractArchiveTask>("jar")
    dependsOn("build")
    from(releaseJar.flatMap { it.archiveFile })
    into(rootProject.layout.buildDirectory.dir("libs"))
}

publishMods {
    val releaseJar = tasks.named<AbstractArchiveTask>("jar")
    file.set(releaseJar.flatMap { it.archiveFile })
    version.set(publishVersion)
    changelog.set(providers.environmentVariable("RELEASE_CHANGELOG").orElse("See the GitHub release notes."))
    type.set(when (releaseType) {
        "release" -> STABLE
        "beta" -> BETA
        "alpha" -> ALPHA
        else -> error("Unsupported release_type '$releaseType'")
    })
    modLoaders.add("neoforge")

    curseforge {
        projectId.set(providers.gradleProperty("curseforge_project_id"))
        accessToken.set(providers.environmentVariable("CURSEFORGE_TOKEN"))
        displayName.set(publishVersion)
        minecraftVersions.add(minecraftVersion)
        client.set(true)
        server.set(false)
        requires("cloth-config")
    }

    modrinth {
        projectId.set(providers.gradleProperty("modrinth_project_id"))
        accessToken.set(providers.environmentVariable("MODRINTH_TOKEN"))
        displayName.set("Handycam $publicModVersion NeoForge")
        minecraftVersions.add(minecraftVersion)
        requires("cloth-config")
    }
}
