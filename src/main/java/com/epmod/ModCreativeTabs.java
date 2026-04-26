package com.epmod;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, EpMod.MODID);

    public static final RegistryObject<CreativeModeTab> EPMOD_TAB = CREATIVE_TABS.register("epmod_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.epmod"))
                    .icon(() -> new ItemStack(ModItems.LIFE_DETECTOR.get()))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.LIFE_DETECTOR.get());
                    })
                    .withTabsBefore(CreativeModeTabs.SPAWN_EGGS) // 放置在所有原版标签之前的位置，可调整
                    .build());
}