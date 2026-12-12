# Night Lights for modpack makers

Everything here is optional: Night Lights runs on its own and turns each
integration on only when the other mod is installed.

## Tags

| Tag | Blocks and items |
|---|---|
| `nightlights:lights` | every light (modern, dark, medieval, wooden lamps, dimmable, emergency) |
| `nightlights:dyeable_lights` | lights that take a dye colour |
| `nightlights:modern_light`, `modern_light_dark`, `medieval_light`, `wooden_lamp` | block tags per family |

Dyes are read from the common tags `c:dyes/<colour>`, so dyes from other mods
paint the lights too (click the placed light, or craft light + dye).

## Create (NeoForge)

The Create wrench picks up every light, switch and sensor
(`create:wrench_pickup`), and contraptions leave the invisible light block of
the lantern alone (`create:non_movable`). Tested with Create 6.0.10.

## Recipes

All recipes are plain data: remove or replace them with a datapack or KubeJS
(`nightlights:<light>` for the crafting recipe, `nightlights:dye/<light>/<colour>`
for the dye recipes on 1.21.11 and 26.x).

## Config

`config/nightlights.json` (also editable in game: Mod Menu on Fabric, the mod
list on NeoForge). On a server the server's file is used.

| Key | Default | Range |
|---|---|---|
| `wallSwitchRadius` | 5 | 1–32 |
| `lightSensorRadius` | 8 | 1–32 |
| `lightSensorIntervalTicks` | 40 | 5–1200 |
| `lightSensorDarkThreshold` | 8 | 0–15 |
| `emergencyLightRadius` | 16 | 1–64 |
| `controlRadius` | 3 | 1–32 |
| `lanternBlockFallback` | true | |
| `showJoinMessage` | false | |
| `showBlockInfo` | true | |

## Shaders with coloured light

See `compat/shaders/` for the Complementary patch that makes dyed lights cast
light of their own colour.
