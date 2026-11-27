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
| `26.1-fabric`, `26.1.2-fabric`, `26.2-fabric`, `26.3-fabric` | Fabric | 25 |
| `26.1-neoforge`, `26.1.2-neoforge`, `26.2-neoforge`, `26.3-neoforge` | NeoForge | 25 |

The matrix is declared once in [`settings.gradle.kts`](../settings.gradle.kts); per-target Java, Minecraft range, loader and library versions live in `versions/<target>/gradle.properties`. The active target for the convenience tasks is stored in `.sc_active_version`.

## Requirements

- JDK 25+ to launch Gradle (Fabric Loom 1.18 refuses to load on anything older); the toolchain that compiles each target (Java 17 for 1.20.1, 21 for 1.21.x, 25 for 26.x) is provisioned automatically. CI installs all three JDKs.
- Gradle resolves `dev.vercim.telemetrika:telemetrika` at the version pinned in `gradle.properties` from the private `vercim/telemetrika-lib` GitHub Packages registry. Set `githubPackagesUsername` and `githubPackagesPassword` in `~/.gradle/gradle.properties` using an account with package access and a classic token with `read:packages`. For a local library build, pass `-PtelemetrikaJar=/absolute/path/to/telemetrika-0.1.0.jar`. The build embeds the relocated library in every Handycam JAR, so players install Handycam and its usual mod dependencies.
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

A packaged JAR uses the HTTPS endpoint supplied by `-PtelemetrikaEndpoint` when it was built. Without that property the JAR has an empty endpoint and skips delivery unless you set a JVM override, even when Handycam's **General → Telemetry** setting is enabled.

Gradle dev clients send telemetry only when `-PtelemetryEndpoint` is supplied and the Handycam **General → Telemetry** setting is enabled. In Telemetrika's `worker/` directory, set `POSTHOG_PROJECT_TOKEN` and `POSTHOG_REGION` in the ignored `.dev.vars` file. Start the HTTPS Worker in a separate terminal. The `dev` script makes the Worker omit `authorized` from outgoing events. [Receiver setup](https://github.com/vercim/telemetrika-lib/blob/main/worker/README.md)

#### Windows (PowerShell)

This example assumes sibling checkouts under `$HOME\Documents\Git` and an existing loopback key, certificate, and Java truststore under `handycam\.gradle\telemetry-local`. If you need to set up TLS files first, follow the receiver setup linked above and the Java truststore instructions below.

In the first terminal, start the Worker. Keep the terminal open while testing. If the Worker is already running on port `8787`, go straight to the second terminal.

```powershell
$repos = Join-Path $HOME 'Documents\Git'
$tls = Join-Path $repos 'handycam\.gradle\telemetry-local'
Set-Location (Join-Path $repos 'telemetrika-lib\worker')
$workerEnvArgs = @()
if (!(Test-Path '.dev.vars') -and (Test-Path '.env.production')) {
    $workerEnvArgs = @('--env-file', '.env.production')
}
npm run dev -- --local --port 8787 --local-protocol https --https-key-path "$tls\loopback-key.pem" --https-cert-path "$tls\loopback.pem" @workerEnvArgs
```

The command uses `.dev.vars` when present. If only `.env.production` exists, it loads the PostHog token and region from that file. The Worker still runs locally with `COUNT_IN_STATISTICS=false`.

In the second terminal, switch to Handycam and check the receiver. Expect HTTP `400` and `invalid_snapshot` from the empty request. Then launch the client.

```powershell
Set-Location (Join-Path $HOME 'Documents\Git\handycam')
curl.exe -i --cacert .gradle/telemetry-local/loopback.pem -H 'Content-Type: application/json' --data-binary '{}' 'https://127.0.0.1:8787/v1/snapshots'
.\gradlew.bat runActiveClient '-PtelemetryEndpoint=https://127.0.0.1:8787/v1/snapshots' '-PtelemetryTrustStore=.gradle/telemetry-local/game-cacerts'
```

