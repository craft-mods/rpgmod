package jp.mabu.rpgmod;

import com.mojang.logging.LogUtils;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

// RPG Mod のエントリポイント
// レベル・マナのRPGシステムと、新素材ミスリル一式を追加する
// Forge 66 のイベントはイベントごとの BUS を持つため、ここでまとめて登録する
@Mod(RpgMod.MODID)
public final class RpgMod {
    public static final String MODID = "rpgmod";
    private static final Logger LOGGER = LogUtils.getLogger();

    public RpgMod(FMLJavaModLoadingContext context) {
        var modBusGroup = context.getModBusGroup();
        ModContent.BLOCKS.register(modBusGroup);
        ModContent.ITEMS.register(modBusGroup);
        ModContent.CREATIVE_MODE_TABS.register(modBusGroup);

        LivingDeathEvent.BUS.addListener(RpgEvents::onLivingDeath);
        TickEvent.PlayerTickEvent.Post.BUS.addListener(RpgEvents::onPlayerTick);
        PlayerEvent.PlayerLoggedInEvent.BUS.addListener(RpgEvents::onPlayerLoggedIn);
        PlayerEvent.Clone.BUS.addListener(RpgEvents::onPlayerClone);
        RegisterCommandsEvent.BUS.addListener(RpgCommands::onRegisterCommands);

        LOGGER.info("RPG Mod を読み込みました");
    }
}
