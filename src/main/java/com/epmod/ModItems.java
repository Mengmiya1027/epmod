package com.epmod;

import com.epmod.item.LifeDetectorItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, EPMOD.MOD_ID);

    // 注册生命探测仪自定义物品，堆叠上限1
    public static final RegistryObject<Item> LIFE_DETECTOR = ITEMS.register("life_detector",
            () -> new LifeDetectorItem(new Item.Properties().stacksTo(1)));
}