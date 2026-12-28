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
