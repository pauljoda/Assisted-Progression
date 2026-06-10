package com.pauljoda.assistedprogression.lib;

import com.pauljoda.assistedprogression.common.blocks.EnderPadBlock;
import com.pauljoda.assistedprogression.common.blocks.PlayerPlateBlock;
import com.pauljoda.assistedprogression.common.blocks.SpawnerFrameBlock;
import com.pauljoda.assistedprogression.common.blocks.SunBlock;
import com.pauljoda.assistedprogression.common.blocks.blockentity.EnderPadBlockEntity;
import com.pauljoda.assistedprogression.common.blocks.blockentity.SunBlockEntity;
import com.pauljoda.assistedprogression.common.entities.NetEntity;
import com.pauljoda.assistedprogression.common.items.*;
import com.pauljoda.assistedprogression.common.menu.TrashBagContainer;
import com.pauljoda.nucleus.capabilities.energy.EnergyBank;
import com.pauljoda.nucleus.capabilities.item.InventoryContents;
import com.pauljoda.nucleus.capabilities.item.NucleusItemResourceHandler;
import com.pauljoda.nucleus.common.items.EnergyContainingItem;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.ItemAccessFluidHandler;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * This file was created for Nucleus
 * <p>
 * Nucleus is licensed under the
 * Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International License:
 * <a href="http://creativecommons.org/licenses/by-nc-sa/4.0/">License</a>
 *
 * @author Paul Davis - pauljoda
 * @since 6/3/2022
 */
@EventBusSubscriber(modid = Reference.MOD_ID)
public class Registration {
    /*******************************************************************************************************************
     * Registries                                                                                                      *
     *******************************************************************************************************************/

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.createBlocks(Reference.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Reference.MOD_ID);
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.createItems(Reference.MOD_ID);
    private static final DeferredRegister<MenuType<?>> CONTAINERS
            = DeferredRegister.create(Registries.MENU, Reference.MOD_ID);

