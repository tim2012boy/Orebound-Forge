# Orebound: The Art of Forging

Minecraft Forge 1.20.1 mod focused on free-form alloy crafting and custom materials.

## Version 0.3.1

- Orebound Forge GUI now reports why smelting cannot start, including missing materials, invalid items, missing fuel, and a blocked output slot.
- The forge can preheat automatically when fuel is inserted; its temperature, fuel, and alloy progress are synchronized and saved.
- Alloy batches use 10 material units per ingot.
- Unique 32x32 pixel-art PNG textures for all 24 custom ore blocks and all 24 ingots.
- Unique textures for alloy ingot, special fuels, and the Orebound Forge block.
- Russian and English display names for all ore blocks and ingots.
- Creative tab includes the forge, ore blocks, ingots, alloy, and special fuels.
- Natural ore generation for newly generated chunks: 10 Overworld ores, 7 Nether ores, and 7 End ores.
- Server-authoritative forge processing and container synchronization for multiplayer.

## Notes

- Ore generation only affects newly generated chunks.
- The forge needs 10, 20, 30, ... material items to produce 1, 2, 3, ... alloy ingots.
- The next milestone is free-form tool and armor crafting from the produced alloys.

## Build

Java 17 and Gradle 8.8:

    gradle --no-daemon build

The GitHub Actions workflow builds the mod jar and uploads it as an artifact.
