# Riven

Break one ore and the whole vein splits open. A small vein mining mod for Fabric and NeoForge by RogueIon.

## Features

- **One ore, whole vein:** connected ores of the same kind split outward from the one you mined, up to 64.
- **Stone and deepslate together:** iron and deepslate iron count as one vein.
- **Modded ores:** anything in the common `c:ores` tag works, plus Ionite.
- **Fair tool use:** your pickaxe takes durability for each ore, and the split stops before it breaks. Fortune and Silk Touch apply to every ore.
- **Tidy drops:** items and XP land at the ore you mined.
- **Sneak for one:** hold sneak to mine a single ore.

## Settings

`config/riven.properties` is made the first time you start the game.

| Setting | Default | What it does |
| --- | --- | --- |
| `max_ores` | `64` | The most ores one split can break |
| `require_sneak` | `false` | Only split while sneaking |
| `ripple` | `true` | Split outward in a ripple instead of all at once |

Modpacks can add blocks with the `riven:splits` block tag.

## Requirements

- Minecraft 26.4.1 and Java 25
- Fabric with [Fabric API](https://modrinth.com/mod/fabric-api), or NeoForge

## Building

```powershell
.\gradlew build
```

The jars are written to `fabric/build/libs` and `neoforge/build/libs`.

Most of the code is in `common`. `fabric` and `neoforge` only connect it to each loader.
Project setup based on [MultiLoader Template](https://github.com/jaredlll08/MultiLoader-Template).
