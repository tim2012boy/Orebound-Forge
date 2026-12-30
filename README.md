# Orebound: The Art of Forging

A Minecraft Forge 1.20.1 mod built around free-form alloy crafting and custom equipment.

## Implemented in 0.1.0

- Orebound Forge block with a custom GUI.
- Four material input slots, a fuel slot, and an alloy output slot.
- Alloy composition is calculated from input stack quantities and stored on the resulting ingot. Each alloy ingot uses a 10-unit material batch.
- 24 custom material ingots: 10 Overworld materials, 7 Nether materials, and 7 End materials.
- Vanilla metals and selected gems can also be used as forging materials.
- Temperature-based processing with vanilla fuel and three Orebound fuels.
- Server-authoritative processing and vanilla container synchronization for multiplayer.
- Block inventory, fuel, temperature, and processing progress are saved with the world.
- GitHub Actions builds the mod jar and uploads it as an artifact.

## Planned milestones

- Ore blocks and dimension-specific world generation.
- Upgrade path for the forge: Basic, Reinforced, Infernal, and Void.
- Free-form tool and armor creation from alloy ingots.
- Custom 3D equipment models and material-dominant appearances.
- Per-item visual effects and animations.
- Additional structures and progression balancing.

## Build

Requirements: Java 17 and Gradle 8.8.

    gradle --no-daemon build

The build artifact is uploaded by the **Build Orebound** GitHub Actions workflow.

## Target versions

- Minecraft 1.20.1
- Minecraft Forge 47.2.0
- Java 17
