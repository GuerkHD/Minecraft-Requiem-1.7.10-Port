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

**Minecraft 1.7.10 · Forge 10.13.4.1614 · version 1.4.1** · [Changelog](CHANGELOG.md)

Both parts in one jar. The separate mods
[Gastrolithic Guerk](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/tree/claude/gastrolithic-guerk-1.7.10)
and [Minecraft Requiem](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/tree/claude/minecraft-requiem-1.7.10)
have the same content, are the recommended download and explain it in their READMEs.

Put `minecraftrequiem-combined-1.4.1-1.7.10.jar` into the `mods` folder of every client and of the server. Don't mix
it with the separate mods: the item IDs differ, so a world keeps its Guerk items only with the version it was started
with.

The config is `config/minecraftrequiem-common.cfg`, also in game under Mods, Minecraft Requiem, Config.
`./gradlew build` puts the jar into `build/libs/`.
