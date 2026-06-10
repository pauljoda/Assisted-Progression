package com.pauljoda.assistedprogression.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/**
 * Compatibility helpers for code that previously stored ad-hoc data in ItemStack tags.
 */
public final class ItemStackData {
    private ItemStackData() {
    }

    public static boolean hasTag(ItemStack stack) {
        return !getTag(stack).isEmpty();
    }

    public static CompoundTag getTag(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    public static CompoundTag getOrCreateTag(ItemStack stack) {
        return getTag(stack);
    }

    public static void setTag(ItemStack stack, CompoundTag tag) {
        if (tag == null || tag.isEmpty()) {
            stack.remove(DataComponents.CUSTOM_DATA);
        } else {
            CustomData.set(DataComponents.CUSTOM_DATA, stack, tag);
        }
    }
}
