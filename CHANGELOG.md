# Changelog

## 1.20.0
- Added: a thin accent line on top of HUD boxes (on by default), with its own color, thickness 1-4 and on/off.
- Added: HUD themes Transparent, Glass, Solid, Minimal, Gradient, Neon and Custom ("Classic" keeps the old look).
- Added: a theme per HUD element in Per element settings.
- Added: custom theme fill color, border color, border on/off and opacity.
- Added: "Themes" tab on the HUD page.
- Changed: smoother rounded HUD borders; boxes fade in when the theme changes.
- Glass is a frosted-glass look without real blur.

## 1.19.0
- Added: mobs and players on the maps now show their head, cut from the game's own textures (resource packs included).
- Added: mob names under the heads on the world map (zoom 1x and closer).
- Added: "Mob heads" and "Mob names" switches in the world map options.
- Added: villagers, golems and other passive creatures now appear on the maps.
- Changed: the world map renders at twice the resolution when still, at 0.5x and 1x zoom.
- Mobs without a head picture (including modded mobs) still show as a colored dot.

## 1.18.0

- New: explosion effects for TNT, creepers, End crystals, beds and other explosions: shockwave, rising fireball, sparks and smoke, screen flash and HUD shake. Styles Fire, Soul, Magic, Confetti or Off, under Effects, Visual FX.

## 1.17.1

- Fixed: the Health/Hunger/XP bar trail disappeared when the game stuttered.

## 1.17.0

- New: cave map for the minimap and world map. It turns on by itself underground (Auto), or set Off / Always. Saved in layers 16 blocks high, separate from the surface map.

## 1.16.0

- World map: tap a pin to select it and track it, dotted line to the tracked waypoint, distance, direction and Nether/Overworld coordinates for the selected spot.
- World map: look at the Overworld, Nether and End maps, chunk grid, hide buttons, double tap to zoom, edge marker when you are off screen.
- Fixed: zooming far out re-read map files from disk again and again and could stutter.
- Fixed: a crash while saving could damage a map file, and a damaged map file was overwritten.

## 1.15.0

- New: Visual FX tab (Effects page): HUD glow, gradient edge, soft shadow, hit pulse on the crosshair, hit and slot sparks, bar trail for Health/Hunger/XP, profile sweep.
- New: presets Off, Soft, Neon and Party, plus save and load your own; colours, length and strength; FX on/off per HUD element.
- New: menu open and close style (Zoom, Slide up, Slide side, Fade).
- Fixed: the death waypoint was not saved when the waypoint list was full.
- Fixed: loading a profile removed themes you saved after that profile was made.

## 1.14.1

- Fixed auto sprint with the game option "Sprint: Toggle".
- Spawn marks no longer show under open sky during the day, or on slabs.
- Spawn marks now surround you evenly in large dark areas.

## 1.14.0

- Auto sprint (Extras).
- Mob spawn marks: red crosses on dark floors nearby (Extras).
- Island alerts for bedtime and a full inventory.
- Delete waypoints from the world map list.
- Fixed overlapping buttons on the Island page.

## 1.13.1

- Fixed striped patches on the map around the player.
- Fixed bright lines where the loaded area ends.

## 1.13.0

- Map colors: stronger terrain relief, richer colors, clearer shallow and deep water, less speckle when zoomed out.
- World map: two more zoom levels, mobs and players shown.
- Minimap: new "Huge" size and "Wide" zoom.
- Dynamic Island: smooth round corners at screen resolution, always rounded.

## 1.12.0

- New default menu style "Block board": big colored tiles for Map, LiteMiner, HUD, Style and Pet & Outfit.
- The older menu styles are still available in All settings > Menu style.

## 1.11.0

- Minimap redrawn: biome colors, terrain relief, water depth, smooth ring, compass letters, waypoint pins, biome name.
- World map redrawn: smooth zoom, info card, compass, scale bar, waypoint list, pulsing player marker.
- LiteMiner shapes: Shapeless, 3x3 (one layer), Tunnel 1x2, Stairs Up, Stairs Down. Hold B and scroll to switch.
- LiteMiner "Hold to mine" mode and a new panel under the crosshair.
- Pets, hats and wings rebuilt with smooth rounded shapes; pets blink and face you in first person.

## 1.10.0

- Minimap: round or square, rotates with view, mobs, players and waypoints, coordinates, three sizes and zooms.
- World map (key J or Quick menu): drag, zoom, tap a spot and add a waypoint. Explored places are remembered.
- LiteMiner outline color: theme, nine colors or rainbow.

## 1.9.0

- Redesigned menu cards and switches; HUD page split into Basics, Status, World, Info and Look.
- LiteMiner shapes: Vein, Tunnel 1x2, Tunnel 3x3, Area 3x3, Stairs.
- Block count below the crosshair while LiteMiner is on.

## 1.8.0

