# GuiSwitch 1.5.1 (Minecraft 1.21.1, Fabric) - by Renewww

## Install
Put `GuiSwitch-1.5.1+1.21.1.jar` in `mods`, remove the older GuiSwitch jar. Needs Fabric API.

## Keys (changeable in Options > Controls)
M = Control Center, ] = Quick Menu, Right Shift = show/hide HUD, N = random block placing.

## Features
- **Control Center**: Dashboard, HUD, Island, Notifications, Themes, Colors & Shape, Crosshair, Sound, Profiles,
  Statistics, Effects, Extras, About.
- **HUD**: 30 elements (incl. CPS and a full keyboard), 4 types (Transparent, Dynamic, Outline, Text only), presets (Full, Minimal, PvP, Survival), layout editor with per-element position, size,
  text color and opacity.
- **Dynamic Island**: item, achievement, health, armor, tool, biome, dimension, effect, death and XP level.
- **Notification Center**: last 100 notifications of this game session, filter, clear all.
- **Themes**: 17 presets plus Custom RGB; 20 HUD text colors; corner roundness; HUD background opacity; 4 save slots; export/import.
- **Crosshair Studio**: 6 shapes, size, thickness, gap, dot, outline, RGB, dynamic, 4 presets.
- **Sounds**: click, hover (Quick Menu), open/close, notification, volume. Resource packs can replace `guiswitch:ui.*`.
- **Profiles**: new, load, overwrite, rename, delete.
- **Statistics**: read from the last saved singleplayer world.

- **World Scanner**: counts and nearest hostile mobs, animals, villagers, items; block light and nearby lava; HUD box.
  Island alerts for approaching mobs and nearby villages (a village means 2+ villagers loaded nearby).
- **Damage indicator**: screen edge color and effect by damage type, attacker direction, numbers, damage you deal and mob HP.

## Files (config folder)
`guiswitch-hud.properties` (+ `.bak`), `guiswitch/profiles/`, `guiswitch/themes/`.

## Not included
- Custom startup / world loading screen (world loading only shows the small glass card from before).
- Changes to vanilla menu and inventory textures (removed in 1.4.2).
- Media player widget: Minecraft cannot read other music apps on the phone.
- Theme colors apply to GuiSwitch screens and HUD only.
- No statistics on multiplayer servers. Notification history is not saved after closing the game.

## Building
The JAR was compiled with `javac` against small hand-written stubs (see `stubs/`), with intermediary names.
`build.gradle` is provided for a normal Loom build but **has not been run**.
