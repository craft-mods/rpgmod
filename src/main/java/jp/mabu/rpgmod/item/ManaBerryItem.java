package jp.mabu.rpgmod.item;

import jp.mabu.rpgmod.RpgData;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

// 食べるとマナが回復する実
public class ManaBerryItem extends Item {
    public static final int MANA_RESTORE = 30;

    public ManaBerryItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide() && entity instanceof ServerPlayer player) {
            RpgData.setMana(player, RpgData.mana(player) + MANA_RESTORE);
            player.displayClientMessage(
                    Component.translatable("message.rpgmod.mana_status", RpgData.mana(player), RpgData.maxMana(player)), true);
        }
        return result;
    }
}
