package dev.inventoryswap;

import net.fabricmc.api.ModInitializer;

/** Two challenges about items. */
public class InventorySwapMod implements ModInitializer {
    @Override
    public void onInitialize() {
        SharedInventory shared = new SharedInventory();
        shared.register();
        new InventorySwap(shared).register();
    }
}
