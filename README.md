# Dramatic Doors Reborn

Three-block tall doors and one-block short doors for every vanilla door. For Minecraft 26.4 on **Fabric** and **NeoForge**.

A continuation of [Dramatic Doors](https://github.com/Kitteh6660/DramaticDoors) by Kitteh6660 (MIT), which stopped at Minecraft 1.21.1.

![Every tall door](docs/screenshots/lineup.jpg)

## Features

- **Tall doors**: 3 blocks high. Stack 3 of the same vanilla door in a crafting grid to get 2 tall doors.
- **Short doors**: 1 block high, for small rooms, cupboards, pet houses and tight builds. Cut 1 vanilla door into 2 short doors on a stonecutter.
- Every vanilla door: Oak, Spruce, Birch, Jungle, Acacia, Dark Oak, Mangrove, Cherry, Pale Oak, Poplar, Bamboo, Crimson, Warped, Iron and all 8 Copper doors.
- **Copper** doors oxidize like vanilla copper. Use honeycomb to wax them and an axe to scrape or remove wax.
- They behave like vanilla doors: villagers and other mobs open the wooden and copper ones, iron doors need redstone, wind charges blow them open, and a redstone signal anywhere along the door opens it. Mods that look for doors (double doors and similar) see them too.
- Waterloggable.
- Wooden doors burn as furnace fuel (not Crimson or Warped).

![A double tall door](docs/screenshots/entrance.jpg)
![Copper doors in every stage](docs/screenshots/copper.jpg)
![Short doors](docs/screenshots/short-doors.jpg)

## Install

- **Fabric**: needs [Fabric API](https://modrinth.com/mod/fabric-api).
- **NeoForge**: nothing else.

Needed on both the client and the server.

## Notes

- The block ids are the same as the original mod (`dramaticdoors:tall_oak_door`, `dramaticdoors:short_oak_door`, ...).
- The original also had doors for many other mods' woods. Those are not part of this release.

## Building

JDK 25. `./gradlew build` puts the jars in `fabric/build/libs` and `neoforge/build/libs`.

`tools/make_data.py` writes all blockstates, models, loot tables, recipes and tags; `tools/make_poplar.py` builds the Poplar textures from the vanilla Poplar door; `tools/make_icon.py` draws the icon.

## License

MIT. Textures for the original door types are from the original Dramatic Doors (MIT).
