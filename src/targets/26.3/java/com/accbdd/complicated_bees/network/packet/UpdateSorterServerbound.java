package com.accbdd.complicated_bees.network.packet;


import com.accbdd.complicated_bees.block.entity.BeeSorterBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

import static com.accbdd.complicated_bees.ComplicatedBees.MODID;

public record UpdateSorterServerbound(BlockPos pos, byte[] newFilters, List<String> speciesFilters) implements CustomPacketPayload {
    public static final Type<UpdateSorterServerbound> TYPE = new Type<>(Identifier.fromNamespaceAndPath(MODID, "update_sorter_serverbound"));
    public static final StreamCodec<RegistryFriendlyByteBuf, UpdateSorterServerbound> STREAM_CODEC = StreamCodec.of(UpdateSorterServerbound::encode, UpdateSorterServerbound::decode);

    private static void encode(RegistryFriendlyByteBuf buf, UpdateSorterServerbound payload) {
        buf.writeBlockPos(payload.pos);
        buf.writeByteArray(payload.newFilters);
        buf.writeVarInt(payload.speciesFilters.size());
        for (String species : payload.speciesFilters) buf.writeUtf(species);
    }

    private static UpdateSorterServerbound decode(RegistryFriendlyByteBuf buffer) {
        return new UpdateSorterServerbound(buffer.readBlockPos(), buffer.readByteArray(), readSpecies(buffer));
    }

    private static List<String> readSpecies(RegistryFriendlyByteBuf buffer) {
        int count = buffer.readVarInt();
        if (count < 0) throw new io.netty.handler.codec.DecoderException("Negative species-filter count");
        List<String> values = new ArrayList<>(Math.min(count, 36));
        for (int i = 0; i < count; i++) values.add(buffer.readUtf());
        return values;
    }

    public static void handle(UpdateSorterServerbound packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            ServerPlayer sender = (ServerPlayer) context.player();
            if (!(sender.containerMenu instanceof com.accbdd.complicated_bees.screen.BeeSorterMenu menu)
                    || !menu.getPos().equals(packet.pos) || !menu.stillValid(sender)
                    || packet.newFilters.length != 6 || packet.speciesFilters.size() != 36) return;
            for (byte filter : packet.newFilters) if (filter < 0 || filter >= 6) return;
            if (sender.level().getBlockEntity(packet.pos) instanceof BeeSorterBlockEntity sorter) {
                sorter.setTypeFilters(packet.newFilters.clone());
                sorter.setSpeciesFilters(packet.speciesFilters.toArray(String[]::new));
                sender.level().sendBlockUpdated(packet.pos, sorter.getBlockState(), sorter.getBlockState(), 3);
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
