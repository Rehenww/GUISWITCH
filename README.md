# GuiSwitch

A client-side Fabric HUD mod by **Renewww**. Built for Minecraft **1.21.11** and **1.21.1**.

## Install
1. Install Fabric Loader and Fabric API.
2. Put the GuiSwitch jar that matches your Minecraft version into `mods`.
3. Remove any older GuiSwitch jar.

## Keys (change them in Options > Controls)
| Key | Action |
| --- | --- |
| M | Control Center |
| ] | Quick Menu |
| K | Cinematic Mode |
| I | Expand the Island |
| H | Show / hide chat |
| U | Pin the tab list |
| Right Shift | Show / hide the HUD |
| N | Random block placing (off by default) |

## Features
- **35 HUD elements**: FPS, coordinates, armor, held items, item cooldowns, compass, keystrokes, CPS, keyboard,
  effects, block info, ping, memory, info cards and more.
- **Layout editor**: drag with mouse or finger, snap to grid or to other elements, resize from the corner,
  opacity slider, color, corner roundness, 1-pixel nudge, undo, reset.
- **Item Cooldown HUD**: icon, fill level and seconds left for every item on cooldown.
- **Cinematic Mode**: the HUD leaves the screen smoothly, with optional black bars and hidden hand.
- **Per element settings**, HUD transitions and a Combat HUD.
- **Damage HUD effect**, selected slot animation and hotbar spacing.
- **Auto preset**: HUD changes with combat, dimension, world or server, weather, time and gamemode.
- **Chat and tab list**: hide, fade, auto-hide and move.
- **Dynamic Island** with notifications (floating or notch shape).
- **Themes**, custom colors, 5 HUD styles, profiles.
- **Waypoints** with compass marks, on-screen markers and light beam.
- **Crosshair Studio**, damage indicator, world scanner.
- **Sky themes, clouds, pets and 3D cosmetics** (only you can see them).

## Good to know
- Client side only. Pets, hats, wings and sky changes are not visible to other players.
- Check the rules of a server before using information features such as the world scanner.
- Settings are saved in `config/guiswitch-hud.properties` (with a backup) and `config/guiswitch/`.

## Build
`python3 tools/mappings.py <version>` then `gradle build -Pmc=<version>` (Gradle 9.2.1, Java 21).
GitHub Actions builds both versions on every push.

## License
All rights reserved.

Minimap and world map (key J): explored places are saved in `config/guiswitch-map`.

LiteMiner (key B): shapeless, 3x3, 1x2 tunnel and stairs mining for singleplayer worlds, up to 1024 blocks, with outline preview. Hold B and scroll to change shape.

HUD elements for light level, portal coordinates and saturation.
