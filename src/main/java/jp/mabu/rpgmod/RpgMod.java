package jp.mabu.rpgmod;

import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

// RPG Mod のエントリポイント
// レベル・マナのRPGシステムと、新素材ミスリル一式を追加する
@Mod(RpgMod.MODID)
public final class RpgMod {
    public static final String MODID = "rpgmod";
    private static final Logger LOGGER = LogUtils.getLogger();

    public RpgMod(FMLJavaModLoadingContext context) {
        var modBusGroup = context.getModBusGroup();
        ModContent.BLOCKS.register(modBusGroup);
        ModContent.ITEMS.register(modBusGroup);
        ModContent.CREATIVE_MODE_TABS.register(modBusGroup);
        LOGGER.info("RPG Mod を読み込みました");
    }
}
