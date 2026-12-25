<img src="src/main/resources/assets/inventory-swap/icon.png" width="128" align="right" alt="Logo: a chest with two arrows">

# Inventory Swap

Two challenges about items. Try to beat Minecraft anyway.

A Fabric mod for Minecraft 26.3 and newer. Only the server needs it, together with [Fabric API](https://modrinth.com/mod/fabric-api). It also works in singleplayer. Players who have a challenge mod installed see at the top right that it is on.

## The two challenges

| Challenge | What happens |
|---|---|
| Shared Inventory `shared-inventory` | Everyone uses the same inventory, armor and offhand |
| Inventory Swap `inventory-swap` | Every 3 minutes the inventories change owners. Nobody keeps their own |

**Shared Inventory**

- At the start all items are put together. What does not fit drops at your feet.
- If one player dies, everything drops there, for everyone.
- Players who leave and come back find the shared items as they are now.
- When it stops, the items are split between the players who are online.

**Inventory Swap**

- Armor and offhand go along. The last 5 seconds are counted down on the screen.
- Open chests and crafting tables close at a swap, so nothing gets lost.
- Players with a shared inventory are left out.

## Commands

Both are off until an operator starts them.

| Command | What it does |
|---|---|
| `/challenge start shared-inventory` | On for everyone. The other one works the same way |
| `/challenge start shared-inventory <players>` | For these players only |
| `/challenge set inventory-swap <10-3600>` | The seconds between two swaps |
| `/challenge stop shared-inventory` | Turns it off |

## Build

Needs Java 25. `./gradlew build` puts the mod in `build/libs`.

## More challenges

This mod is part of [Panic's Challenges](https://github.com/navaneethkrishna30/panics-challenges), a modpack with all of them.

## License

[MIT](LICENSE.txt). You can freely use, copy, change and share this mod, also in your own mods, modpacks and videos. In return, credit it with a link to this repository: <https://github.com/navaneethkrishna30/inventory-swap>. The license text has that link, so keep the text with every copy.