#### macOS / Linux

Start the Worker from `telemetrika-lib/worker`, using the paths to your TLS files.

```bash
npm run dev -- --local --port 8787 --local-protocol https --https-key-path path/to/loopback-key.pem --https-cert-path path/to/loopback.pem
```

In a second terminal, launch the client from the Handycam repository.

```bash
./gradlew runActiveClient -PtelemetryEndpoint=https://127.0.0.1:8787/v1/snapshots
```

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

In the enabled profile, wait at the main menu. In `logs/latest.log`, check for `Handycam telemetry snapshot collected` followed by `Handycam telemetry snapshot sent (HTTP 204)`. Telemetrika records `last_success` in its state file after delivery. Find `telemetrika_snapshot` in the PostHog project's event stream by the file's `installation_id`. Production charts filter for `authorized: true`, so the local event is visible in the event stream. Check the loader, versions, Global Intensity, experimental settings, and absence of `authorized`. Relaunch with that profile and check that a second snapshot is held until the seven-day interval expires. In a separate fresh profile, set `"telemetryEnabled": false` in `config/handycam.json` before launch and verify that no Telemetrika state directory is created.

### Tasks

| Task | What it does |
|---|---|
| `runActiveClient` | Runs the client of the active target |
| `buildActive` | Builds the active target |
| `buildAndCollect` | Builds every target and collects release JARs in `build/libs/` |
| `:<target>:build` | Builds one target explicitly (useful when investigating loader integration) |
| `clean buildAndCollect` | Fresh full build; use for release verification only |

Do not use `clean` routinely: it discards Gradle and Minecraft preparation work.

Collected release JARs are in `build/libs/` (for example `handycam-2.2.0-alpha+1.21.1-fabric.jar`). Per-target output is in `versions/<target>/build/libs/`.

Switch targets with the `Set active project to <target>` task: it updates `.sc_active_version` and rewrites the version- and loader-specific source blocks. Editing `.sc_active_version` by hand does not rewrite them (run the `Refresh active project` task afterwards), and a plain `gradlew :<target>:runClient` never does; the active target then compiles the stale sources. Commit with `26.3-fabric` active (the newest target and the configured `vcsVersion`; `Reset active project` restores it).

## Conditional sources

Shared code is ordinary Java. Loader-specific code uses Stonecutter conditions (`fabric`, `neoforge`, `forge`); the inactive loader's code appears commented out in the source tree:

```java
//? fabric {
fabricOnlyCall();
//?} else {
/*neoForgeOnlyCall();
*///?}
```

Minecraft-version conditions use version predicates, `//? if >=1.21.10 { ... //?} else if >=1.21.4 { ... //?} else { ... //?}`, and may combine with a loader constant (`//? if neoforge && >=1.21.10`). The block that is not active for the file's version is commented out, so write new code in the form the committed version (`26.3`) shows. Conditions cannot nest inside a commented-out loader block (Java has no nested block comments): use a combined condition or a flat chain instead.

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
2. Set the `PRODUCTION_TELEMETRY_ENDPOINT` Actions secret to `https://telemetrika-receiver.vercim.workers.dev/v1/snapshots`. To collect JARs with this endpoint locally, run one of these commands. Use the local JVM override for test runs of those JARs. [Test telemetry locally](#test-telemetry-locally)

   ```powershell
   .\gradlew.bat buildAndCollect '-PtelemetrikaEndpoint=https://telemetrika-receiver.vercim.workers.dev/v1/snapshots'
   ```

   ```bash
   ./gradlew buildAndCollect -PtelemetrikaEndpoint=https://telemetrika-receiver.vercim.workers.dev/v1/snapshots
   ```
3. Create and push the matching `v<mod_version>` tag.

   ```bash
   git tag v<mod_version>
   ```

   ```bash
   git push origin v<mod_version>
   ```

The tag workflow (`.github/workflows/release.yml`):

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
