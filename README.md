<div align="center">

# ✦ Aurora Client

**A clean, lightweight PvP & QoL client for Minecraft 26.3**

Press <kbd>Right Shift</kbd> in game, and everything is one click away.

[![build](https://github.com/berkfpss/aurora-client/actions/workflows/build.yml/badge.svg)](https://github.com/berkfpss/aurora-client/actions/workflows/build.yml)
[![release](https://img.shields.io/github/v/release/berkfpss/aurora-client?color=6C7CFF)](https://github.com/berkfpss/aurora-client/releases/latest)
![minecraft](https://img.shields.io/badge/Minecraft-26.3-62B47A)
![loader](https://img.shields.io/badge/loader-Fabric-DBD0B4)
![license](https://img.shields.io/github/license/berkfpss/aurora-client?color=B07CFF)

**[⬇ Download](https://github.com/berkfpss/aurora-client/releases/latest)** · [Features](#-features) · [Install](#-install) · [Build](#-building)

<img src="docs/menu.png" alt="Aurora Client mod menu" width="100%">

</div>

## ✨ Highlights

- **A mod menu that feels like a real client.** A blurred, animated panel with searchable module cards. Toggle a module with one click, or open its options.
- **Drag-and-drop HUD editor.** Move any element and it snaps to edges and centre lines. Scroll over an element to resize it.
- **Customise everything.** Background, text shadow, scale, and 10 colours, including an animated **Chroma** rainbow.
- **Lightweight and fair.** Only visual and quality-of-life features that are allowed on servers. No cheats, no cosmetics, no bloat.
- **Built to never crash your game.** A broken HUD element switches itself off instead of taking the game down.

<img src="docs/hud.jpg" alt="HUD in game" width="100%">

<p align="center"><sub>FPS, CPS, ping, coordinates, potion timers, live keystrokes and armor durability, all on one screen.</sub></p>

## 🧩 Features

| Module | What it does |
| --- | --- |
| **FPS** | Frames per second |
| **CPS** | Clicks per second (left, optionally right) |
| **Keystrokes** | Animated WASD, mouse buttons with CPS, and space bar |
| **Coordinates** | XYZ position and facing direction |
| **Armor Status** | Armor and held item with colour-coded durability |
| **Potion Effects** | Active effects with level and time left |
| **Ping** | Your latency to the server |
| **Toggle Sprint** | Press sprint once to keep sprinting |
| **Zoom** | Hold <kbd>C</kbd> for smooth zoom, scroll to adjust |
| **Clock** / **Speed** / **Memory** | Real-world time, blocks per second, RAM usage |

### Smooth zoom
<img src="docs/zoom.jpg" alt="Zoom comparison" width="100%">

### Options for every module
<img src="docs/options.png" alt="Module options" width="100%">

### HUD editor
<img src="docs/editor.jpg" alt="HUD editor" width="100%">

### Make it yours
<img src="docs/chroma.jpg" alt="Chroma HUD without backgrounds" width="100%">

<p align="center"><sub>Same HUD with Chroma text and backgrounds turned off.</sub></p>

## 🎮 Controls

| Key | Action |
| --- | --- |
| <kbd>Right Shift</kbd> | Open / close the mod menu |
| <kbd>C</kbd> (hold) | Zoom; scroll while zooming to adjust |
| In the menu | Type to search, click a card to toggle it, **OPTIONS** for settings |
| In the HUD editor | Drag to move, scroll to resize, right-click for options, <kbd>R</kbd> to reset |

Both keys can be rebound in *Options → Controls → Aurora Client*.

## 📦 Install

1. Install [Fabric Loader](https://fabricmc.net/use/) for Minecraft **26.3**.
2. Download the latest `aurora-client-*.jar` from [Releases](https://github.com/berkfpss/aurora-client/releases/latest), and put it in your `.minecraft/mods` folder together with [Fabric API](https://modrinth.com/mod/fabric-api).
3. Launch the Fabric profile and press <kbd>Right Shift</kbd>.

Settings are saved to `config/aurora-client.json`.

## 🛠 Building

Requires JDK 25.

```sh
./gradlew build                                   # jar in build/libs/
./gradlew runClient                               # launch a dev client
./gradlew runClientGameTest                       # automated in-game test
AURORA_SHOWCASE=1 ./gradlew runClientGameTest     # also re-captures the README screenshots
```

The automated test boots a real client, joins a world, opens the menu with Right Shift, searches, opens the options page and the HUD editor, checks that zoom narrows the FOV, and toggles every module. CI builds every push, and pushing a `v*` tag publishes a release.

<details>
<summary><b>How it works</b></summary>

- **Modules** extend `Module`, and HUD elements extend `HudModule`/`TextHudModule`. Settings (`BoolSetting`, `NumberSetting`, `ColorSetting`) build the options page automatically.
- **HUD positions** are stored as fractions of the free screen space, so elements stay anchored to their edge at any window size or GUI scale. The first-run layout stacks elements by their real size, so nothing overlaps.
- **Rendering** goes through Fabric's `HudElementRegistry`. Two small mixins handle CPS counting (`MouseHandler`) and zoom (`Camera#calculateFov`).
- **Toggle Sprint** drives the vanilla toggle-sprint option, so it behaves exactly like the game expects.

</details>

## 📄 License

[MIT](LICENSE)
