# Minecraft Requiem

This mod adds two things.

1. A new ore which ties in to the food system, by being edible, making other things edible and introducing tools related to hunger and food.
2. The possibility to obtain and use a small selection of stand abilities from the popular animanga series JoJo's Bizarre Adventure.

These both tie in together, because the stands use food and hunger as their main resource for their abilities. The new ore and its corresponding items help with that.

I created this mod as a fun little add-on to a modpack I'm going to play with friends and to start learning modding in general. Don't take it too seriously.

**Minecraft 1.19.2 · Forge 43.3.0 · version 1.3.11.** What changed is in [CHANGELOG.md](CHANGELOG.md).

## Installation

Put `minecraftrequiem-1.3.11-1.19.2.jar` into the `mods` folder of every client and of the server.

## Configuration

`config/minecraftrequiem-common.toml` and `config/minecraftrequiem-client.toml`, also in the main menu under Mods,
Minecraft Requiem, Config. On a server, its settings apply; only the stand opacity is up to each player.

## Building

```
./gradlew build
```

The jar ends up in `build/libs/`. The build needs Java 17. `./gradlew runClient` starts a development client,
`./gradlew runGameTestServer` runs the GameTests.
