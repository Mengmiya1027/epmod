package com.epmod;

import com.epmod.event.LifeDetectorEventHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Mod(EPMOD.MOD_ID)
public class EPMOD {
    public static final String MOD_ID = "epmod";

    // 全局状态管理（服务端专用，线程安全）
    public static final Map<UUID, Long> DETECT_PLAYERS = new ConcurrentHashMap<>();
    public static final Map<UUID, Boolean> LAST_HAS_ENEMY = new ConcurrentHashMap<>();

    // 1.20.1官方规范写法，解决过时警告
    public EPMOD(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();

        // 绑定注册器到模组事件总线
        ModItems.ITEMS.register(modEventBus);
        ModCreativeTabs.CREATIVE_TABS.register(modEventBus);

        // 注册事件处理器
        MinecraftForge.EVENT_BUS.register(new LifeDetectorEventHandler());
        MinecraftForge.EVENT_BUS.register(this);
    }
}