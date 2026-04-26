package com.epmod.client;

import com.epmod.EpMod;
import com.epmod.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Mod.EventBusSubscriber(modid = EpMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ClientEvents {
    // 设为 public，供 ClientForgeEvents 访问
    public static final Set<Integer> glowEntityIds = Collections.synchronizedSet(new HashSet<>());

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            net.minecraft.client.renderer.item.ItemProperties.register(
                    ModItems.LIFE_DETECTOR.get(),
                    ResourceLocation.fromNamespaceAndPath(EpMod.MODID, "pull"),
                    (stack, level, entity, seed) -> {
                        if (entity == null) return 0.0F;
                        if (entity.getUseItem() != stack) return 0.0F;
                        int useTicks = stack.getUseDuration() - entity.getUseItemRemainingTicks();
                        return Math.min(useTicks / 40.0F, 1.0F);
                    }
            );
        });
    }

    public static void handleGlowEntities(Set<Integer> entityIds) {
        glowEntityIds.clear();
        glowEntityIds.addAll(entityIds);
    }

    public static void clearGlowEntities() {
        glowEntityIds.clear();
    }
}