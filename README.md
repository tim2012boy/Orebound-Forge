# Orebound: The Art of Forging

Minecraft Forge 1.20.1 mod focused on free-form alloy crafting and custom materials.

## Version 0.3.0

- Own **Orebound** creative tab with the forge, all 24 ore blocks, all 24 ingots, alloy ingot, and special fuels.
- Ore blocks also appear in vanilla **Natural Blocks**; ingots and fuels appear in **Ingredients**.
- 24 custom ore blocks with models, loot tables, furnace and blast-furnace recipes.
- Natural ore generation is configured for new chunks:
  - 10 Overworld ores in stone and deepslate, with different height and vein frequencies.
  - 7 Nether ores in Nether replaceable blocks.
  - 7 End ores in End Stone.
- Forge GUI, alloy processing, fuel, temperature, server-authoritative container processing, and item persistence.
- Animated material shimmer and forge flame/smoke effects.

## Current limitations

- Ore generation applies to newly generated chunks; existing explored chunks are not retroactively changed.
- Ore balance and actual in-game spawn distribution still need playtesting.
- Custom tool/armor crafting, forge upgrades, individual 3D equipment models, and per-equipment animations remain planned.

## Build

Java 17 and Gradle 8.8:

    gradle --no-daemon build

The GitHub Actions workflow builds the mod jar and uploads it as an artifact.
