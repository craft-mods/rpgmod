package jp.mabu.rpgmod.item;

import jp.mabu.rpgmod.RpgData;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

// マナを消費して火球を放つワンド
// マナが足りないときは消費せず、その旨をアクションバーに表示する
public class FlameWandItem extends Item {
    public static final int MANA_COST = 20;

    public FlameWandItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.PASS;
        }
        if (!RpgData.consumeMana(serverPlayer, MANA_COST)) {
            serverPlayer.displayClientMessage(
                    Component.translatable("message.rpgmod.not_enough_mana", MANA_COST), true);
            return InteractionResult.FAIL;
        }
        Vec3 look = player.getLookAngle();
        Vec3 eye = player.getEyePosition();
        SmallFireball fireball = new SmallFireball(level, player, look);
        fireball.setPos(eye.add(look.scale(1.2)));
        level.addFreshEntity(fireball);
        level.playSound(null, player.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.8f, 1.0f);
        stack.hurtAndBreak(1, serverPlayer, hand);
        serverPlayer.displayClientMessage(
                Component.translatable("message.rpgmod.mana_status", RpgData.mana(serverPlayer), RpgData.maxMana(serverPlayer)), true);
        return InteractionResult.SUCCESS;
    }
}