    private static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, Reference.MOD_ID);

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Reference.MOD_ID);

    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, Reference.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SimpleFluidContent>> PIPETTE_FLUID =
            DATA_COMPONENTS.registerComponentType("pipette_fluid", builder -> builder
                    .persistent(SimpleFluidContent.CODEC)
                    .networkSynchronized(SimpleFluidContent.STREAM_CODEC));


    public static void init(IEventBus bus) {
        BLOCKS.register(bus);
        BLOCK_ENTITY_TYPES.register(bus);
        ITEMS.register(bus);
        CONTAINERS.register(bus);
        ENTITIES.register(bus);
        CREATIVE_MODE_TABS.register(bus);
        DATA_COMPONENTS.register(bus);
    }

    private static ResourceKey<Item> itemKey(Identifier id) {
        return ResourceKey.create(Registries.ITEM, id);
    }

    private static ResourceKey<Block> blockKey(Identifier id) {
        return ResourceKey.create(Registries.BLOCK, id);
    }

    private static Item.Properties itemProperties(Identifier id) {
        return new Item.Properties().setId(itemKey(id));
    }

    private static Item.Properties blockItemProperties(Identifier id) {
        return itemProperties(id).useBlockDescriptionPrefix();
    }

    private static BlockBehaviour.Properties blockProperties(Identifier id) {
        return BlockBehaviour.Properties.of().setId(blockKey(id));
    }

    /*******************************************************************************************************************
     * Items                                                                                                           *
     *******************************************************************************************************************/

    public static final DeferredHolder<Item, SpawnerRelocatorItem> SPAWNER_RELOCATOR_ITEM =
            ITEMS.register("spawner_relocator", id -> new SpawnerRelocatorItem(itemProperties(id)));

    public static final DeferredHolder<Item, MagnetItem> MAGNET_ITEM =
            ITEMS.register("magnet", id -> new MagnetItem(itemProperties(id)));

    public static final DeferredHolder<Item, ElectricMagnetItem> ELECTRIC_MAGNET_ITEM =
            ITEMS.register("electric_magnet", id -> new ElectricMagnetItem(itemProperties(id)));

    public static final DeferredHolder<Item, PipetteItem> PIPETTE_ITEM =
            ITEMS.register("pipette", id -> new PipetteItem(itemProperties(id)));
    // Parashoes
    public static final DeferredHolder<Item, ParashoesItem> PARASHOES_ITEM =
            ITEMS.register("parashoes", id -> new ParashoesItem(itemProperties(id)));

    public static final DeferredHolder<Item, ClimbingGlovesItem> CLIMBING_GLOVES_ITEM =
            ITEMS.register("climbing_gloves", id -> new ClimbingGlovesItem(itemProperties(id)));

    public static final DeferredHolder<Item, TrashBagItem> TRASH_BAG_ITEM =
            ITEMS.register("trash_bag", id -> new TrashBagItem(itemProperties(id), 1));

    public static final DeferredHolder<Item, TrashBagItem> HEFTY_BAG_ITEM =
            ITEMS.register("hefty_bag", id -> new TrashBagItem(itemProperties(id), 18));

    public static final DeferredHolder<Item, NetItem> NET_ITEM =
            ITEMS.register("net", id -> new NetItem(itemProperties(id)));

    public static final DeferredHolder<Item, NetLauncherItem> NET_LAUNCHER_ITEM =
            ITEMS.register("net_launcher", id -> new NetLauncherItem(itemProperties(id)));

    /*******************************************************************************************************************
     * Blocks                                                                                                          *
     *******************************************************************************************************************/

    public static final DeferredHolder<Block, EnderPadBlock> ENDER_PAD_BLOCK =
            BLOCKS.register("ender_pad",
                    id -> new EnderPadBlock(blockProperties(id).strength(2.0F)));
    public static final DeferredHolder<Item, BlockItem> ENDER_PAD_BLOCK_ITEM =
            ITEMS.register("ender_pad", id -> new BlockItem(ENDER_PAD_BLOCK.get(), blockItemProperties(id)));

    public static final DeferredHolder<Block, PlayerPlateBlock> PLAYER_PLATE_BLOCK =
            BLOCKS.register("player_plate", id -> new PlayerPlateBlock(blockProperties(id).strength(2.0f)));
    public static final DeferredHolder<Item, BlockItem> PLAYER_PLATE_BLOCK_ITEM =
            ITEMS.register("player_plate", id -> new BlockItem(PLAYER_PLATE_BLOCK.get(), blockItemProperties(id)));

    public static final DeferredHolder<Block, SpawnerFrameBlock> SPAWNER_FRAME_BLOCK =
            BLOCKS.register("spawner_frame", id -> new SpawnerFrameBlock(blockProperties(id)));
    public static final DeferredHolder<Item, BlockItem> SPAWNER_FRAME_BLOCK_ITEM =
            ITEMS.register("spawner_frame", id -> new BlockItem(SPAWNER_FRAME_BLOCK.get(), blockItemProperties(id)));

    public static final DeferredHolder<Block, SunBlock> SUN_BLOCK =
            BLOCKS.register("sun", id -> new SunBlock(blockProperties(id).strength(2.0F).noOcclusion()));
    public static final DeferredHolder<Item, BlockItem> SUN_BLOCK_ITEM =
            ITEMS.register("sun", id -> new BlockItem(SUN_BLOCK.get(), blockItemProperties(id)));

    /*******************************************************************************************************************
     * Block Entity                                                                                                    *
     *******************************************************************************************************************/

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EnderPadBlockEntity>> ENDER_PAD_BLOCK_ENTITY =
            BLOCK_ENTITY_TYPES.register("ender_pad",
                    () -> new BlockEntityType<>(EnderPadBlockEntity::new, ENDER_PAD_BLOCK.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SunBlockEntity>> SUN_BLOCK_ENTITY =
            BLOCK_ENTITY_TYPES.register("sun",
                    () -> new BlockEntityType<>(SunBlockEntity::new, SUN_BLOCK.get()));

    /*******************************************************************************************************************
     * Container                                                                                                       *
     *******************************************************************************************************************/

    public static final DeferredHolder<MenuType<?>, MenuType<TrashBagContainer>> TRASH_BAG_CONTAINER =
            CONTAINERS.register("trash_bag",
                    () -> new MenuType<>(
                            ((windowId, inv) -> {
                                var size = inv.player.getItemInHand(InteractionHand.MAIN_HAND).getItem() == Registration.TRASH_BAG_ITEM.get() ?
                                        1 :
                                        18;
                                return new TrashBagContainer(windowId, inv,
                                        TrashBagItem.createFilterHandler(inv.player.getItemInHand(InteractionHand.MAIN_HAND),
                                                size, inv.player.level().registryAccess()),
                                        inv.player.getItemInHand(InteractionHand.MAIN_HAND));
                            }), FeatureFlags.DEFAULT_FLAGS));

    /*******************************************************************************************************************
     * Entity                                                                                                          *
     *******************************************************************************************************************/

    public static final DeferredHolder<EntityType<?>, EntityType<NetEntity>> NET_ENTITY =
            ENTITIES.register("net", () ->
                    EntityType.Builder.<NetEntity>of(NetEntity::new, MobCategory.MISC)
                            .sized(0.5F, 0.5F)
                            .clientTrackingRange(10)
                            .setShouldReceiveVelocityUpdates(true)
                            .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(Reference.MOD_ID, "net"))));

    /*******************************************************************************************************************
     * Creative Tabs                                                                                                   *
     *******************************************************************************************************************/

    // Main
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN_TAB
            = CREATIVE_MODE_TABS.register(Reference.MOD_ID, () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup." + Reference.MOD_ID))
            .icon(() -> ENDER_PAD_BLOCK_ITEM.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(ENDER_PAD_BLOCK_ITEM.get());
                output.accept(SUN_BLOCK_ITEM.get());
                output.accept(PLAYER_PLATE_BLOCK_ITEM.get());
                output.accept(SPAWNER_FRAME_BLOCK_ITEM.get());
                output.accept(CLIMBING_GLOVES_ITEM.get());
                output.accept(MAGNET_ITEM.get());
                output.accept(ELECTRIC_MAGNET_ITEM.get());
                output.accept(TRASH_BAG_ITEM.get());
                output.accept(HEFTY_BAG_ITEM.get());
                output.accept(SPAWNER_RELOCATOR_ITEM.get());
                output.accept(PARASHOES_ITEM.get());
                output.accept(NET_ITEM.get());
                output.accept(NET_LAUNCHER_ITEM.get());
            }).build());

    // Pipettes
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> PIPETTE_TAB
            = CREATIVE_MODE_TABS.register(Reference.MOD_ID + "_pipettes", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup." + Reference.MOD_ID + "_pipettes"))
            .icon(() -> PIPETTE_ITEM.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(PIPETTE_ITEM.get());
            }).build());

    /*******************************************************************************************************************
     * Register Capabilities                                                                                           *
     *******************************************************************************************************************/

    @SubscribeEvent
    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        // Magnet
        event.registerItem(
                Capabilities.Energy.ITEM,
                (stack, ctx) -> new EnergyContainingItem(stack) {
                    /**
                     * @return
                     */
                    @Override
                    protected EnergyBank initializeEnergyStorage() {
                       return new EnergyBank(ElectricMagnetItem.ENERGY_CAPACITY);
                    }
                },
                ELECTRIC_MAGNET_ITEM.get());

        // Net Launch
        event.registerItem(
                Capabilities.Energy.ITEM,
                (stack, ctx) -> new EnergyContainingItem(stack) {
                    /**
                     * @return
                     */
                    @Override
                    protected EnergyBank initializeEnergyStorage() {
                       return new EnergyBank(NetLauncherItem.ENERGY_CAPACITY);
                    }
                },
                NET_LAUNCHER_ITEM.get()
        );

        event.registerItem(
                Capabilities.Fluid.ITEM,
                (stack, ctx) -> new ItemAccessFluidHandler(ItemAccess.forStack(stack), PIPETTE_FLUID.get(), 1000),
                PIPETTE_ITEM.get()
        );
    }

    @SubscribeEvent
    public static void buildContents(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == PIPETTE_TAB.getKey()) {
            BuiltInRegistries.FLUID.stream()
                    .filter(fluid -> fluid.isSource(fluid.defaultFluidState()))
                    .forEach(fluid -> {
                        var pipetteStack = new ItemStack(PIPETTE_ITEM.get());
                        pipetteStack.set(PIPETTE_FLUID.get(), SimpleFluidContent.copyOf(new FluidStack(fluid, 1000)));
                        event.accept(pipetteStack);
                    });
        }
    }
}
