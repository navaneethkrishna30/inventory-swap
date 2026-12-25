package dev.inventorytrouble.mixin;

import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.EntityEquipment;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Inventory.class)
public interface InventoryAccessor {
    @Accessor
    NonNullList<ItemStack> getItems();

    @Mutable
    @Final
    @Accessor
    void setItems(NonNullList<ItemStack> items);

    @Accessor
    EntityEquipment getEquipment();
}
