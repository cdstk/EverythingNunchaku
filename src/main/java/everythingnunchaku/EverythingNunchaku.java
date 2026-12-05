package everythingnunchaku;

import everythingnunchaku.compat.ModLoadedUtil;
import everythingnunchaku.compat.client.RLCombatHandler;
import everythingnunchaku.compat.client.RLCombatOldHandler;
import everythingnunchaku.handlers.AimTracker;
import everythingnunchaku.handlers.ForgeConfigHandler;
import everythingnunchaku.handlers.ForgeConfigProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.Instance;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(
        modid = EverythingNunchaku.MODID,
        version = EverythingNunchaku.VERSION,
        name = EverythingNunchaku.NAME,
        dependencies =
                "required-after:fermiumbooter@[1.5.2,);" +
                "required-after:mujmajnkraftsbettersurvival",
        clientSideOnly = true
)
public class EverythingNunchaku {
    public static final String MODID = "everythingnunchaku";
    public static final String VERSION = "1.0.3.1";
    public static final String NAME = "Everything Nunchaku";
    public static final Logger LOGGER = LogManager.getLogger();
    public static boolean completedLoading = false;

	@Instance(MODID)
	public static EverythingNunchaku instance;


    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        if(ForgeConfigHandler.mixin.vanillaNoBlockClick) MinecraftForge.EVENT_BUS.register(AimTracker.class);

        if(ModLoadedUtil.rlCombat.isLoaded()) {
            if(ModLoadedUtil.versionInRange(ModLoadedUtil.rlCombat, ModLoadedUtil.RLCOMBAT_VERSION)) {
                MinecraftForge.EVENT_BUS.register(RLCombatHandler.class);
            }
            else {
                MinecraftForge.EVENT_BUS.register(RLCombatOldHandler.class);
            }
        }
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        ForgeConfigProvider.init();
        completedLoading = true;
    }

    public static EntityPlayer getSinglePlayerEntity() {
        return Minecraft.getMinecraft().player;
    }

    public static boolean iskeyBindAttackKeyDown() {
        return Minecraft.getMinecraft().gameSettings.keyBindAttack.isKeyDown();
    }

    public static boolean iskeyBindUseItemKeyDown() {
        return Minecraft.getMinecraft().gameSettings.keyBindUseItem.isKeyDown();
    }
}