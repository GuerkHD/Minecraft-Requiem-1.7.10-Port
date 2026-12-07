# Minecraft Requiem

Obtain and use a small selection of stands from the popular animanga series JoJo's Bizarre Adventure.
The stands use food and hunger as their main resource for their abilities.

I created this mod as a fun little add-on to a modpack I'm going to play with friends and to start learning modding
in general. Don't take it too seriously.

**Minecraft 1.7.10 · Forge 10.13.4.1614 · version 1.2.1** · [Changelog](CHANGELOG.md)

Put `minecraftrequiem-1.2.1-1.7.10.jar` into the `mods` folder of every client and of the server.
[Gastrolithic Guerk](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/tree/claude/gastrolithic-guerk-1.7.10),
an edible ore, helps keeping the food bar up but isn't needed.

## Getting a stand

| Item | Recipe | Right click |
| --- | --- | --- |
| Gold Infused Obsidian | obsidian surrounded by 8 gold ingots | |
| Stand Arrow Tip | nether star surrounded by Gold Infused Obsidian, top corners empty | |
| Requiem Arrow Tip | like the Stand Arrow Tip, enchanted golden apple at the bottom | |
| Stand Arrow | tip, stick and feather in a column | a random stand for 30 levels; below level 30 it kills you |
| Requiem Arrow | tip, stick and feather in a column | a random stand |
| Stand Remover Arrow | Requiem Arrow + milk bucket | removes your stand |

The arrows only work without a stand. Operators can use `/stand give <player> <stand|random>` and
`/stand remove <player>`.

## Stands

**G** summons the stand, **V** uses its ability, at most once a second. The top left corner shows what it costs.
Only players with a stand can see stands.

| Stand | Ability | Food |
| --- | --- | --- |
| The World | teleports you up to 20 blocks and stops time around you for a second | 6 |
| D4C | outside the overworld: back to the overworld spawn; otherwise a random teleport | 17 / 6 |
| Magician's Red | shoots a fireball; fire resistance while the stand is out | 5 |
| C-Moon | everything within 15 blocks floats up | 7 |
| Weather Report | starts a thunderstorm; during one, lightning where you look | 6 |
| Echoes Act 3 | passive: every hit pins the target down | 12 per hit |
| Highway to Hell | hits you with what you hold; damage you take also hits the closest creature | health |
| Killer Queen | your next hit makes the target a bomb, V detonates it; sneak + V: Sheer Heart Attack | 7 |
| King Crimson | the next hit is skipped and you land behind the attacker, with Strength II | 9 |
| Green Day | going down poisons nearby players; monsters are poisoned anyway | 12 |

Food counts half shanks. In creative mode abilities are free.

## Configuration

`config/minecraftrequiem-common.cfg`, also in game under Mods, Minecraft Requiem, Config: ability costs and cooldown,
Killer Queen's block damage, stand visibility and the potion IDs (70-74, 76).

## Building

`./gradlew build` puts the jar into `build/libs/`. `tools/stand_textures.py` draws the stand textures.
