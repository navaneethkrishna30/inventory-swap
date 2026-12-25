package dev.inventorytrouble.mixin;

import net.minecraft.world.entity.EntityEquipment;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.EnumMap;

@Mixin(EntityEquipment.class)
public interface EntityEquipmentAccessor {
    @Accessor
    EnumMap<EquipmentSlot, ItemStack> getItems();

    @Mutable
    @Final
    @Accessor
    void setItems(EnumMap<EquipmentSlot, ItemStack> items);
}
