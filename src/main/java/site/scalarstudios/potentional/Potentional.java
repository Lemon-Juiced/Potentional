package site.scalarstudios.potentional;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import site.scalarstudios.potentional.bean.BeanEffectAssignments;
import site.scalarstudios.potentional.bean.BeanKnowledge;
import site.scalarstudios.potentional.bean.PotentionalAttachments;
import site.scalarstudios.potentional.block.PotentionalBlocks;
import site.scalarstudios.potentional.block.entity.PotentionalBlockEntities;
import site.scalarstudios.potentional.effect.PotentionalEffects;
import site.scalarstudios.potentional.item.PotentionalCreativeTabs;
import site.scalarstudios.potentional.item.PotentionalItems;
import site.scalarstudios.potentional.menu.PotentionalMenuTypes;
import site.scalarstudios.potentional.potion.PotentionalPotions;
import site.scalarstudios.potentional.potion.PotentionalRecipeSerializers;
import site.scalarstudios.potentional.worldgen.PotentionalFeatures;

@Mod(Potentional.MODID)
public class Potentional {
    public static final String MODID = "potentional";

    public Potentional(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);

        // Register Blocks, Block Entities, Items, Effects, Potions, Recipes, Menus, Attachments and Worldgen
        PotentionalBlocks.register(modEventBus);
        PotentionalBlockEntities.register(modEventBus);
        PotentionalItems.register(modEventBus);
        PotentionalEffects.register(modEventBus);
        PotentionalPotions.register(modEventBus);
        PotentionalRecipeSerializers.register(modEventBus);
        PotentionalMenuTypes.register(modEventBus);
        PotentionalAttachments.register(modEventBus);
        PotentionalFeatures.register(modEventBus);

        // Register Creative Tabs
        PotentionalCreativeTabs.register(modEventBus);
        modEventBus.addListener(PotentionalCreativeTabs::registerTabs);

        NeoForge.EVENT_BUS.register(this);
    }

    private void commonSetup(FMLCommonSetupEvent event) {}

    @SubscribeEvent
    public void onServerStarted(ServerStartedEvent event) {
        // Roll this world's secret bean effects up front (and pick up any newly added effects)
        BeanEffectAssignments.get(event.getServer());
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        // Forget discoveries that no longer match this world's assignments (e.g. a new effect went to a bean that was inert)
        BeanEffectAssignments assignments = BeanEffectAssignments.get(player.level().getServer());
        BeanKnowledge knowledge = player.getData(PotentionalAttachments.BEAN_KNOWLEDGE);
        BeanKnowledge current = knowledge.retain((variety, effect) -> assignments.getEffectId(variety).equals(effect));
        if (!current.equals(knowledge)) {
            player.setData(PotentionalAttachments.BEAN_KNOWLEDGE, current);
        }
    }
}
