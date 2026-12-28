# Galacticraft-1.21.4 Expanded

Independent porting workspace for Minecraft Java 1.21.4, Forge 54.1.22 and Java 21.

## Status
This branch is an early port scaffold, not yet a feature-complete Galacticraft release. The original 1.12.2 sources remain in the repository and are excluded from the new 1.21.4 compilation source set.

## Build
Use JDK 21 and run:

```bash
./gradlew build
```

The distributable mod JAR is produced in `build/libs/`.

## Visual direction
Vanilla-compatible pixel textures (16x16 or 32x32) and custom models/animations implemented without mandatory client-side graphics dependencies.

## License
The legacy source retains its upstream license and notices. New port code is maintained separately; review upstream licensing and attribution before redistribution.
