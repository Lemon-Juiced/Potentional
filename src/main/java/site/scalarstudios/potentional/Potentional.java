package site.scalarstudios.potentional;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import site.scalarstudios.potentional.block.PotentionalBlocks;
import site.scalarstudios.potentional.effect.PotentionalEffects;
import site.scalarstudios.potentional.item.PotentionalCreativeTabs;
import site.scalarstudios.potentional.item.PotentionalItems;
import site.scalarstudios.potentional.worldgen.PotentionalFeatures;

@Mod(Potentional.MODID)
public class Potentional {
    public static final String MODID = "potentional";

    public Potentional(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);

        // Register Blocks, Items, Effects and Worldgen
        PotentionalBlocks.register(modEventBus);
        PotentionalItems.register(modEventBus);
        PotentionalEffects.register(modEventBus);
        PotentionalFeatures.register(modEventBus);

        // Register Creative Tabs
        PotentionalCreativeTabs.register(modEventBus);
        modEventBus.addListener(PotentionalCreativeTabs::registerTabs);

        NeoForge.EVENT_BUS.register(this);
    }

    private void commonSetup(FMLCommonSetupEvent event) {}

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {}
}
