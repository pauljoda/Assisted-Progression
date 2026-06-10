package com.pauljoda.assistedprogression.testharness;

import com.pauljoda.assistedprogression.lib.Reference;
import com.pauljoda.assistedprogression.lib.Registration;
import com.pauljoda.assistedprogression.common.entities.NetEntity;
import com.pauljoda.assistedprogression.common.items.PipetteItem;
import com.pauljoda.assistedprogression.common.items.TrashBagItem;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.transfer.access.ItemAccess;

/**
 * Deterministic in-world regression tests for Assisted Progression behavior that
 * is hard to validate reliably through remote GUI input.
 */
public final class AssistedProgressionGameTests {
    public static final DeferredRegister<Consumer<GameTestHelper>> TEST_FUNCTIONS =
            DeferredRegister.create(BuiltInRegistries.TEST_FUNCTION, Reference.MOD_ID);

    public static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> PIPETTE_FILLS_FROM_WORLD_SOURCE =
            TEST_FUNCTIONS.register("pipette_fills_from_world_source", () -> AssistedProgressionGameTests::pipetteFillsFromWorldSource);

    public static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> PIPETTE_DRAINS_INTO_WORLD =
            TEST_FUNCTIONS.register("pipette_drains_into_world", () -> AssistedProgressionGameTests::pipetteDrainsIntoWorld);

    public static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> TRASH_BAG_FILTER_PERSISTS =
            TEST_FUNCTIONS.register("trash_bag_filter_persists", () -> AssistedProgressionGameTests::trashBagFilterPersists);

    public static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> TRASH_BAG_MATCH_IGNORES_COUNT_AND_DAMAGE =
            TEST_FUNCTIONS.register("trash_bag_match_ignores_count_and_damage", () -> AssistedProgressionGameTests::trashBagMatchIgnoresCountAndDamage);

    public static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> NET_CAPTURE_FILTERS_ENTITIES =
            TEST_FUNCTIONS.register("net_capture_filters_entities", () -> AssistedProgressionGameTests::netCaptureFiltersEntities);

    private static final Identifier PIPETTE_FILLS_FROM_WORLD_SOURCE_ID =
            Identifier.fromNamespaceAndPath(Reference.MOD_ID, "pipette_fills_from_world_source");
    private static final Identifier PIPETTE_DRAINS_INTO_WORLD_ID =
            Identifier.fromNamespaceAndPath(Reference.MOD_ID, "pipette_drains_into_world");
    private static final Identifier TRASH_BAG_FILTER_PERSISTS_ID =
            Identifier.fromNamespaceAndPath(Reference.MOD_ID, "trash_bag_filter_persists");
    private static final Identifier TRASH_BAG_MATCH_IGNORES_COUNT_AND_DAMAGE_ID =
            Identifier.fromNamespaceAndPath(Reference.MOD_ID, "trash_bag_match_ignores_count_and_damage");
    private static final Identifier NET_CAPTURE_FILTERS_ENTITIES_ID =
            Identifier.fromNamespaceAndPath(Reference.MOD_ID, "net_capture_filters_entities");

    private AssistedProgressionGameTests() {
    }

    public static void registerTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> environment = event.registerEnvironment(
                Identifier.fromNamespaceAndPath(Reference.MOD_ID, "default")
        );

