package jp.mabu.rpgmod;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.tick.PlayerTickEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

// ゲーム内イベントとRPGシステムをつなぐハンドラ群（サーバー側のみで処理する）
@Mod.EventBusSubscriber(modid = RpgMod.MODID)
public final class RpgEvents {
    // マナの自然回復の間隔（tick）。この間隔ごとに1回復する
    private static final int MANA_REGEN_INTERVAL = 20;

    private RpgEvents() {
    }

    // モブを倒したら、そのモブの体力に応じたRPG経験値を倒したプレイヤーへ与える
    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Mob mob)) {
            return;
        }
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) {
            return;
        }
        int gained = 10 + (int) Math.min(90, mob.getMaxHealth());
        boolean leveledUp = RpgData.addXp(player, gained);
        if (!leveledUp) {
            player.displayClientMessage(
                    Component.translatable("message.rpgmod.xp_gained",
                            gained, RpgData.level(player), RpgData.xp(player), RpgData.xpToNext(RpgData.level(player))),
                    true);
        }
    }

    // マナの自然回復
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (player.tickCount % MANA_REGEN_INTERVAL != 0) {
            return;
        }
        if (RpgData.mana(player) < RpgData.maxMana(player)) {
            RpgData.setMana(player, RpgData.mana(player) + 1);
        }
    }

    // ログイン時にレベルボーナスを付け直し、ステータスを知らせる
    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            RpgData.applyLevelBonuses(player);
            player.sendSystemMessage(RpgData.statusText(player));
        }
    }

    // 死亡・クリア後のプレイヤー作り直しでRPGデータを引き継ぐ
    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (event.getEntity() instanceof ServerPlayer player
                && event.getOriginal() instanceof ServerPlayer original) {
            RpgData.copyFrom(player, original);
        }
    }
}
