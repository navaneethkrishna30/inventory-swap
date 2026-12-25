package dev.inventorytrouble;

import net.fabricmc.api.ModInitializer;

/** Two challenges about items. */
public class InventoryTrouble implements ModInitializer {
    @Override
    public void onInitialize() {
        SharedInventory shared = new SharedInventory();
        shared.register();
        new InventoryShuffle(shared).register();
    }
}