        registerTest(event, environment, PIPETTE_FILLS_FROM_WORLD_SOURCE_ID);
        registerTest(event, environment, PIPETTE_DRAINS_INTO_WORLD_ID);
        registerTest(event, environment, TRASH_BAG_FILTER_PERSISTS_ID);
        registerTest(event, environment, TRASH_BAG_MATCH_IGNORES_COUNT_AND_DAMAGE_ID);
        registerTest(event, environment, NET_CAPTURE_FILTERS_ENTITIES_ID);
    }

    private static void registerTest(RegisterGameTestsEvent event,
                                     Holder<TestEnvironmentDefinition<?>> environment,
                                     Identifier id) {
        event.registerTest(
                id,
                new FunctionGameTestInstance(
                        ResourceKey.create(BuiltInRegistries.TEST_FUNCTION.key(), id),
                        new TestData<>(
                                environment,
                                Identifier.withDefaultNamespace("empty"),
                                100,
                                0,
                                true,
                                Rotation.NONE
                        )
                )
        );
    }

    private static void netCaptureFiltersEntities(GameTestHelper helper) {
        var cow = EntityType.COW.create(helper.getLevel(), net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        var wither = EntityType.WITHER.create(helper.getLevel(), net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        var arrow = EntityType.ARROW.create(helper.getLevel(), net.minecraft.world.entity.EntitySpawnReason.COMMAND);

        if (cow == null || wither == null || arrow == null) {
            helper.fail("Failed to create vanilla entities for net capture filter test");
            return;
        }

        if (!NetEntity.canCaptureEntity(cow)) {
            helper.fail("Expected mob net to allow a normal living mob such as cow");
            return;
        }
        if (NetEntity.canCaptureEntity(wither)) {
            helper.fail("Expected mob net to reject Wither boss");
            return;
        }
        if (NetEntity.canCaptureEntity(arrow)) {
            helper.fail("Expected mob net to reject non-living projectile entities");
            return;
        }

        helper.succeed();
    }

    private static void trashBagFilterPersists(GameTestHelper helper) {
        ItemStack bag = new ItemStack(Registration.HEFTY_BAG_ITEM.get());
        ItemStack filter = new ItemStack(Items.DIAMOND, 7);

        var handler = TrashBagItem.createFilterHandler(bag, 18, helper.getLevel().registryAccess());
        handler.setStack(3, filter);

        var reloaded = TrashBagItem.createFilterHandler(bag, 18, helper.getLevel().registryAccess());
        ItemStack loaded = reloaded.getStack(3);
        if (loaded.isEmpty() || loaded.getItem() != Items.DIAMOND || loaded.getCount() != 7) {
            helper.fail("Expected hefty bag slot 3 to persist 7 diamonds, found " + loaded);
            return;
        }

        if (reloaded.size() != 18) {
            helper.fail("Expected hefty bag filter handler to expose 18 slots, found " + reloaded.size());
            return;
        }

        helper.succeed();
    }

    private static void trashBagMatchIgnoresCountAndDamage(GameTestHelper helper) {
        ItemStack filter = new ItemStack(Items.IRON_SWORD, 1);
        filter.setDamageValue(1);
        ItemStack picked = new ItemStack(Items.IRON_SWORD, 64);
        picked.setDamageValue(150);

        if (!TrashBagItem.filterMatches(filter, picked)) {
            helper.fail("Expected trash filter to match same item while ignoring stack size and damage");
            return;
        }

        ItemStack different = new ItemStack(Items.DIAMOND_SWORD);
        if (TrashBagItem.filterMatches(filter, different)) {
            helper.fail("Expected trash filter to reject a different item type");
            return;
        }

        helper.succeed();
    }

    private static void pipetteFillsFromWorldSource(GameTestHelper helper) {
        BlockPos relativeWater = new BlockPos(1, 1, 1);
        BlockPos absoluteWater = helper.absolutePos(relativeWater);
        helper.setBlock(relativeWater, Blocks.WATER);

        ItemStack stack = new ItemStack(Registration.PIPETTE_ITEM.get());
        var handler = stack.getCapability(Capabilities.Fluid.ITEM, ItemAccess.forStack(stack));
        if (handler == null) {
            helper.fail("Pipette did not expose item fluid capability");
            return;
        }

        if (!PipetteItem.fillFromWorld(helper.getLevel(), absoluteWater, handler)) {
            helper.fail("Pipette did not fill from a vanilla water source block");
            return;
        }

        var content = stack.getOrDefault(Registration.PIPETTE_FLUID.get(), SimpleFluidContent.EMPTY);
        if (content.isEmpty() || content.copy().getFluid() != Fluids.WATER || content.copy().getAmount() != 1000) {
            helper.fail("Expected pipette to contain 1000 mB water, found " + content.copy());
            return;
        }

        if (!helper.getBlockState(relativeWater).isAir()) {
            helper.fail("Expected source water block to be removed after filling pipette");
            return;
        }

        helper.succeed();
    }

    private static void pipetteDrainsIntoWorld(GameTestHelper helper) {
        BlockPos relativeTarget = new BlockPos(1, 1, 1);
        BlockPos absoluteTarget = helper.absolutePos(relativeTarget);
        helper.setBlock(relativeTarget, Blocks.AIR);

        ItemStack stack = new ItemStack(Registration.PIPETTE_ITEM.get());
        stack.set(Registration.PIPETTE_FLUID.get(), SimpleFluidContent.copyOf(new FluidStack(Fluids.WATER, 1000)));
        var handler = stack.getCapability(Capabilities.Fluid.ITEM, ItemAccess.forStack(stack));
        if (handler == null) {
            helper.fail("Pipette did not expose item fluid capability");
            return;
        }

        if (!PipetteItem.drainIntoWorld(helper.getLevel(), absoluteTarget, net.minecraft.core.Direction.UP, null, handler)) {
            helper.fail("Pipette did not drain 1000 mB water into the world");
            return;
        }

        if (helper.getLevel().getFluidState(absoluteTarget).getType() != Fluids.WATER ||
                !helper.getLevel().getFluidState(absoluteTarget).isSource()) {
            helper.fail("Expected target block to become source water");
            return;
        }

        var content = stack.getOrDefault(Registration.PIPETTE_FLUID.get(), SimpleFluidContent.EMPTY);
        if (!content.isEmpty()) {
            helper.fail("Expected pipette to be empty after draining, found " + content.copy());
            return;
        }

        helper.succeed();
    }
}
