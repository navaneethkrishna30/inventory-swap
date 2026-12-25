package dev.inventorytrouble;

import dev.inventorytrouble.mixin.EntityEquipmentAccessor;
import dev.inventorytrouble.mixin.InventoryAccessor;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

/**
 * What is in an inventory: the 36 slots, and the armor and offhand. Players whose inventories point to the same contents
 * really share them, so nothing can be copied or lost between them.
 */
record Contents(NonNullList<ItemStack> items, EnumMap<EquipmentSlot, ItemStack> worn) {
    private static final List<EquipmentSlot> WORN = List.of(EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST,
            EquipmentSlot.HEAD, EquipmentSlot.OFFHAND, EquipmentSlot.BODY, EquipmentSlot.SADDLE);

    static Contents empty() {
        return new Contents(NonNullList.withSize(Inventory.INVENTORY_SIZE, ItemStack.EMPTY), new EnumMap<>(EquipmentSlot.class));
    }

    private static EntityEquipmentAccessor worn(ServerPlayer player) {
        return (EntityEquipmentAccessor) ((InventoryAccessor) player.getInventory()).getEquipment();
    }

    static Contents of(ServerPlayer player) {
        return new Contents(((InventoryAccessor) player.getInventory()).getItems(), worn(player).getItems());
    }

    void giveTo(ServerPlayer player) {
        ((InventoryAccessor) player.getInventory()).setItems(items);
        worn(player).setItems(worn);
        player.getInventory().setChanged();
    }

    boolean isHeldBy(ServerPlayer player) {
        return ((InventoryAccessor) player.getInventory()).getItems() == items;
    }

    boolean isEmpty() {
        return items.stream().allMatch(ItemStack::isEmpty) && worn.values().stream().allMatch(ItemStack::isEmpty);
    }

    /** Puts everything from the other contents in here. Returns what did not fit. */
    List<ItemStack> addAll(Contents other) {
        List<ItemStack> left = new ArrayList<>();
        for (EquipmentSlot slot : WORN) {
            ItemStack stack = other.worn.getOrDefault(slot, ItemStack.EMPTY);
            if (stack.isEmpty()) continue;
            if (worn.getOrDefault(slot, ItemStack.EMPTY).isEmpty()) worn.put(slot, stack);
            else left.addAll(add(stack));
        }
        for (ItemStack stack : other.items) if (!stack.isEmpty()) left.addAll(add(stack));
        return left;
    }

    private List<ItemStack> add(ItemStack stack) {
        for (ItemStack here : items) {
            if (stack.isEmpty()) return List.of();
            if (here.isEmpty() || !ItemStack.isSameItemSameComponents(here, stack)) continue;
            int count = Math.min(stack.getCount(), here.getMaxStackSize() - here.getCount());
            if (count <= 0) continue;
            here.grow(count);
            stack.shrink(count);
        }
        if (stack.isEmpty()) return List.of();
        int free = items.indexOf(items.stream().filter(ItemStack::isEmpty).findFirst().orElse(null));
        if (free < 0) return List.of(stack);
        items.set(free, stack);
        return List.of();
    }

    /** Copies for saving: always the same number of stacks in the same order. */
    List<ItemStack> save() {
        List<ItemStack> out = new ArrayList<>();
        for (ItemStack stack : items) out.add(stack.copy());
        for (EquipmentSlot slot : WORN) out.add(worn.getOrDefault(slot, ItemStack.EMPTY).copy());
        return out;
    }

    static Contents load(List<ItemStack> saved) {
        Contents out = empty();
        int size = out.items.size();
        for (int i = 0; i < saved.size() && i < size + WORN.size(); i++) {
            ItemStack stack = saved.get(i).copy();
            if (i < size) out.items.set(i, stack);
            else if (!stack.isEmpty()) out.worn.put(WORN.get(i - size), stack);
        }
        return out;
    }

    /** Deals the stacks out one by one. */
    List<Contents> split(int parts) {
        List<Contents> out = new ArrayList<>();
        for (int i = 0; i < parts; i++) out.add(empty());
        int next = 0;
        for (EquipmentSlot slot : WORN) {
            ItemStack stack = worn.getOrDefault(slot, ItemStack.EMPTY);
            if (!stack.isEmpty()) out.get(next++ % parts).worn.put(slot, stack);
        }
        for (int i = 0; i < items.size(); i++) {
            if (!items.get(i).isEmpty()) out.get(next++ % parts).items.set(i, items.get(i));
        }
        return out;
    }
}
