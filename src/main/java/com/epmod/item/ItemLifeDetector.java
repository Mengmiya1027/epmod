package com.epmod.item;

import com.epmod.logic.DetectorLogic;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

public class ItemLifeDetector extends Item {
    private static final int USE_DURATION = 72000; // 足够大的数，配合getUseDuration
    private static final int CHARGE_TICKS = 40;    // 2秒蓄力

    public ItemLifeDetector() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return USE_DURATION;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW; // 使用弓的动画，可通过ItemProperties读取pull进度
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (DetectorLogic.isPlayerScanning(player.getUUID())) {
            if (!level.isClientSide) {
                player.displayClientMessage(
                        Component.literal("§c§l生命探测仪已激活，请等待当前探测结束！"), true);
            }
            return InteractionResultHolder.fail(stack);
        }
        // 开始使用物品，启用蓄力进度
        player.startUsingItem(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 0.5F, 1.0F);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity living, ItemStack stack, int remainingTicks) {
        if (!(living instanceof Player player)) return;
        int usedTicks = this.getUseDuration(stack) - remainingTicks;
        if (usedTicks >= CHARGE_TICKS) {
            // 蓄力完成
            player.stopUsingItem(); // 停止使用状态
            if (!level.isClientSide) {
                DetectorLogic.startScan(player);
                // 消耗物品
                stack.shrink(1);
            }
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity living) {
        // 正常结束时调用，由于我们在onUseTick中手动停止了，这里一般不会触发，但保留安全处理
        return stack;
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity living, int timeCharged) {
        // 如果玩家提前松手，取消使用
        if (!level.isClientSide && living instanceof Player player) {
            player.stopUsingItem();
        }
    }
}