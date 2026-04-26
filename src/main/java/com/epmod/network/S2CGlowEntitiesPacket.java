package com.epmod.network;

import com.epmod.client.ClientEvents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

public class S2CGlowEntitiesPacket {
    private final Set<Integer> entityIds;

    public S2CGlowEntitiesPacket(Set<Integer> entityIds) {
        this.entityIds = entityIds;
    }

    public static void encode(S2CGlowEntitiesPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.entityIds.size());
        for (int id : msg.entityIds) {
            buf.writeInt(id);
        }
    }

    public static S2CGlowEntitiesPacket decode(FriendlyByteBuf buf) {
        int size = buf.readInt();
        Set<Integer> ids = new HashSet<>();
        for (int i = 0; i < size; i++) {
            ids.add(buf.readInt());
        }
        return new S2CGlowEntitiesPacket(ids);
    }

    public static void handle(S2CGlowEntitiesPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> ClientEvents.handleGlowEntities(msg.entityIds));
        ctx.get().setPacketHandled(true);
    }
}