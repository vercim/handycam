# Development, CI, and Release

How to build, run, test, and release Handycam. For per-Minecraft-version API notes and porting, see [VERSION_NOTES.md](VERSION_NOTES.md). User-facing release notes live in [../CHANGELOG.md](../CHANGELOG.md).

Handycam uses one [Stonecutter](https://stonecutter.kikugie.dev/) repository: a single shared source tree builds every Minecraft version and loader. Do not create long-lived per-version branches.

## Target matrix

| Target | Loader | Java |
|---|---|---:|
| `1.20.1-fabric` | Fabric | 17 |
| `1.20.1-forge` | Forge | 17 |
| `1.21.1-fabric`, `1.21.4-fabric`, `1.21.10-fabric`, `1.21.11-fabric` | Fabric | 21 |
| `1.21.1-neoforge`, `1.21.4-neoforge`, `1.21.10-neoforge`, `1.21.11-neoforge` | NeoForge | 21 |
| `26.1-fabric`, `26.1.2-fabric`, `26.2-fabric`, `26.3-fabric`, `26.4-fabric`, `26.4.1-fabric` | Fabric | 25 |
| `26.1-neoforge`, `26.1.2-neoforge`, `26.2-neoforge`, `26.3-neoforge`, `26.4-neoforge`, `26.4.1-neoforge` | NeoForge | 25 |

The matrix is declared once in [`settings.gradle.kts`](../settings.gradle.kts); per-target Java, Minecraft range, loader and library versions live in `versions/<target>/gradle.properties`. The active target for the convenience tasks is stored in `.sc_active_version`.

## Requirements

- JDK 25+ to launch Gradle (Fabric Loom requires Java 25); the toolchain that compiles each target (Java 17 for 1.20.1, 21 for 1.21.x, 25 for 26.x) is provisioned automatically. CI installs all three JDKs.
- Gradle resolves `dev.vercim:telemetrika` at the version pinned in `gradle.properties` from the private `vercim/telemetrika` GitHub Packages registry. Set `githubPackagesUsername` and `githubPackagesPassword` in `~/.gradle/gradle.properties` using an account with package access and a classic token with `read:packages`. For a local library build, pass `-PtelemetrikaJar=/absolute/path/to/telemetrika-0.1.1.jar`. The build embeds the relocated library in every Handycam JAR, so players install Handycam and its usual mod dependencies.
- Windows: PowerShell, use `.\gradlew.bat`.
- macOS / Linux: use `./gradlew`; if it is not executable:

  ```bash
  chmod +x gradlew
  ```

- To force a specific launcher JDK, on macOS:

  ```bash
  export JAVA_HOME=$(/usr/libexec/java_home -v 25)
  ```

  on Windows (PowerShell):

  ```powershell
  $env:JAVA_HOME = "C:\path\to\jdk-25"
  ```

## Commands

### Windows (PowerShell)

Select the active target (any target from the matrix; this rewrites the sources for it):

```powershell
.\gradlew.bat "Set active project to 1.21.1-fabric"
```

```powershell
.\gradlew.bat runActiveClient
```

```powershell
.\gradlew.bat buildActive
```

```powershell
.\gradlew.bat buildAndCollect
```
```powershell
.\gradlew.bat :1.21.1-neoforge:build
```

### macOS / Linux

Select the active target (any target from the matrix; this rewrites the sources for it):

```bash
./gradlew "Set active project to 1.21.1-fabric"
```

```bash
./gradlew runActiveClient
```

```bash
./gradlew buildActive
```

```bash
./gradlew buildAndCollect
```
```bash
./gradlew :1.21.1-neoforge:build
```

### Test telemetry locally

Packaged JARs use the production receiver by default. To override it at build time, pass `-PtelemetrikaEndpoint=https://127.0.0.1:8787/v1/snapshots` or use `-PtelemetrikaEndpoint=` to disable delivery in the JAR. The JVM override and the in-game telemetry setting still apply.

For a Gradle client, use Node.js 24 and run `npm ci` once in `telemetrika/worker`. With sibling checkouts and TLS files in `.gradle/telemetry-local/`, run these commands in separate terminals. Enable **General → Telemetry** in Handycam.

1. From `telemetrika/worker`, run `npm run dev:https`. The [receiver](https://github.com/vercim/telemetrika/blob/main/worker/README.md#run-handycam-locally) uses `loopback-key.pem` and `loopback.pem`. Configure PostHog in `.dev.vars`. If absent, the command loads `.env.production` when available. Events reach the configured project without the statistics marker.
2. From Handycam, run `.\gradlew.bat runActiveClient` (Windows) or `./gradlew runActiveClient` (macOS/Linux).

`runClient` and `runActiveClient` default to `https://127.0.0.1:8787/v1/snapshots`. Use `-Ptelemetry=false` to skip delivery or `-PtelemetryEndpoint=https://127.0.0.1:PORT/v1/snapshots` to override the endpoint. Gradle uses `.gradle/telemetry-local/game-cacerts` when present for this loopback address, otherwise the JVM truststore applies. An explicit `-PtelemetryTrustStore` must exist.

The game starts even if the Worker is offline. When delivery is due, a failed connection triggers retries after 5 and then 30 minutes. After three failures delivery stops until restart. There is no production fallback. Plain `npm run dev` serves HTTP for curl checks.

The Gradle shortcut sets the same JVM override as the packaged JAR test below. Both use `config/handycam-telemetry-test/telemetrika/` within the game profile. Switching between override URLs keeps that profile's UUID and seven-day timer.

The game JVM must trust the receiver certificate. For a self-signed certificate, copy the game JDK's `lib/security/cacerts` to a local file and import the receiver certificate with `keytool -importcert -alias handycam-telemetry-loopback -file path/to/loopback.pem -keystore path/to/game-cacerts`. Add `-PtelemetryTrustStore=path/to/game-cacerts` to the Gradle command. Relative paths resolve from the repository root. When calling `gradlew.bat` from PowerShell, quote each complete `-Pname=value` argument, including `'-PtelemetryTrustStore=path/to/game-cacerts'`.

If a valid snapshot returns HTTP `503` with `analytics_unavailable`, check the PostHog token and region in the local Worker configuration.

For a specific target, replace `runActiveClient` with `:<target>:runClient`.

To test an existing JAR against the local Worker with a self-signed certificate, add both JVM arguments to a clean launcher profile.

```text
-Dhandycam.telemetry.endpoint=https://127.0.0.1:8787/v1/snapshots
-Djavax.net.ssl.trustStore="/absolute/path/to/game-cacerts"
```

Replace the truststore path with the absolute path to the `game-cacerts` file containing the local Worker's certificate. For a password-protected PKCS12 truststore, also add `-Djavax.net.ssl.trustStorePassword=changeit`, using the password of your local copy if it differs. The endpoint override uses `config/handycam-telemetry-test/telemetrika/` for the installation ID and delivery timestamps.

To test the embedded endpoint, build with `-PtelemetrikaEndpoint=https://127.0.0.1:8787/v1/snapshots` and pass the truststore arguments above without the endpoint override. This uses `config/telemetrika/`.

Search `logs/latest.log` for `Handycam telemetry`. Initialization identifies a local or remote receiver and whether the endpoint came from the JAR or a JVM override. An empty endpoint or disabled setting is logged once. Deferred deliveries and scheduled retries include the next check time in UTC. Initialization alone does not confirm delivery.

In the enabled profile, wait at the main menu. In `logs/latest.log`, check for `Handycam telemetry snapshot collected` followed by `Handycam telemetry snapshot sent (HTTP 204)`. Telemetrika records `last_success` in its state file after delivery. Find `telemetrika_snapshot` in the PostHog project's event stream by the file's `installation_id`. Production charts filter for `authorized: true`, so the local event is visible in the event stream. Check the loader, versions, Global Intensity, experimental settings, and absence of `authorized`. Relaunch with that profile and check that a second snapshot is held until the seven-day interval expires. In a separate fresh profile, set `"telemetryEnabled": false` in `config/handycam.json` before launch and verify that no Telemetrika state directory is created.

### Tasks

| Task | What it does |
|---|---|
| `runActiveClient` | Runs the active client with [local telemetry](#test-telemetry-locally) by default |
| `verifyTelemetry` | Checks the final JAR for every target (or `:<target>:verifyTelemetry` for one). Runs during `build`. Verifies the configured endpoint, relocated SDK, integration and license and runs one shared SDK delivery test against a temporary loopback HTTPS server. Checks HTTP 204 and saved state without Minecraft, Wrangler or PostHog. |
| `buildActive` | Builds the active target |
| `buildAndCollect` | Builds every target and collects release JARs in `build/libs/` |
| `:<target>:build` | Builds one target explicitly (useful when investigating loader integration) |
| `clean buildAndCollect` | Fresh full build; use for release verification only |

Do not use `clean` routinely: it discards Gradle and Minecraft preparation work.

Collected release JARs are in `build/libs/` (for example `handycam-2.2.0-alpha+1.21.1-fabric.jar`). Per-target output is in `versions/<target>/build/libs/`.

Switch targets with the `Set active project to <target>` task: it updates `.sc_active_version` and rewrites the version- and loader-specific source blocks. Editing `.sc_active_version` by hand does not rewrite them (run the `Refresh active project` task afterwards), and a plain `gradlew :<target>:runClient` never does; the active target then compiles the stale sources. Commit with `26.4.1-fabric` active (the newest target and the configured `vcsVersion`; `Reset active project` restores it).

## Conditional sources

Shared code is ordinary Java. Loader-specific code uses Stonecutter conditions (`fabric`, `neoforge`, `forge`); the inactive loader's code appears commented out in the source tree:

```java
//? fabric {
fabricOnlyCall();
//?} else {
/*neoForgeOnlyCall();
*///?}
```

Minecraft-version conditions use version predicates, `//? if >=1.21.10 { ... //?} else if >=1.21.4 { ... //?} else { ... //?}`, and may combine with a loader constant (`//? if neoforge && >=1.21.10`). The block that is not active for the file's version is commented out, so write new code in the form the committed version (`26.4.1`) shows. Conditions cannot nest inside a commented-out loader block (Java has no nested block comments): use a combined condition or a flat chain instead.

Keep conditions as narrow as practical. If a whole entry point is loader-specific, keep its `package` declaration outside the conditional block so the inactive target generates a valid, otherwise empty source file. Minecraft-version differences are expressed the same way, next to the affected code (see [VERSION_NOTES.md](VERSION_NOTES.md)).

## CI

The build workflow (`.github/workflows/build.yml`) runs on pushes to `main` and pull requests only when build-relevant files change:

- `src/**`;
- Gradle, Stonecutter, wrapper, or build-script files;
- `.github/workflows/build.yml`.

Documentation-only changes (including `docs/`, `README.md`, `CHANGELOG.md`) do not start it. CI builds every target and verifies one release JAR per target.

Build and release workflows need read access to the Telemetrika package. If the workflow token lacks access, set the `PACKAGES_READ_USERNAME` Actions variable and the `PACKAGES_READ_TOKEN` Actions secret for a package reader. [GitHub Packages authentication](https://docs.github.com/en/packages/working-with-a-github-packages-registry/working-with-the-gradle-registry#authenticating-to-github-packages)

A change is ready to merge when:

- every target compiles and produces its release JAR;
- each JAR contains and registers `handycam.mixins.json`;
- loader-specific classes do not leak into the other loader's JAR;
- camera and config behavior stay compatible with the previous release.

## Packaged-JAR validation

IDE runs are not enough for loader or Mixin changes (1.3.2 shipped a JAR without the Mixin config registered; effects worked in the IDE only). Before releasing:

- launch the Fabric JAR with Fabric API, Cloth Config, and Mod Menu;
- launch the NeoForge JAR with Cloth Config;
- launch the Forge JAR with Cloth Config (the Forge build writes a `handycam.refmap.json`; only the packaged JAR proves it maps every target);
- verify config loading and saving;
- [verify local telemetry delivery](#test-telemetry-locally);
- verify the F10 effects toggle;
- verify first-person camera, crosshair compensation, and damage, bow, food, explosion, jump, and landing effects;
- inspect both JARs if a Mixin works in development but not in the packaged mod.

Use a clean client profile each time.

## Changelog

[`CHANGELOG.md`](../CHANGELOG.md) is user-facing and is also published as the release notes, so it must be updated together with the version.

- One section per version, newest first: `## [<mod_version>] - YYYY-MM-DD` (the version is exactly `mod_version` from `gradle.properties`, including any `-alpha` / `-beta` suffix).
- Group entries under `###` headings already in use: `Overall`, `Effects`, `Config`, `Fixes`, `Architecture`, `Compatibility`, `Documentation`. Short bullets, one change each.
- Describe changes visible to players or integrators; skip internal-only edits (typos, CI path filters).
- Do not put other `## [` headings inside a version's section: the release workflow publishes everything between its heading and the next `## [`.
- Work not yet released may be collected under `## [Unreleased]` at the top and renamed to the version when releasing.

## Release

1. Update `mod_version` in `gradle.properties` and add its section to `CHANGELOG.md`.
2. Verify that the deployed [Telemetrika receiver](https://github.com/vercim/telemetrika/blob/main/worker/README.md#deploy-the-handycam-production-receiver) accepts the `config_version` reported by Handycam. Starting with 2.2.0-alpha, the receiver accepts integer config versions from 5 onward. Update the receiver before shipping new telemetry fields. An unsupported version or field returns HTTP 400 and the client stops delivery for that session.
3. Set the `PRODUCTION_TELEMETRY_ENDPOINT` Actions secret to `https://telemetrika-receiver.vercim.workers.dev/v1/snapshots`. Local builds already use this production endpoint. Use the local JVM override for test runs of those JARs. [Test telemetry locally](#test-telemetry-locally)

   ```powershell
   .\gradlew.bat buildAndCollect
   ```

   ```bash
   ./gradlew buildAndCollect
   ```
4. Merge the release changes into `main`, then tag the latest commit on `origin/main` and push the tag.

   ```bash
   git fetch origin main
   git tag v<mod_version> origin/main
   ```

   ```bash
   git push origin v<mod_version>
   ```

The tag workflow (`.github/workflows/release.yml`):

- blocks the publish job unless the tagged commit matches the tip of `main` when the check runs. If `main` advances before the check, the older tag fails;
- validates that the tag matches `mod_version` and that the changelog has a section for it;
- rejects pre-release suffixes other than `-alpha` / `-beta` (they become alpha / beta releases on the platforms);
- builds every target with `clean build` and verifies that each release JAR includes the Telemetrika client, its license, and the configured production endpoint;
- verifies the publishing variables and secrets exist, and refuses to overwrite an existing GitHub release;
- publishes every target to Modrinth and CurseForge, then creates the GitHub release with the changelog section as notes;
- posts the changelog to Discord through a webhook and pings the updates role (best effort: skipped when `DISCORD_WEBHOOK_URL` is unset, nobody is pinged when `DISCORD_ROLE_ID` is unset, and a failure does not fail the run).

It needs the repository variables `MODRINTH_PROJECT_ID` and `CURSEFORGE_PROJECT_ID`, and the secrets `MODRINTH_TOKEN` and `CURSEFORGE_TOKEN`; the optional secret `DISCORD_WEBHOOK_URL` enables the Discord post, and the optional variable `DISCORD_ROLE_ID` sets the role it pings. Never put tokens or webhook URLs in repository files. A published version cannot be re-released: fix forward with a new version and tag.

## Troubleshooting

- **"Dependency requires at least JVM runtime version 25"** → Gradle was launched with an older JDK; launch it with JDK 25+ (`JAVA_HOME`, or `setup-java` in CI).
- **Transparent world in dev** → the game runs on the wrong JDK; use the target's own toolchain (17 for 1.20.1, 21 for 1.21.x, 25 for 26.x).
- **"Cannot find symbol" for the baseline's classes (`UseAnim`, `GuiGraphics`, `KeyBindingHelper`) on a newer target** → the sources were not rewritten for it, usually because `.sc_active_version` was edited by hand or a `:<target>:` task was run directly; run `Set active project to <target>`. Other "cannot find symbol" errors: check the conditional blocks of that file.
- **Wrong client runs** → run `Set active project to <target>`, then `runActiveClient`.
- **Mod loads but nothing happens in the packaged JAR** → the Mixin config is not registered for that loader; inspect the JAR metadata.
- **"Mod development has not been enabled yet" in `build.forge.gradle.kts`** → inside `legacyForge { }` a script `val` named like an extension property (`minecraftVersion`) is shadowed; compute the value outside the block.
- **A new world never opens with `--quickPlaySingleplayer`** → a world saved by an older Minecraft may ask for an upgrade (26.2 and later) or use an old layout (26.1); generate the test world with that version's server.
