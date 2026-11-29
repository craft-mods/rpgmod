package jp.mabu.rpgmod;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

// プレイヤーのRPGデータ（レベル・経験値・マナ）の保存と計算を担当する
// データはプレイヤーの永続NBT（ForgeData配下の "rpgmod" コンパウンド）に保存し、
// 死亡時の復活では RpgEvents の Clone 処理で引き継ぐ
public final class RpgData {
    private static final String KEY = "rpgmod";
    private static final String KEY_LEVEL = "level";
    private static final String KEY_XP = "xp";
    private static final String KEY_MANA = "mana";

    // レベルごとのボーナス用モディファイアID（固定IDで付け替え可能にする）
    private static final Identifier HEALTH_MODIFIER_ID = Identifier.fromNamespaceAndPath(RpgMod.MODID, "level_health");
    private static final Identifier ATTACK_MODIFIER_ID = Identifier.fromNamespaceAndPath(RpgMod.MODID, "level_attack");

    // レベル1のときのマナ最大値。レベルが上がるごとに増える
    public static final int BASE_MAX_MANA = 100;
    public static final int MAX_MANA_PER_LEVEL = 10;
    // レベルごとの体力ボーナス（ハート1個 = 2）
    public static final double HEALTH_PER_LEVEL = 2.0;
    // レベルごとの攻撃力ボーナス
    public static final double ATTACK_PER_LEVEL = 0.5;

    private RpgData() {
    }

    private static CompoundTag data(Player player) {
        CompoundTag root = player.getPersistentData();
        if (!root.contains(KEY)) {
            CompoundTag fresh = new CompoundTag();
            fresh.putInt(KEY_LEVEL, 1);
            fresh.putInt(KEY_XP, 0);
            fresh.putInt(KEY_MANA, BASE_MAX_MANA);
            root.put(KEY, fresh);
        }
        return root.getCompoundOrEmpty(KEY);
    }

    private static void save(Player player, CompoundTag tag) {
        player.getPersistentData().put(KEY, tag);
    }

    public static int level(Player player) {
        return Math.max(1, data(player).getIntOr(KEY_LEVEL, 1));
    }

    public static int xp(Player player) {
        return Math.max(0, data(player).getIntOr(KEY_XP, 0));
    }

    public static int mana(Player player) {
        return Math.max(0, data(player).getIntOr(KEY_MANA, 0));
    }

    public static int maxMana(Player player) {
        return BASE_MAX_MANA + (level(player) - 1) * MAX_MANA_PER_LEVEL;
    }

    // 次のレベルまでに必要な経験値（レベルが上がるほど重くなる）
    public static int xpToNext(int level) {
        return 80 + (level - 1) * 40;
    }

    public static void setMana(Player player, int value) {
        CompoundTag tag = data(player);
        tag.putInt(KEY_MANA, Math.max(0, Math.min(maxMana(player), value)));
        save(player, tag);
    }

    // マナを消費する。足りなければ消費せず false を返す
    public static boolean consumeMana(Player player, int cost) {
        if (mana(player) < cost) {
            return false;
        }
        setMana(player, mana(player) - cost);
        return true;
    }

    // 経験値を加算し、レベルアップしたら true を返す
    public static boolean addXp(ServerPlayer player, int amount) {
        CompoundTag tag = data(player);
        int lv = Math.max(1, tag.getIntOr(KEY_LEVEL, 1));
        int xp = Math.max(0, tag.getIntOr(KEY_XP, 0)) + amount;
        boolean leveledUp = false;
        while (xp >= xpToNext(lv)) {
            xp -= xpToNext(lv);
            lv++;
            leveledUp = true;
        }
        tag.putInt(KEY_LEVEL, lv);
        tag.putInt(KEY_XP, xp);
        if (leveledUp) {
            // レベルアップ時はマナを全回復させる
            tag.putInt(KEY_MANA, maxMana(player));
        }
        save(player, tag);
        if (leveledUp) {
            applyLevelBonuses(player);
            player.sendSystemMessage(Component.translatable("message.rpgmod.level_up", lv));
            // レベルアップ時は満タンまで回復させる
            player.setHealth(player.getMaxHealth());
        }
        return leveledUp;
    }

    // レベルに応じた体力・攻撃力ボーナスを属性モディファイアとして付け直す
    public static void applyLevelBonuses(Player player) {
        int lv = level(player);
        applyModifier(player, Attributes.MAX_HEALTH, HEALTH_MODIFIER_ID, (lv - 1) * HEALTH_PER_LEVEL);
        applyModifier(player, Attributes.ATTACK_DAMAGE, ATTACK_MODIFIER_ID, (lv - 1) * ATTACK_PER_LEVEL);
    }

    private static void applyModifier(Player player, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute,
                                      Identifier id, double value) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        AttributeModifier existing = instance.getModifier(id);
        if (existing != null) {
            if (existing.amount() == value) {
                return;
            }
            instance.removeModifier(id);
        }
        if (value != 0.0) {
            instance.addPermanentModifier(new AttributeModifier(id, value, AttributeModifier.Operation.ADD_VALUE));
        }
    }

    // 死亡・次元移動などでプレイヤーが作り直されたときにデータを引き継ぐ
    public static void copyFrom(Player target, Player source) {
        CompoundTag sourceRoot = source.getPersistentData();
        if (sourceRoot.contains(KEY)) {
            target.getPersistentData().put(KEY, sourceRoot.getCompoundOrEmpty(KEY).copy());
        }
        applyLevelBonuses(target);
    }

    // ステータス表示用の文章
    public static Component statusText(Player player) {
        int lv = level(player);
        return Component.translatable("message.rpgmod.status",
                lv, xp(player), xpToNext(lv), mana(player), maxMana(player));
    }
}
