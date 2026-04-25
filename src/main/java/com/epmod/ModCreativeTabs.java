package com.epmod;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    // 官方标准创造标签页注册器，1.20.1正确注册方式
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, EPMOD.MOD_ID);

    public static final RegistryObject<CreativeModeTab> EPMOD_TAB = CREATIVE_TABS.register("epmod_tab",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModItems.LIFE_DETECTOR.get()))
                    .title(Component.translatable("itemGroup.epmod"))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.LIFE_DETECTOR.get());
                    })
                    .build());
}