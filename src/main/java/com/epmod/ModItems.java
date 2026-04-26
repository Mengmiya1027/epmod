package com.epmod;

import com.epmod.item.ItemLifeDetector;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, EpMod.MODID);

    public static final RegistryObject<Item> LIFE_DETECTOR =
            ITEMS.register("life_detector", ItemLifeDetector::new);
}