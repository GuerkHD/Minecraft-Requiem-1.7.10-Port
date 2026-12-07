# Gastrolithic Guerk

A new ore which ties in to the food system: it is edible, it makes other things edible, and its tools are about hunger
and food.

I created this mod as a fun little add-on to a modpack I'm going to play with friends and to start learning modding
in general. Don't take it too seriously.

**Minecraft 1.7.10 · Forge 10.13.4.1614 · version 1.4.2** · [Changelog](CHANGELOG.md)

Put `gastrolithicguerk-1.4.2-1.7.10.jar` into the `mods` folder of every client and of the server. It goes well with
[Minecraft Requiem](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/tree/claude/minecraft-requiem-1.7.10),
whose stands run on food, but doesn't need it.

## Content

Guerk Ore generates in stone between y 0 and 86 and needs a stone pickaxe.

| Item | Food | When eaten |
| --- | --- | --- |
| Guerk Ingot | 5 | |
| Guerk Dust | 2 | 80 % chance of Mining Fatigue |
| Guerk Nugget | 1 | |
| Block of Guerk | 20 | 80 % chance of Constipation: no eating for 15 s |
| Guerk Ore | 2 | Slowness II |

Food counts half shanks. Blocks are eaten by right clicking into the air.

- **Guerk tools** are as strong as stone ones. Every hit gives you 1 food and takes it from players (Food Leech).
- **Guerk armor** is as strong as chainmail.
- Both are repaired with Guerk Ingots and turn up in chests like their iron counterparts.

## Other mods

Each integration only runs if the mod is installed.

- **Tinkers' Construct:** Molten Guerk and Guerk tool parts with the ability Hungry. Guerk tools and armor melt back
  into ingots.
- **IC2, Mekanism, Thermal Expansion, Immersive Engineering, Ender IO, AE2, Railcraft:** their crushers turn the ore
  into Guerk Dust.
- **Thaumcraft 4:** aspects for everything, bonus nuggets from the Infernal Furnace.

## Configuration

`config/gastrolithicguerk-common.cfg`, also in game under Mods, Gastrolithic Guerk, Config: ore veins, the
Constipation potion ID (75) and the Tinkers' Construct material ID (218).

## Building

`./gradlew build` puts the jar into `build/libs/`. `python3 tools/guerk_palette.py check` checks the textures against
the five colors of the Guerk Ingot.
