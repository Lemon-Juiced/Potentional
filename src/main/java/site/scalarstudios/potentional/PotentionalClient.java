package site.scalarstudios.potentional;

import com.google.common.reflect.TypeToken;
import net.minecraft.ChatFormatting;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import site.scalarstudios.potentional.bean.BeanKnowledge;
import site.scalarstudios.potentional.bean.MagicBeanVariety;
import site.scalarstudios.potentional.block.PotentionalBlocks;
import site.scalarstudios.potentional.item.MagicBeanItem;
import site.scalarstudios.potentional.item.PotentionalItems;

import java.util.List;

@Mod(value = Potentional.MODID, dist = Dist.CLIENT)

@EventBusSubscriber(modid = Potentional.MODID, value = Dist.CLIENT)
public class PotentionalClient {
    // Tint for the pod's stem, which shouldn't take on the bean's color
    private static final int POD_STEM_TINT = 0xFF5D8A2E;

    public PotentionalClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {}

    @SubscribeEvent
    static void onRegisterBlockTints(RegisterColorHandlersEvent.BlockTintSources event) {
        // Pod models: tintindex 0 = the bean, tintindex 1 = the stem
        for (MagicBeanVariety variety : MagicBeanVariety.values()) {
            event.register(
                    List.of(BlockTintSources.constant(0xFF000000 | variety.tintColor()), BlockTintSources.constant(POD_STEM_TINT)),
                    PotentionalBlocks.pod(variety)
            );
        }
    }
}
