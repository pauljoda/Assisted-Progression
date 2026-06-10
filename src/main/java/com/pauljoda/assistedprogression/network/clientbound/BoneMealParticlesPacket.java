package com.pauljoda.assistedprogression.network.clientbound;

import com.pauljoda.nucleus.network.packets.ClientBoundPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BoneMealItem;

public record BoneMealParticlesPacket(BlockPos pos) implements ClientBoundPacket {
    public static final CustomPacketPayload.Type<BoneMealParticlesPacket> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("assisted_progression", "bonemealparticlespacket"));

    public static final StreamCodec<RegistryFriendlyByteBuf, BoneMealParticlesPacket> STREAM_CODEC =
            StreamCodec.ofMember(BoneMealParticlesPacket::write, BoneMealParticlesPacket::decode);

    /*******************************************************************************************************************
     * Encode/Decode                                                                                                   *
     *******************************************************************************************************************/

    public static BoneMealParticlesPacket decode(FriendlyByteBuf buf) {
        var position = buf.readBlockPos();
        return new BoneMealParticlesPacket(position);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    /**
     * @param friendlyByteBuf
     */
    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeBlockPos(pos);
    }

    /**
     * @param player
     */
    @Override
    public void handleOnClient(Player player) {
        if(pos != null )
            BoneMealItem.addGrowthParticles(player.level(), pos, 15);
    }

}
