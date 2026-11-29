package jp.mabu.rpgmod;

import jp.mabu.rpgmod.item.FlameWandItem;
import jp.mabu.rpgmod.item.ManaBerryItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

// このModが追加するブロック・アイテム・クリエイティブタブの登録をまとめる
public final class ModContent {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, RpgMod.MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, RpgMod.MODID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, RpgMod.MODID);

    // ミスリル製ツールの修理素材タグ（中身は data/rpgmod/tags/item/repairs_mythril_tools.json）
    public static final TagKey<Item> MYTHRIL_REPAIR_ITEMS =
            TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("rpgmod", "repairs_mythril_tools"));

    // ミスリルの素材性能（ダイヤとネザライトの間）
    public static final ToolMaterial MYTHRIL_MATERIAL = new ToolMaterial(
            BlockTags.INCORRECT_FOR_NETHERITE_TOOL,
            1650, 8.5f, 3.5f, 18,
            MYTHRIL_REPAIR_ITEMS);

    // ミスリル鉱石（深層岩層に生成される。生成設定は data 配下の worldgen JSON で定義）
    public static final RegistryObject<Block> MYTHRIL_ORE = BLOCKS.register("mythril_ore",
            () -> new Block(BlockBehaviour.Properties.of()
                    .setId(BLOCKS.key("mythril_ore"))
                    .mapColor(MapColor.STONE)
                    .strength(4.5f, 6.0f)
                    .sound(SoundType.STONE)
                    .requiresCorrectToolForDrops()));

    public static final RegistryObject<Item> MYTHRIL_ORE_ITEM = ITEMS.register("mythril_ore",
            () -> new BlockItem(MYTHRIL_ORE.get(), new Item.Properties().setId(ITEMS.key("mythril_ore"))));

    public static final RegistryObject<Item> MYTHRIL_INGOT = ITEMS.register("mythril_ingot",
            () -> new Item(new Item.Properties().setId(ITEMS.key("mythril_ingot"))));

    // ミスリルの剣（攻撃力は素材ボーナス＋武器側の上乗せ分）
    public static final RegistryObject<Item> MYTHRIL_SWORD = ITEMS.register("mythril_sword",
            () -> new Item(new Item.Properties()
                    .setId(ITEMS.key("mythril_sword"))
                    .sword(MYTHRIL_MATERIAL, 4.0f, -2.4f)));

    // フレイムワンド（マナを消費して火球を放つ魔法アイテム）
    public static final RegistryObject<Item> FLAME_WAND = ITEMS.register("flame_wand",
            () -> new FlameWandItem(new Item.Properties()
                    .setId(ITEMS.key("flame_wand"))
                    .stacksTo(1)
                    .durability(256)));

    // マナベリー（食べるとマナが回復する実）
    public static final RegistryObject<Item> MANA_BERRY = ITEMS.register("mana_berry",
            () -> new ManaBerryItem(new Item.Properties()
                    .setId(ITEMS.key("mana_berry"))
                    .food(new FoodProperties.Builder()
                            .nutrition(2)
                            .saturationModifier(0.4f)
                            .alwaysEdible()
                            .build())));

    public static final RegistryObject<CreativeModeTab> RPG_TAB = CREATIVE_MODE_TABS.register("rpg_tab",
            () -> CreativeModeTab.builder()
                    .withTabsBefore(CreativeModeTabs.COMBAT)
                    .icon(() -> MYTHRIL_SWORD.get().getDefaultInstance())
                    .title(net.minecraft.network.chat.Component.translatable("itemGroup.rpgmod"))
                    .displayItems((_, output) -> {
                        output.accept(MYTHRIL_ORE_ITEM.get());
                        output.accept(MYTHRIL_INGOT.get());
                        output.accept(MYTHRIL_SWORD.get());
                        output.accept(FLAME_WAND.get());
                        output.accept(MANA_BERRY.get());
                    })
                    .build());

    private ModContent() {
    }
}
