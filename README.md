# Minecraft Requiem (combined, Minecraft 1.7.10)

This mod adds two things.

1. A new ore which ties in to the food system, by being edible, making other things edible and introducing tools
   related to hunger and food.
2. The possibility to obtain and use a small selection of stand abilities from the popular animanga series
   JoJo's Bizarre Adventure.

These both tie in together, because the stands use food and hunger as their main resource for their abilities.
The new ore and its corresponding items help with that.

I created this mod as a fun little add-on to a modpack I'm going to play with friends and to start learning modding
in general. Don't take it too seriously.

**Minecraft 1.7.10 · Forge 10.13.4.1614 · version 1.4.10.** A port of the 1.19.2 version 1.0.2; what changed is in
[CHANGELOG.md](CHANGELOG.md).

## Which version to use

The two parts are also released as separate mods, and those are the recommended download:

- [Gastrolithic Guerk](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/tree/claude/gastrolithic-guerk-1.7.10): the ore
- [Minecraft Requiem](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/tree/claude/minecraft-requiem-1.7.10): the stands

This branch has both in one jar, like the 1.19 mod, with the same content as the separate mods.

Don't mix the two: put either `minecraftrequiem-combined-1.4.10-1.7.10.jar` or both separate jars into the `mods`
folder of every client and of the server. The item IDs differ (`minecraftrequiem:guerk_ingot` here,
`gastrolithicguerk:guerk_ingot` in Gastrolithic Guerk), so a world keeps its Guerk items only with the version it was
started with.

## Configuration

`config/minecraftrequiem-common.cfg`, also in the main menu under Mods, Minecraft Requiem, Config.

## Building

```
./gradlew build
```

The jar ends up in `build/libs/` (the `-dev` jar is for development only). The build uses
[RetroFuturaGradle](https://github.com/GTNewHorizons/RetroFuturaGradle) and downloads a Java 8 JDK by itself if needed.
`./gradlew runClient` starts a development client, `./gradlew runGameTestServer` runs the GameTests on a dedicated
server (which accepts the [Minecraft EULA](https://aka.ms/MinecraftEULA)). `tools/guerk_palette.py` checks the Guerk
textures against the ingot's five colors, `tools/stand_textures.py` draws the stand skins (both need Pillow).
