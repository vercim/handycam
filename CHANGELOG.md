## [Unreleased]

### Config
- Hid the scrollbar in the settings sidebar. Use the mouse wheel to scroll through the links.

### Overall
- Added a Russian translation of the Handycam description in Fabric's Mod Menu and the Forge and NeoForge mod lists.

## [2.1.1] - 2026-12-26

### Config
- Removed dashes from sidebar heading labels and made toggle links translucent until hovered.
- Removed four redundant tooltips for eating, drinking, explosions and lightning. Experimental tooltips now start with “Experimental!” in English and “Эксперимент!” in Russian.
- Clarified camera tilt, lead and lag, and crosshair motion in Mouse & Crosshair. Sliders now show percentages, with 100% as the default.
- Select a toggle in the sidebar to jump to its settings.
- Removed redundant tooltips from repeated angle, strength, frequency and recovery sliders.
- Turn on Disable Vanilla FOV Effects to suppress vanilla FOV changes such as sprinting and drawing a bow.
- Updated English and Russian setting names and tooltips to explain each effect on its own.
- General now contains only Handycam Effects and Global Intensity. The other six settings moved to Advanced, directly below General.
- Replaced the beta labels on experimental settings with [E] and marked their tooltips as experimental.
- Added Hide Hands under General to hide both hands and held items in first person.
- Combined front and rear camera effects into one toggle. It starts enabled if either view previously had effects enabled.
- Added Advanced Settings to show per-effect intensity and decay controls. Global intensity stays visible.
- Moved noise detail, vertical walking bounce and crosshair shrink amount to handycam.json. Custom values are preserved.
- Shortened the default shake after jumps, damage and explosions.
- Added Hide Crosshair under General to hide the crosshair and its attack indicator while keeping the rest of the HUD visible.
- Moved all settings to one scrollable page with a sidebar for category navigation.

### Fixes
- Drawing a bow no longer suppresses breathing or idle motion when bow effects are disabled.
- Turning effects off with F10 or in settings now restores hands, held items, the default crosshair and vanilla FOV effects.
- Crosshair drift and bow crosshair shrink settings are hidden while Hide Crosshair is on.
- Shared shake settings remain available when lightning is enabled and explosions are off.

## [2.1.0-beta] - 2026-10-16

### Compatibility
- Added Minecraft 1.20.1 support for Fabric and Forge.
- Added Minecraft 1.21.4, 1.21.10, 1.21.11, 26.1, 26.1.2, 26.2, and 26.3 support for Fabric and NeoForge.
### Fixes
- Improved display of the mod version in-game (from 2.1.0-beta+26.3-fabric to 2.1.0-beta)

## [2.0.1-beta] - 2026-10-11

### Compatibility
- Updated dependencies for Minecraft 1.21.1: Fabric Loader 0.19.5, Fabric API 0.116.17, Mod Menu 11.0.5, NeoForge 21.1.259. Fabric API and NeoForge minimum versions now match these.

### Architecture
- Updated build tooling: Gradle 9.8.1, Stonecutter 0.9.8, Loom Back Compat 0.4.3, Fabric Loom 1.18.4, NeoForge ModDevGradle 2.0.148, Mod Publish Plugin 2.2.1, and the GitHub Actions used by CI.

### Effects
- Camera shake now shrinks while zoomed in, so a spyglass or a zoom mod such as Zoomify no longer magnifies it.

### Config
- Lowered the default Global Intensity by 20%. Configs still on the old default are migrated automatically.

### Fixes
- Disabling Enable Vanilla FOV no longer blocks spyglass zoom or zoom mods such as Zoomify.
- Fixed uncontrolled camera shaking while lying in a bed. Effects now fade out while sleeping and ignore mouse movement and bed bounce.

## [2.0.0-alpha] - 2026-07-28

### Architecture
- Replaced the Architectury multi-project layout with Stonecutter.
- Added a single shared source tree for Minecraft 1.21.1 Fabric and NeoForge.
- Added aggregate `buildAndCollect`, active-target development tasks, and tag-driven publishing.

### Compatibility
- Preserved the existing Minecraft 1.21.1 camera behavior and configuration format.
- Kept Fabric API, Cloth Config, and Mod Menu integration on Fabric.
- Kept Cloth Config and the native config screen integration on NeoForge.

### Documentation
- Updated build, development, release, and future multiversion guidance for Stonecutter.

## [1.3.2] - 2026-07-03

### Fixes
- Fixed release packaging so `handycam.mixins.json` is registered in the packaged jar. Effects could work in IDE testing but not in a real game client.

## [1.3.1] - 2026-06-30

### Config
- Renamed the `Tilt` config tab to `Directional`.
- Fixed slider defaults and config version migration.

## [1.3.0] - 2026-06-28

### Overall
- Keybind to disable effects

### Effects
- Random tilt direction for the `Eat & Drink` layer (configurable)
- New `Explosions` layer (configurable)

### Config
- Added Russian translation for the configuration

## [1.2.1] - 2026-06-25

### Overall
- `Architectury API` is no longer required
- Dependency requirements have been lowered

### Config
- `Crouch & Jump` tabs merged
- `Swing & Damage` tabs merged
- `Bow & Crossbow` tab renamed

> Please report any [issues](https://github.com/vercim/handycam/issues) if you encounter problems with dependency versions
