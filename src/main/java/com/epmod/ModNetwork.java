package com.epmod;

import com.epmod.network.S2CClearGlowPacket;
import com.epmod.network.S2CGlowEntitiesPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModNetwork {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(EpMod.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static int packetId = 0;

    public static void init() {
        CHANNEL.registerMessage(packetId++, S2CGlowEntitiesPacket.class,
                S2CGlowEntitiesPacket::encode,
                S2CGlowEntitiesPacket::decode,
                S2CGlowEntitiesPacket::handle);
        CHANNEL.registerMessage(packetId++, S2CClearGlowPacket.class,
                S2CClearGlowPacket::encode,
                S2CClearGlowPacket::decode,
                S2CClearGlowPacket::handle);
    }
}