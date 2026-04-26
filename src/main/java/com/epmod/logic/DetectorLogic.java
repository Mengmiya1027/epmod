package com.epmod.logic;

import com.epmod.ModNetwork;
import com.epmod.network.S2CClearGlowPacket;
import com.epmod.network.S2CGlowEntitiesPacket;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.Team;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.network.PacketDistributor;

import java.util.*;
import java.util.stream.Collectors;

public class DetectorLogic {
    private static final Map<UUID, ScanTask> activeTasks = new HashMap<>();
    private static final double HORIZONTAL_RANGE = 20.0;
    // 跟踪被当前扫描添加了发光效果的实体，用于扫描结束时移除
    private static final Map<UUID, Set<Integer>> glowingEntitiesByUser = new HashMap<>();

    public static boolean isPlayerScanning(UUID uuid) {
        return activeTasks.containsKey(uuid);
    }

    public static void startScan(Player player) {
        activeTasks.put(player.getUUID(), new ScanTask(System.currentTimeMillis()));
        // 发送开始扫描消息
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.displayClientMessage(
                    Component.literal("§e§l生命探测仪已激活！"), true);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side != LogicalSide.SERVER) return;
        if (!(event.player instanceof ServerPlayer serverPlayer)) return;

        ScanTask task = activeTasks.get(serverPlayer.getUUID());
        if (task == null) return;

        long elapsed = System.currentTimeMillis() - task.startTime;
        if (elapsed > 10_000) {
            // 先移除发光效果
            removeGlowingEffects(serverPlayer);
            // 发送清除包给队友
            sendClearToTeam(serverPlayer);
            // 清除任务
            activeTasks.remove(serverPlayer.getUUID());
            glowingEntitiesByUser.remove(serverPlayer.getUUID());

            // 发送扫描结束消息
            serverPlayer.displayClientMessage(
                    Component.literal("§e§l生命探测仪探测已结束"), true);
            return;
        }

        // 扫描同维度水平半径20以内的敌人
        Set<Integer> enemyIds = serverPlayer.serverLevel().players().stream()
                .filter(p -> p != serverPlayer)
                .filter(p -> !p.isSpectator())
                .filter(p -> isEnemy(serverPlayer, p))
                .filter(p -> isWithinHorizontalRange(serverPlayer, p, HORIZONTAL_RANGE))
                .map(Player::getId)
                .collect(Collectors.toSet());

        boolean hasEnemyNow = !enemyIds.isEmpty();
        if (!task.lastHadEnemy && hasEnemyNow) {
            serverPlayer.displayClientMessage(
                    Component.literal("§b§l生命探测仪探测到了敌人！"), false);
        }
        task.lastHadEnemy = hasEnemyNow;

        // 应用发光效果到敌人
        applyGlowingEffectToEnemies(serverPlayer, enemyIds);

        // 发送敌人ID列表给使用者及队友（用于客户端状态记录，不再用于渲染）
        S2CGlowEntitiesPacket packet = new S2CGlowEntitiesPacket(enemyIds);
        sendToOwnerAndTeam(serverPlayer, packet);
    }

    private static void applyGlowingEffectToEnemies(ServerPlayer user, Set<Integer> enemyIds) {
        // 获取之前为该使用者添加发光的实体ID
        Set<Integer> previousGlowing = glowingEntitiesByUser.computeIfAbsent(user.getUUID(), k -> new HashSet<>());
        // 需要移除发光的实体：上次有但这次没有的
        Set<Integer> toRemove = new HashSet<>(previousGlowing);
        toRemove.removeAll(enemyIds);

        // 移除不再符合条件的实体的发光效果
        for (int id : toRemove) {
            if (user.serverLevel().getEntity(id) instanceof LivingEntity living) {
                living.removeEffect(MobEffects.GLOWING);
            }
        }

        // 为当前敌人添加或刷新发光效果
        for (int id : enemyIds) {
            if (user.serverLevel().getEntity(id) instanceof LivingEntity living) {
                // 如果已有发光效果，检查持续时间，不足则刷新；否则添加新效果
                MobEffectInstance effect = living.getEffect(MobEffects.GLOWING);
                if (effect == null || effect.getDuration() < 210) {
                    living.addEffect(new MobEffectInstance(MobEffects.GLOWING, 210, 0, false, false));
                }
            }
        }

        // 更新跟踪集合
        previousGlowing.clear();
        previousGlowing.addAll(enemyIds);
    }

    private static void removeGlowingEffects(ServerPlayer user) {
        Set<Integer> glowingIds = glowingEntitiesByUser.get(user.getUUID());
        if (glowingIds != null) {
            for (int id : glowingIds) {
                if (user.serverLevel().getEntity(id) instanceof LivingEntity living) {
                    living.removeEffect(MobEffects.GLOWING);
                }
            }
        }
    }

    // 其余方法保持不变...
    private static boolean isEnemy(ServerPlayer user, ServerPlayer target) {
        Team userTeam = user.getScoreboard().getPlayersTeam(user.getScoreboardName());
        Team targetTeam = target.getScoreboard().getPlayersTeam(target.getScoreboardName());
        if (userTeam == null || targetTeam == null) return true;
        return !userTeam.equals(targetTeam);
    }

    private static boolean isWithinHorizontalRange(Player user, Player target, double radius) {
        double dx = user.getX() - target.getX();
        double dz = user.getZ() - target.getZ();
        return (dx * dx + dz * dz) <= (radius * radius);
    }

    private static void sendToOwnerAndTeam(ServerPlayer owner, S2CGlowEntitiesPacket packet) {
        Team ownerTeam = owner.getScoreboard().getPlayersTeam(owner.getScoreboardName());
        for (ServerPlayer player : owner.server.getPlayerList().getPlayers()) {
            if (player == owner) {
                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
            } else {
                Team playerTeam = player.getScoreboard().getPlayersTeam(player.getScoreboardName());
                if (ownerTeam != null && ownerTeam.equals(playerTeam)) {
                    ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
                }
            }
        }
    }

    private static void sendClearToTeam(ServerPlayer owner) {
        S2CClearGlowPacket clear = new S2CClearGlowPacket();
        Team ownerTeam = owner.getScoreboard().getPlayersTeam(owner.getScoreboardName());
        for (ServerPlayer player : owner.server.getPlayerList().getPlayers()) {
            if (player == owner) {
                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), clear);
            } else {
                Team playerTeam = player.getScoreboard().getPlayersTeam(player.getScoreboardName());
                if (ownerTeam != null && ownerTeam.equals(playerTeam)) {
                    ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), clear);
                }
            }
        }
    }

    private static class ScanTask {
        final long startTime;
        boolean lastHadEnemy;

        ScanTask(long startTime) {
            this.startTime = startTime;
        }
    }
}