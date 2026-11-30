# Aurora Client

A clean, lightweight PvP & QoL client for **Minecraft 26.3** (Fabric).
Press **Right Shift** in game to open the mod menu.

[![build](https://github.com/berkfpss/aurora-client/actions/workflows/build.yml/badge.svg)](https://github.com/berkfpss/aurora-client/actions/workflows/build.yml) [![release](https://img.shields.io/github/v/release/berkfpss/aurora-client)](https://github.com/berkfpss/aurora-client/releases/latest)

![Mod menu](docs/menu.png)

## Features

| Module | What it does |
| --- | --- |
| **FPS** | Frames per second |
| **CPS** | Clicks per second (left, optionally right) |
| **Keystrokes** | Animated WASD, mouse buttons with CPS, and space bar |
| **Coordinates** | XYZ position and facing direction |
| **Armor Status** | Armor and held item with colour-coded durability |
| **Potion Effects** | Active effects with level and time left |
| **Ping** | Latency to the server |
| **Toggle Sprint** | Press sprint once to keep sprinting |
| **Zoom** | Hold **C** to zoom smoothly, scroll to adjust |
| **Clock** / **Speed** / **Memory** | Real time, blocks per second, RAM usage |

Every HUD element can be dragged, resized, recoloured (including an animated *Chroma* colour), and given a background or shadow.

| Options | HUD editor |
| --- | --- |
| ![Options](docs/options.png) | ![HUD editor](docs/editor.png) |

| In game | Zoom |
| --- | --- |
| ![HUD](docs/hud.png) | ![Zoom](docs/zoom.png) |

## Controls

| Key | Action |
| --- | --- |
| `Right Shift` | Open / close the mod menu |
| `C` (hold) | Zoom; scroll while zooming to adjust |
| In the menu | Type to search, click a card to toggle it, **OPTIONS** for settings |
| In the HUD editor | Drag to move, scroll to resize, right-click for options, `R` to reset |

Both keys can be rebound in *Options → Controls → Aurora Client*.

## Install

1. Install [Fabric Loader](https://fabricmc.net/use/) for Minecraft 26.3.
2. Download the latest jar from [Releases](https://github.com/berkfpss/aurora-client/releases/latest), then put it and [Fabric API](https://modrinth.com/mod/fabric-api) in your `.minecraft/mods` folder.
3. Launch the Fabric profile.

Settings are saved to `config/aurora-client.json`.

## Building

Requires JDK 25.

```sh
./gradlew build            # jar in build/libs/
./gradlew runClient        # launch a dev client
./gradlew runClientGameTest  # automated in-game test (boots the game, opens the menu, checks zoom, takes screenshots)
```

## Design notes

- **No cheats.** Only visual and quality-of-life features that are allowed on servers. Toggle Sprint uses the vanilla toggle-sprint option.
- **Fault-tolerant HUD.** If a HUD element throws an error, it disables itself. It never crashes the game.
- **Resolution-independent layout.** Positions are stored as fractions of the free screen space, so elements stay anchored when the window or GUI scale changes. The first-run layout stacks elements by their real size, so nothing overlaps.

## License

MIT
