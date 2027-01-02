# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added

- Added a link to the Polyfrost Discord in Mod Menu

### Changed

- Updated to OneConfig 1.12.1
- Raised the minimum Fabric Loader version to 0.19.5
- Settings that do nothing while PolySprint is off are grayed out

### Fixed

- Dedicated servers now ignore the mod instead of failing to start because OneConfig is missing
- The HUD now shows the riding text on Minecraft 1.21.1 and newer
- Toggle Sprint now shows as off in the HUD while a screen is open, like Toggle Sneak
- Vanilla's Sneak: Toggle option now works while PolySprint is off, even with Separate Keybind for Toggle Sneak on
- The `/polysprint` command now keeps the settings open instead of chat closing them right away
- Removed HUDs no longer stay in memory and keep updating after they are deleted or the profile is switched

## [1.3.9] - 2026-12-24

### Added

- Added an icon display mode to the HUD. Set Display Mode to Icons to show icons instead of text

### Changed

- Listed Minecraft 26.4.1 as supported on Modrinth and CurseForge
- Toggle Sneak now shows as off in the HUD while a screen is open, since you are not sneaking then

## [1.3.8] - 2026-12-12

### Changed

- Fly Boost works on multiplayer servers again, but on Hypixel only in Housing

## [1.3.7] - 2026-12-09

### Added

- Added support for Minecraft 26.4

### Changed

- Updated to OneConfig 1.11.2

### Removed

- Dropped support for Minecraft 1.21.4–1.21.10

## [1.3.6] - 2026-12-01

### Added

- Added Always Sprint
- Added an option for your normal sprint/sneak key to untoggle

### Fixed

- Fixed a bug with flying HUD text
- Fixed sprint turning on after flying when toggle sprint is off

## [1.3.5] - 2026-11-17

### Changed

- Updated to OneConfig 1.8.0

## [1.3.4] - 2026-11-13

### Removed

- Removed the HUD text reset button

### Fixed

- Registered saved toggle keybinds after the config loads

## [1.3.3] - 2026-10-23

### Added

- Added a mod icon to Mod Menu

### Fixed

- Fixed compatibility with other mods on 1.8.9

## [1.3.2] - 2026-10-04

### Changed

- Updated to OneConfig 1.2.10

### Removed

- Removed the Fabric API dependency on 1.8.9

### Fixed

- Fixed a minor bug with the toggle state

## [1.3.1] - 2026-09-24

### Added

- Ported to 1.8.9

### Changed

- Updated to OneConfig 1.2.6, or 1.2.7 on 1.8.9

### Fixed

- Stopped overwriting the HUD's hidden setting

## [1.3.0] - 2026-09-15

### Added

- Added support for Minecraft 26.3

### Changed

- Updated to OneConfig 1.2.0

## [1.2.2] - 2026-08-14

### Changed

- Added an explicit minimum OneConfig version of 1.1.0
- Disabled Fly Boost on multiplayer servers
- Improved compatibility with mods that read the raw sprint key state, such as ViaFabricPlus

### Fixed

- Fixed not being able to toggle sprint with the vanilla key while flying even if Fly Boost isn't enabled

## [1.2.1] - 2026-08-14

### Changed

- Updated to OneConfig 1.1.4

### Fixed

- Fixed the mod sometimes falsely saying "Flying" when you're not

## [1.2.0] - 2026-08-04

### Changed

- Updated to OneConfig 1.1.2

### Removed

- Removed the brackets option in favor of OneConfig's own brackets option

## [1.1.6] - 2026-08-03

### Changed

- Updated to OneConfig 1.0.14

### Fixed

- Fixed Unsneak on Flight Start waiting about a second instead of unsneaking as soon as flight starts
- Fixed most flight events being emitted twice
- Fixed other mods' changes to the flying state being skipped

## [1.1.5] - 2026-07-24

### Fixed

- Fixed a generally harmless invalid mixin on 1.21.1

## [1.1.4] - 2026-07-22

### Fixed

- Fixed the HUD saying "Descending" while it is cancelled out by holding the Jump key

## [1.1.3] - 2026-07-22

### Fixed

- Fixed the regular sprint key not working at all with a separate toggle sprint key on 1.21.1–1.21.4

## [1.1.2] - 2026-07-19

### Fixed

- Fixed PolySprint breaking vanilla Toggle Attack/Use

## [1.1.1] - 2026-07-19

### Changed

- Updated to OneConfig 1.0.1
- Gave the HUD a default position near the top left corner

### Fixed

- Fixed the HUD not being registered under PolySprint

## [1.1.0] - 2026-07-16

### Added

- Initial release for 1.21.1–26.2
- Added the Unsneak on Flight Start option
- Added the Show Sprint Text while Flying option

### Changed

- Disable W-Tap Sprint is now off by default

### Removed

- Dropped support for Minecraft 1.8.9 and 1.12.2

## [1.0.2] - 2025-10-24

### Changed

- Re-enabled Fly Boost on Hypixel, with a warning

### Fixed

- Fixed a rare NullPointerException

## [1.0.1] - 2024-06-24

### Added

- Added the ability to boost speed while flying, except on Hypixel
- Added the ability to reset all HUD text

## [1.0.0] - 2023-11-24

### Added

- Initial release
- Added OneConfig support
- Added an option to disable W-tapping to sprint

### Changed

- Split the 1.8.9 and 1.12.2 versions into separate jars

### Removed

- Removed the Essential dependency
