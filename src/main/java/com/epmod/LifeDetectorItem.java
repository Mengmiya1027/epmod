package com.epmod.item;

import com.epmod.EPMOD;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim; // 【修复】正确导入UseAnim枚举
import net.minecraft.world.level.Level;

public class LifeDetectorItem extends Item {
    public static final int CHARGE_TICKS = 40; // 2秒蓄力
    public static final int COOLDOWN_TICKS = 200; // 10秒冷却
    public static final int DETECT_DURATION_TICKS = 200; // 10秒探测时长

    public LifeDetectorItem(Properties properties) {
        super(properties);
    }

    // 右键使用，开启蓄力
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);

        // 仅服务端执行核心逻辑
        if (!level.isClientSide) {
            // 冷却中禁止使用
            if (player.getCooldowns().isOnCooldown(this)) {
                return InteractionResultHolder.fail(itemStack);
            }
            // 开始蓄力
            player.startUsingItem(hand);
        }

        return InteractionResultHolder.consume(itemStack);
    }

    // 【修复】正确的蓄力总时长方法，官方规范签名
    @Override
    public int getUseDuration(ItemStack stack) {
        return CHARGE_TICKS;
    }

    // 【修复】正确的释放方法名releaseUsing，官方规范签名
    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        // 仅服务端执行，且必须是玩家实体
        if (level.isClientSide || !(entity instanceof Player player)) {
            super.releaseUsing(stack, level, entity, timeLeft);
            return;
        }

        // 计算蓄力时长，不足则不触发效果
        int chargeTime = this.getUseDuration(stack) - timeLeft;
        if (chargeTime < CHARGE_TICKS) {
            super.releaseUsing(stack, level, entity, timeLeft);
            return;
        }

        // 记录探测结束时间
        long endTime = level.getGameTime() + DETECT_DURATION_TICKS;
        EPMOD.DETECT_PLAYERS.put(player.getUUID(), endTime);
        EPMOD.LAST_HAS_ENEMY.put(player.getUUID(), false);

        // 添加冷却
        player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);

        // 销毁物品
        stack.shrink(1);

        super.releaseUsing(stack, level, entity, timeLeft);
    }

    // 【修复】正确的使用动画方法，导入UseAnim后正常生效
    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW; // 弓蓄力动画
    }
}