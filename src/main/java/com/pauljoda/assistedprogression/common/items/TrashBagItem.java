package com.pauljoda.assistedprogression.common.items;

import com.pauljoda.assistedprogression.common.menu.TrashBagContainer;
import com.pauljoda.assistedprogression.lib.Reference;
import com.pauljoda.assistedprogression.lib.Registration;
import com.pauljoda.assistedprogression.util.ItemStackData;
import com.pauljoda.nucleus.capabilities.item.InventoryContents;
import com.pauljoda.nucleus.capabilities.item.NucleusItemResourceHandler;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import org.jetbrains.annotations.NotNull;

/**
 * This file was created for Nucleus
 * <p>
 * Nucleus is licensed under the
 * Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International License:
 * http://creativecommons.org/licenses/by-nc-sa/4.0/
 *
 * @author Paul Davis - pauljoda
 * @since 6/7/2022
 */
@EventBusSubscriber(modid = Reference.MOD_ID)
public class TrashBagItem extends BaseItem {

    private static final String FILTER_KEY = "TrashBagFilter";


    // The size of this inventory
    public final int bagInventorySize;

    public TrashBagItem(Properties properties, int size) {
        super(properties.stacksTo(1));
        bagInventorySize = size;
    }

    @Override
    public @NotNull InteractionResult use(@NotNull Level level, @NotNull Player player,
                                                           @NotNull InteractionHand hand) {
        if(!level.isClientSide() && hand == InteractionHand.MAIN_HAND) {
            MenuProvider menuProvider = new MenuProvider() {
                @Override
                public @NotNull Component getDisplayName() {
                    return Component.translatable(
                            bagInventorySize == 1 ?
                                    BuiltInRegistries.ITEM.getKey(Registration.TRASH_BAG_ITEM.get()).getPath() :
                                    BuiltInRegistries.ITEM.getKey(Registration.HEFTY_BAG_ITEM.get()).getPath() );
                }

                @Override
                public @NotNull AbstractContainerMenu createMenu(int windowID, @NotNull Inventory playerInventory, Player player) {
                    return new TrashBagContainer(windowID, playerInventory,
                            createFilterHandler(player.getItemInHand(hand), bagInventorySize, player.level().registryAccess()),
                            player.getItemInHand(hand));
                }
            };
            player.openMenu(menuProvider, player.getOnPos());
            return InteractionResult.SUCCESS.heldItemTransformedTo(player.getItemInHand(hand));
        }
        return super.use(level, player, hand);
    }

    /*******************************************************************************************************************
     * Event                                                                                                           *
     *******************************************************************************************************************/

    /**
     * Called when an item is picked up, here we test if we should void the items
     * @param event The item pickup event
     */
    @SubscribeEvent
    public static void onItemPickup(ItemEntityPickupEvent.Pre event) {
        Player player = event.getPlayer();
        ItemStack pickedItem = event.getItemEntity().getItem();

        if (pickedItem.isEmpty() || player == null) return;

        // Look for trashbags
        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
            // If we have a valid trashbag
            if (!stack.isEmpty() && stack.getItem() instanceof TrashBagItem) {
                var size = stack.getItem() == Registration.TRASH_BAG_ITEM.get() ? 1 : 18;
                NucleusItemResourceHandler trashBagHandler = createFilterHandler(stack, size, player.level().registryAccess());

                // Check against filter
                for (int x = 0; x < trashBagHandler.size(); x++) {
                    ItemStack trashKey = trashBagHandler.getStack(x);
                    if (!trashKey.isEmpty()) {
                        if (filterMatches(trashKey, pickedItem)) {
                            pickedItem.shrink(pickedItem.getCount());
                            player.level().playSound(null,
                                    new BlockPos((int) player.getX(), (int) player.getY(), (int) player.getZ()),
                                    SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS ,
                                    0.3F, 0.5F);
                            return; // Items voided, no need to continue
                        }
                    }
                }
            }
        }
    }

    public static boolean filterMatches(ItemStack filter, ItemStack pickedItem) {
        if (!ItemStack.isSameItem(filter, pickedItem))
            return false;

        ItemStack normalizedFilter = filter.copy();
        ItemStack normalizedPicked = pickedItem.copy();
        normalizedFilter.setCount(1);
        normalizedPicked.setCount(1);
        normalizedFilter.remove(DataComponents.DAMAGE);
        normalizedPicked.remove(DataComponents.DAMAGE);
        return ItemStack.isSameItemSameComponents(normalizedFilter, normalizedPicked);
    }

    public static NucleusItemResourceHandler createFilterHandler(ItemStack bag, int size, HolderLookup.Provider registries) {
        var contents = new InventoryContents() {
            @Override
            public int getInventorySize() {
                return size;
            }
        };
        loadFilter(bag, contents, registries);
        return new NucleusItemResourceHandler(contents, (slot, stack) -> true,
                slot -> saveFilter(bag, contents, registries));
    }

    private static void loadFilter(ItemStack bag, InventoryContents contents, HolderLookup.Provider registries) {
        var filter = ItemStackData.getTag(bag).getCompoundOrEmpty(FILTER_KEY);
        var ops = RegistryOps.create(NbtOps.INSTANCE, registries);
        for (int slot = 0; slot < contents.inventory.size(); slot++) {
            var encoded = filter.get("Slot" + slot);
            if (encoded != null) {
                var decoded = ItemStack.OPTIONAL_CODEC.parse(ops, encoded).result().orElse(ItemStack.EMPTY);
                contents.inventory.set(slot, decoded.copy());
            }
        }
    }

    private static void saveFilter(ItemStack bag, InventoryContents contents, HolderLookup.Provider registries) {
        var root = ItemStackData.getTag(bag);
        var filter = new CompoundTag();
        var ops = RegistryOps.create(NbtOps.INSTANCE, registries);
        for (int slot = 0; slot < contents.inventory.size(); slot++) {
            var stack = contents.inventory.get(slot);
            if (!stack.isEmpty()) {
                Tag encoded = ItemStack.OPTIONAL_CODEC.encodeStart(ops, stack.copy()).result().orElse(null);
                if (encoded != null)
                    filter.put("Slot" + slot, encoded);
            }
        }
        if (filter.isEmpty())
            root.remove(FILTER_KEY);
        else
            root.put(FILTER_KEY, filter);
        ItemStackData.setTag(bag, root);
    }
}
