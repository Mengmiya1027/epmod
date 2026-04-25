package com.epmod.event;

import com.epmod.EPMOD;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.scores.Team; // 【修复】使用官方Team接口
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = EPMOD.MOD_ID)
public class LifeDetectorEventHandler {
    private static final double DETECT_RADIUS = 20.0D; // 水平20格探测半径

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        for (var entry : EPMOD.DETECT_PLAYERS.entrySet()) {
            UUID playerUUID = entry.getKey();
            long detectEndTime = entry.getValue();

            ServerPlayer player = event.getServer().getPlayerList().getPlayer(playerUUID);
            if (player == null) {
                EPMOD.DETECT_PLAYERS.remove(playerUUID);
                EPMOD.LAST_HAS_ENEMY.remove(playerUUID);
                continue;
            }

            Level level = player.level();
            long currentGameTime = level.getGameTime();

            if (currentGameTime >= detectEndTime) {
                clearDetectorState(player);
                continue;
            }

            executeDetection(player, level);
        }
    }

    private static void executeDetection(ServerPlayer player, Level level) {
        Team playerTeam = player.getTeam(); // 【修复】使用Team接口类型
        boolean lastHasEnemy = EPMOD.LAST_HAS_ENEMY.getOrDefault(player.getUUID(), false);
        boolean currentHasEnemy = false;

        List<ServerPlayer> allPlayers = level.getServer().getPlayerList().getPlayers();
        for (ServerPlayer targetPlayer : allPlayers) {
            if (targetPlayer.getUUID().equals(player.getUUID())) {
                continue;
            }
            if (targetPlayer.isSpectator()) {
                continue;
            }
            // 【修复】使用Team接口的equals方法判断同队
            if (playerTeam != null && targetPlayer.getTeam() == playerTeam) {
                continue;
            }

            double horizontalDistance = Math.sqrt(
                    Math.pow(targetPlayer.getX() - player.getX(), 2) +
                            Math.pow(targetPlayer.getZ() - player.getZ(), 2)
            );

            if (horizontalDistance <= DETECT_RADIUS) {
                currentHasEnemy = true;
                targetPlayer.addEffect(new MobEffectInstance(MobEffects.GLOWING, 2, 0, false, false, false), player);
            }
        }

        if (!lastHasEnemy && currentHasEnemy) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§c§l生命探测仪探测到了敌人！"));
        }

        EPMOD.LAST_HAS_ENEMY.put(player.getUUID(), currentHasEnemy);
    }

    private static void clearDetectorState(ServerPlayer player) {
        EPMOD.DETECT_PLAYERS.remove(player.getUUID());
        EPMOD.LAST_HAS_ENEMY.remove(player.getUUID());

        Level level = player.level();
        List<ServerPlayer> allPlayers = level.getServer().getPlayerList().getPlayers();
        for (ServerPlayer targetPlayer : allPlayers) {
            targetPlayer.removeEffect(MobEffects.GLOWING);
        }
    }
}