- New menu layouts: Folders, Icon rail and Top tabs (default). Pick one on the Dashboard.
- Favorite pages: tap the star, the page shows on the Dashboard.
- New HUD elements: Arrows (while holding a bow or crossbow) and Stopwatch (key V).
- Removed Zoom.

## 1.7.0

- Zoom: hold Z for a smooth 4x zoom.
- New HUD elements: Light level, Portal coords, Saturation (off by default).
- Menu click sound is back to the 1.6.1 sound.

## 1.6.2

- LiteMiner: break one block and the connected blocks of the same type follow (32 to 1024). Singleplayer or self-hosted worlds only.
- LiteMiner outline preview, optional hunger cost, toggle key (B), quick menu button and Island indicator.
- New soft click sound in GuiSwitch menus.

## 1.6.1
- Damage HUD effect: red edges, flash or shake when you take damage
- Selected slot animation: slide, pop or glow
- Hotbar spacing: 0 to 6 pixels between slots, with the vanilla textures

## 1.6.0
- Fixed: in 1.5.9 the HUD page of the menu closed itself, and Auto preset was on by default
- Per element settings screen: show/hide, combat-only, size and opacity
- Auto profile: new gamemode rules (Survival, Creative, Adventure, Spectator)
- HUD transitions: fade, slide, scale, with duration and easing
- Combat HUD: chosen elements appear in combat or at low health, then hide
- Moving background behind GuiSwitch menus (Aurora, Gradient, Stars, Grid)

## 1.5.9
- Auto preset: switch HUD preset or saved profile by combat, world/server, dimension, weather and time, with delay, cooldown and per-rule toggles
- Chat and tab list: show/hide hotkey (H), pin tab list (U), text and background opacity, auto-hide chat, chat position

## 1.5.8
- New: Item Cooldown HUD (Ender Pearl, Shield, Chorus Fruit, Wind Charge and more) with seconds left
- Layout editor rebuilt: grid, alignment guides, resize handle, opacity slider, 1-pixel nudge, center, undo, reset per element
- New: Cinematic Mode (K key, Quick menu or Control Center): HUD slides away, black bars, hidden hand
- Mod icon and links for Mod Menu

## 1.5.7
- Layout editor shows the real picture of every enabled HUD element

## 1.5.6
- Island shape: Floating or Notch (attached to the top edge)

## 1.5.5
- New screen: opacity of each HUD element, one by one (HUD page)
- Island now follows its own element opacity

## 1.5.4
- HUD background: default, see-through or solid, for every HUD box
- New clouds: Puffy and Hearts

## 1.5.3
- 12 hats and 9 wing styles
- Island text is static (clock and biome), no lyric effect

## 1.5.2
- New HUD type "Neo": one theme for every card, with info, FPS and session cards, compass with degrees
- Item card above the hotbar with durability and enchantments
- New Dynamic Island look with animated bars
- Flying pets: cat, dog, bird
- Island: black pill with a picture badge and lyric-style word highlight
- 3D cosmetics on your player (third person): hats and wings

## 1.5.1
- Settings search in the Control Center.
- Waypoints: per world, screen markers, light beam, compass marks, distance HUD, death point.
- Expandable island (I key, or tap it while chat is open), 4 notifications, timer bar, spring animation.

## 1.5.0
- Sky & World page: 8 sky themes, cirrus clouds, 3D dropped items.

## 1.4.9
- Corner roundness for each HUD element (Layout editor) and for all HUD / GuiSwitch menus.
- Layout editor draws light boxes to avoid FPS drops.
- Vanilla hotbar restored.
- 17 themes, 20 text colors, HUD background options.

## 1.4.7
- Island alerts: hostile mob approaching, village nearby.
- World Scanner page and HUD box.
- Damage indicator by damage type, attacker direction, damage dealt with mob health bar.

## 1.4.6
- Removed every glass effect: Glass HUD type, shine, gradients, blur, frosted look and screen sweep.

## 1.4.5
- Redesigned Control Center (single flat dark window, HUD module cards); Quick Menu and editor buttons match it.

## 1.4.4
- VCraft translucent background on every HUD element (default; applied once to old configs).
- Dynamic type: capsule island, VCraft background on the rest.

## 1.4.3
- HUD types: Glass, Transparent, Dynamic, Outline, Text only (also used by the hotbar and island).
- New elements: CPS counter and full keyboard.

## 1.4.2
- Removed the Dark Glass textures for vanilla menus and inventories, and the title screen badge.

## 1.4.1
- Added the built-in "GuiSwitch Dark Glass" textures for vanilla screens.
- Added Notification Center, Crosshair Studio, Sound, Profiles, Statistics pages and the Quick Menu.
- Island: dimension, status effect, death and XP level notifications.
- HUD: biome, dimension, weather, health, hunger, experience and ping; per-element size, color, opacity; presets.
- Themes: border color and thickness, export/import.
- Animation intensity setting.
- Safer config saving (temporary file, backup, automatic restore).
