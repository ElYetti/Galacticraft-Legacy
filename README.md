# Galacticraft-1.21.4 Expanded

Independent porting workspace targeting Minecraft Java 1.21.4, Forge 54.1.22 and Java 21.

## Status

This is an early port prototype, not a complete or verified playable Galacticraft release. The original 1.12.2 sources remain in the repository and are excluded from the isolated 1.21.4 compilation source set.

The current prototype includes:
- Initial mod entry point and deferred registries.
- Moon Stone, Mars Rock and Oxygen Generator placeholder blocks.
- Titanium and Desh ingots, plus an Oxygen Tank item.
- A Galacticraft creative inventory tab.
- Initial block loot tables and crafting recipes.
- English and Mexican Spanish names.
- Common item tags for Titanium and Desh ingots.

The Oxygen Generator is currently a placeholder block; oxygen production, power, tanks/inventory integration, machines, planets, rockets, world generation, and custom 16x16/32x32 textures/models are not implemented yet.

## Build

Use JDK 21 and Gradle 8.8 or a compatible Gradle installation, then run:

```bash
gradle build
```

The distributable mod JAR should be produced in `build/libs/` if compilation succeeds. The repository's GitHub Actions workflow is configured to build and upload it as an artifact; no successful build has been confirmed yet.

## Visual direction

Vanilla-compatible pixel textures (16x16 or 32x32) and custom models/animations, without mandatory client-side graphics dependencies.

## License

The legacy source retains its upstream license and notices. New port code is maintained separately; review upstream licensing and attribution before redistribution.


### Oxygen generator prototype

The oxygen generator is now backed by a registered block entity with a persistent oxygen buffer (10,000 units) and a server-side prototype production loop (10 units per second). Its storage exposes `addOxygen` and `removeOxygen` methods for later tank, energy, menu, and life-support integration. This is an early gameplay foundation: it does not yet consume power, interact with oxygen tanks, or provide breathable-area support.


### Forge Energy integration

The oxygen generator now exposes the Forge Energy capability. It accepts up to 1,000 FE per tick, stores up to 100,000 FE, and consumes 40 FE to produce 10 oxygen every 20 server ticks. Energy is saved with the block entity and is not extractable through external energy connections. The machine pauses production when it has insufficient energy or its oxygen buffer is full. This is a prototype energy balance; no GUI, battery item, solar panel, or oxygen-tank transfer is implemented yet.


### Solar panel prototype

Added a craftable Solar Panel block with a registered block entity and Forge Energy output capability. It generates 8 FE per server tick while it is daytime, has direct sky access, and is not raining at its position. Its internal buffer stores up to 20,000 FE and persists across world saves. The panel only outputs energy; it does not accept energy. The current model is a simple vanilla glass placeholder pending the custom Galacticraft machine model and texture pass.


### Energy storage block prototype

Added a craftable Energy Storage block with a 1,000,000 FE internal buffer. It exposes Forge Energy input and output on all sides, with a transfer limit of 2,000 FE per operation, and persists its stored energy across world saves. It can receive energy from the Solar Panel and supply compatible consumers such as the Oxygen Generator through an external Forge Energy cable or another compatible block. A dedicated GUI and custom model/texture are still pending; the current block model is a vanilla placeholder.


## Moon dimension (initial data)

The port now includes the first data-driven Moon dimension definition:
- Dimension ID: `galacticraft:moon`
- Dedicated dimension type with reduced ambient light and no natural weather.
- A Moon biome with a dark sky palette and no precipitation.
- The current terrain generator temporarily reuses vanilla Overworld noise settings; custom lunar terrain, low-gravity movement, structures, and breathable-room checks remain future work.


### Lunar regolith block

- Added the falling `galacticraft:moon_dust` block and inventory item.
- Includes vanilla sand texture placeholder, blockstate, item model, loot table, crafting recipe, and English/Spanish names.
- This is a first material implementation; the Moon generator still needs custom surface rules and crater/ore features before it naturally appears in the dimension.


### Natural lunar surface material

The Moon biome now references a configured and placed disk feature that generates patches of `galacticraft:moon_dust` within stone. The feature is data-driven and can be tuned independently of the dimension generator. Crater shaping, lunar ore veins, and a dedicated noise-based surface generator are still pending.
