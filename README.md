# Orebound: The Art of Forging

Minecraft Forge 1.20.1 mod focused on free-form alloy crafting and custom materials.

## Version 0.2.0

- Orebound has its own **Orebound** creative tab containing the forge, all 24 ore blocks, all 24 material ingots, alloy ingots, and special fuels.
- Ore blocks also appear in the vanilla **Natural Blocks** tab.
- Material ingots, alloy ingots, and special fuels also appear in **Ingredients**.
- 24 registered ore blocks with blockstates, models, loot tables, and furnace/blast-furnace recipes.
- Forge GUI, four material slots, fuel, heat, alloy composition and multiplayer-safe server processing.
- Temperature-based processing with vanilla and Orebound fuels.
- Material shimmer and forge flame/smoke effects.

## Current limitation

The ore blocks are registered and available in Creative, but natural world generation is not included yet. The custom equipment, forge upgrades, and dedicated material textures/models are planned for later milestones.

## Build

Java 17 and Gradle 8.8:

    gradle --no-daemon build

The GitHub Actions workflow builds the mod jar and uploads it as an artifact.
