package com.pauljoda.assistedprogression.manager;

import com.pauljoda.assistedprogression.lib.Reference;
import com.pauljoda.assistedprogression.network.clientbound.BoneMealParticlesPacket;
import com.pauljoda.nucleus.network.packets.ClientBoundPacket;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Manages the network communication for the Nucleus mod.
 * <p>
 * Based on https://github.com/AppliedEnergistics/Applied-Energistics-2 for new network handling
 */
@EventBusSubscriber(modid = Reference.MOD_ID)
public class NetworkManager {

    /**
     * Initializes the NetworkManager.
     *
     * @param event the event to handle payload registration
     */
    @SubscribeEvent
    public static void init(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar(Reference.MOD_ID);

       registrar.playToClient(BoneMealParticlesPacket.TYPE, BoneMealParticlesPacket.STREAM_CODEC, ClientBoundPacket::handleOnClient);
    }
}
