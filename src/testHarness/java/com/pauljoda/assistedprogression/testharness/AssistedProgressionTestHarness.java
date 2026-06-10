package com.pauljoda.assistedprogression.testharness;

import com.pauljoda.assistedprogression.testharness.AssistedProgressionGameTests;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

/**
 * Development-only Assisted Progression test harness mod.
 *
 * <p>This lives in the {@code testHarness} source set so GameTests and probes
 * are available during dev runs without being packaged in the production jar.</p>
 */
@Mod(AssistedProgressionTestHarness.MODID)
public final class AssistedProgressionTestHarness {
    public static final String MODID = "assisted_progression_test";

    public AssistedProgressionTestHarness(IEventBus modEventBus) {
        AssistedProgressionGameTests.TEST_FUNCTIONS.register(modEventBus);
        modEventBus.addListener(AssistedProgressionGameTests::registerTests);
    }
}
