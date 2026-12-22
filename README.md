# Gastrolithic Guerk

A new ore which ties in to the food system: it is edible, it makes other things edible, and its tools are about hunger
and food.

I created this mod as a fun little add-on to a modpack I'm going to play with friends and to start learning modding
in general. Don't take it too seriously.

**Minecraft 1.7.10 · Forge 10.13.4.1614 · version 1.4.8.** A port of the Guerk part of the 1.19.2 version 1.0.2;
what changed is in [CHANGELOG.md](CHANGELOG.md).

## Installation

Put `gastrolithicguerk-1.4.8-1.7.10.jar` into the `mods` folder of every client and of the server.
It was made for [Minecraft Requiem](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/tree/claude/minecraft-requiem-1.7.10),
whose stands run on food, but each mod works without the other.

## Configuration

`config/gastrolithicguerk-common.cfg`, also in the main menu under Mods, Gastrolithic Guerk, Config.

## Building

```
./gradlew build
```

The jar ends up in `build/libs/` (the `-dev` jar is for development only). The build uses
[RetroFuturaGradle](https://github.com/GTNewHorizons/RetroFuturaGradle) and downloads a Java 8 JDK by itself if needed.
`./gradlew runClient` starts a development client, `./gradlew runGameTestServer` runs the GameTests on a dedicated
server (which accepts the [Minecraft EULA](https://aka.ms/MinecraftEULA)). `python3 tools/guerk_palette.py check` checks
the textures against the five colors of the Guerk Ingot (needs Pillow).
