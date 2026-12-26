# Ghost Client — Fabric 1.21.11

Client-side Minecraft utility mod. Requires Java 21, Fabric Loader 0.18.x, and Fabric API.

## Build

Every push to `main` is built by GitHub Actions; download the JAR from the run's artifacts. Locally, install Gradle 9.2+ and run `gradle build`.

The distributable JAR is written to `build/libs/ghost-client-1.0.0.jar`.

## Install

Copy the built JAR into `.minecraft/mods`. Install Fabric Loader and the matching Fabric API first.

## Controls

- Right Shift: open/close module menu.
- Toggle Sprint: automatically sprints while moving (not while sneaking).
- Zoom: enable the module, then hold Use Item (right mouse by default) to zoom.
- Fullbright: enable the module to set vanilla brightness to its maximum (1.0).
- Module states are saved to `config/ghostclient.json`.

## Scope

This first build contains a working module registry, a configurable menu, persistent module toggles, and three active gameplay/visual utilities. Other listed modules are visible registry slots and are not implemented yet. This is not a claim that 1,600 finished features are already present.

## Visual update

- **Aspect ratio:** select 16:9 or 4:3 in the menu. This resizes the game window.
- **Custom Sky:** not working yet. The old sky hook was removed because it did not match 1.21.11.
- **Rainbow HUD:** an animated spectrum strip at the top of the HUD.

## AntiChat protection

A local incoming-chat filter with a master switch and separate controls for spam, duplicates, links, a Turkish/English toxicity list, common scams, suspicious Unicode and all-caps flooding. All are enabled by default. Filtering is client-side only and can produce false positives.
