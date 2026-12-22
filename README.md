# Minecraft Requiem

Obtain and use a small selection of stands from the popular animanga series JoJo's Bizarre Adventure.
The stands use food and hunger as their main resource for their abilities.

I created this mod as a fun little add-on to a modpack I'm going to play with friends and to start learning modding
in general. Don't take it too seriously.

**Minecraft 1.7.10 · Forge 10.13.4.1614 · version 1.2.4.** A port of the 1.19.2 version 1.0.2; what changed is in
[CHANGELOG.md](CHANGELOG.md).

## Installation

Put `minecraftrequiem-1.2.4-1.7.10.jar` into the `mods` folder of every client and of the server.
The companion mod [Gastrolithic Guerk](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/tree/claude/gastrolithic-guerk-1.7.10),
an edible ore that helps keeping the food bar up, is optional. Each mod works without the other.

## Configuration

`config/minecraftrequiem-common.cfg`, also in the main menu under Mods, Minecraft Requiem, Config.

## Building

```
./gradlew build
```

The jar ends up in `build/libs/` (the `-dev` jar is for development only). The build uses
[RetroFuturaGradle](https://github.com/GTNewHorizons/RetroFuturaGradle) and downloads a Java 8 JDK by itself if needed.
`./gradlew runClient` starts a development client, `./gradlew runGameTestServer` runs the GameTests on a dedicated
server (which accepts the [Minecraft EULA](https://aka.ms/MinecraftEULA)). `tools/stand_textures.py` draws the stand
skins (needs Pillow).
