# Inventory HUD+

A lightweight, vanilla-inspired Quality of Life mod for **Minecraft 26.3 (Fabric)** that displays useful player inventory and status information directly on the screen — no need to open your inventory.

![License](https://img.shields.io/badge/license-MIT-green)

## Features

### Armor HUD
- Shows all four equipped armor pieces (helmet, chestplate, leggings, boots).
- Per-piece durability with configurable detail:
  - **Detailed layout:** remaining/max durability plus percentage.
  - **Compact layout:** percentage only.
- Durability colors follow the vanilla-style palette:
  - **Green:** 75–100%
  - **Yellow:** 40–74%
  - **Orange:** 15–39%
  - **Red:** 0–14%
- Optionally hides empty slots.

### Offhand HUD
- Shows the item currently in your offhand slot.
- Displays item count (vanilla-style decorations), durability, percentage and optionally the item name.
- Rendered from live state every frame — updates the instant you swap items.

### Potion Effects HUD
- Shows every active effect with its vanilla icon, name and remaining duration.
- Supports beneficial, harmful and neutral effects (amplifiers shown as Roman numerals).
- Duration text colorizes when time is running low (red under 10 s, yellow under 30 s).
- Expired effects disappear automatically, with a smooth fade-out animation.

### Coordinates HUD
- X / Y / Z position with classic red/green/blue axis coloring.
- Current biome name (localized) and facing direction — each element individually toggleable.

### Food and Health HUD
- Current health, hunger and optional saturation.
- Two display styles: labeled numeric values or 10-segment mini bars.

## Installation

1. Install the [Fabric Loader](https://fabricmc.net/use/installer/) for Minecraft **26.3**.
2. Download **Fabric API** (0.168.0+26.3 or newer for 26.3) and drop it into your `mods` folder.
3. Download the Inventory HUD+ JAR and drop it into your `mods` folder.
4. Launch the game. Requires **Java 25** (bundled with the vanilla launcher).

## Usage

- Press **N** (default, rebindable under *Options → Controls → Miscellaneous → Open Inventory HUD+ Settings*) to open the configuration screen.
- The config screen renders the **live HUD behind it**, so every change (position, scale, colors, layout) is visible instantly.
- All HUD elements are also hidden automatically when the vanilla HUD is hidden (F1) or when you are dead / spectating (armor & effects).

## Configuration Screen

The screen has six tabs:

| Tab | Options |
| --- | --- |
| **General** | Animations, backgrounds, background opacity, global HUD scale, layout style (Detailed/Compact), spacing, default text color, reset everything |
| **Armor** | Enable, anchor position, X/Y offset, scale, durability, percentage, hide empty slots, text color, reset |
| **Offhand** | Enable, anchor position, X/Y offset, scale, count, durability, percentage, name, text color, reset |
| **Effects** | Enable, anchor position, X/Y offset, scale, icons, amplifier, colorize duration, text color, reset |
| **Coordinates** | Enable, anchor position, X/Y offset, scale, X/Y/Z, biome, facing, text color, reset |
| **Stats** | Enable, anchor position, X/Y offset, scale, health, hunger, saturation, bar style, text color, reset |

- **Anchor position** picks one of 9 screen positions (corners, edge centers, center); X/Y offsets fine-tune from there. Layouts stay correct across resolutions and GUI scales.
- Changes are saved to disk when the screen closes.

### Config File

Everything is also configurable in `config/inventoryhudplus.json` inside your game directory. The file is written after you use the config screen, and missing or invalid values fall back to safe defaults (a broken file is backed up as `inventoryhudplus.json.broken`).

Global options:

| Option | Type | Default | Description |
| --- | --- | --- | --- |
| `animations` | bool | `true` | Fade animations for effect rows |
| `backgrounds` | bool | `true` | Draw translucent panels behind HUD elements |
| `backgroundOpacity` | 0.0–1.0 | `0.55` | Opacity of those panels |
| `globalScale` | 0.5–2.0 | `1.0` | Multiplier applied to every element |
| `detailedLayout` | bool | `true` | Detailed vs. compact layout for all elements |
| `spacing` | 0–8 | `2` | Vertical gap between rows/items, in pixels |
| `textColor` | ARGB | white | Fallback text color |

Each module (`armor`, `offhand`, `effects`, `coordinates`, `stats`) has:

| Option | Type | Default | Description |
| --- | --- | --- | --- |
| `enabled` | bool | `true` | Turns the module on/off |
| `anchor` | enum | varies | One of `TOP_LEFT`, `TOP_CENTER`, `TOP_RIGHT`, `MIDDLE_LEFT`, `MIDDLE_CENTER`, `MIDDLE_RIGHT`, `BOTTOM_LEFT`, `BOTTOM_CENTER`, `BOTTOM_RIGHT` |
| `offsetX` / `offsetY` | int | varies | Pixel offset from the anchor |
| `scale` | 0.5–2.0 | `1.0` | Per-module scale multiplier |
| `textColor` | ARGB | white | Label/value text color |

Module-specific options: `hideEmpty`, `showDurability`, `showPercentage` (armor); `showCount`, `showDurability`, `showPercentage`, `showName` (offhand); `showAmplifier`, `showIcons`, `colorizeDuration` (effects); `showX`, `showY`, `showZ`, `showBiome`, `showFacing` (coordinates); `showHealth`, `showHunger`, `showSaturation`, `numericStyle` (stats).

Default positions: Armor top-left, Effects top-right, Coordinates top-left below armor, Offhand bottom-left, Stats bottom-right.

## Performance

Inventory HUD+ is built to be invisible in your FPS:

- **One data snapshot per tick** (`HudDataCache`): coordinates, biome, effect list, and stats are refreshed 20×/second from the client tick event — never per frame.
- **Zero allocations while rendering:** the HUD reads cached strings and values; no per-frame object creation, formatting, sorting or biome lookups.
- Item icons and effect sprites reuse vanilla's own rendering paths (`GuiGraphicsExtractor.item`, `Hud.getMobEffectSprite`), so there are no extra texture atlases or custom shaders.
- Missing data (no player, empty slot, missing texture, unloaded biome) is handled safely and simply skips that element.
- All expensive work is bounded: the effects animation map self-cleans, and faded entries are dropped automatically.

## Building from Source

Requirements: JDK 25 (Temurin recommended) and an internet connection (Gradle downloads Minecraft and mappings on first run).

```bash
./gradlew build
```

The remapped mod JAR is produced in `build/libs/inventoryhudplus-<version>.jar`.

## Technical Notes

- **Minecraft:** 26.3 · **Loader:** Fabric Loader 0.20.1+ · **Fabric API:** 0.168.0+26.3 · **Java:** 25
- Uses official Mojang mappings (Loom default) and Fabric's `HudElementRegistry` HUD element API.
- Client-only mod (`"environment": "client"`); safe to install on integrated servers.

## License

MIT — see [LICENSE](LICENSE).
