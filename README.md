<img src="src/main/resources/assets/inventory-trouble/icon.png" width="128" align="right" alt="Logo: a chest with two arrows">

# Inventory Trouble

Two challenges about items. Try to beat Minecraft anyway.

A Fabric mod for Minecraft 26.3 and newer. Only the server needs it, together with [Fabric API](https://modrinth.com/mod/fabric-api). It also works in singleplayer. Players who have a challenge mod installed see at the top right that it is on.

## The two challenges

| Challenge | What happens |
|---|---|
| Shared Inventory `shared-inventory` | Everyone uses the same inventory, armor and offhand |
| Inventory Shuffle `inventory-shuffle` | Every 3 minutes the inventories change owners. Nobody keeps their own |

**Shared Inventory**

- At the start all items are put together. What does not fit drops at your feet.
- If one player dies, everything drops there, for everyone.
- Players who leave and come back find the shared items as they are now.
- When it stops, the items are split between the players who are online.

**Inventory Shuffle**

- Armor and offhand go along. The last 5 seconds are counted down on the screen.
- Open chests and crafting tables close at a shuffle, so nothing gets lost.
- Players with a shared inventory are left out.

## Commands

Both are off until an operator starts them.

| Command | What it does |
|---|---|
| `/challenge start shared-inventory` | On for everyone. The other one works the same way |
| `/challenge start shared-inventory <players>` | For these players only |
| `/challenge set inventory-shuffle <10-3600>` | The seconds between two shuffles |
| `/challenge stop shared-inventory` | Turns it off |

## Build

Needs Java 25. `./gradlew build` puts the mod in `build/libs`.

MIT license, see [LICENSE.txt](LICENSE.txt).
