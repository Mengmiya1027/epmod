package com.epmod.network;

import com.epmod.client.ClientEvents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class S2CClearGlowPacket {
    public S2CClearGlowPacket() {
    }

    public static void encode(S2CClearGlowPacket msg, FriendlyByteBuf buf) {
        // 无数据需要写入
    }

    public static S2CClearGlowPacket decode(FriendlyByteBuf buf) {
        return new S2CClearGlowPacket();
    }

    public static void handle(S2CClearGlowPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(ClientEvents::clearGlowEntities);
        ctx.get().setPacketHandled(true);
    }
}