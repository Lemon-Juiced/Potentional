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
import site.scalarstudios.potentional.bean.PotentionalAttachments;
import site.scalarstudios.potentional.block.PotentionalBlocks;
import site.scalarstudios.potentional.client.PotionMixerScreen;
import site.scalarstudios.potentional.item.MagicBeanItem;
import site.scalarstudios.potentional.item.PotentionalItems;
import site.scalarstudios.potentional.menu.PotentionalMenuTypes;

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

    /**
     * Connects the Potion Mixer's menu to its screen
     *
     * @param event the menu screen registration event
     */
    @SubscribeEvent
    static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(PotentionalMenuTypes.POTION_MIXER.get(), PotionMixerScreen::new);
    }

    /**
     * Topsy Turvy II: draws flagged entities upside down, the same way a mob named "Dinnerbone" is
     *
     * @param event the render state modifier registration event
     */
    @SubscribeEvent
    static void onRegisterRenderStateModifiers(RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier(new TypeToken<LivingEntityRenderer<LivingEntity, LivingEntityRenderState, ?>>() {}, (entity, state) -> {
            if (entity.hasData(PotentionalAttachments.UPSIDE_DOWN) && entity.getData(PotentionalAttachments.UPSIDE_DOWN)) {
                state.isUpsideDown = true;
            }
        });
    }

    /**
     * Adds Potentional's tooltip lines: what you've learned about a Magic Bean, and (for creative players only)
     * what's hidden inside a Suspicious Potato
     *
     * @param event the tooltip event
     */
    @SubscribeEvent
    static void onItemTooltip(ItemTooltipEvent event) {
        Player player = event.getEntity();
        if (player == null) {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (stack.getItem() instanceof MagicBeanItem bean) {
            event.getToolTip().add(1, beanLine(player, bean));
        } else if (stack.is(PotentionalItems.SUSPICIOUS_POTATO.get()) && player.isCreative()) {
            PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
            if (contents != null) {
                event.getToolTip().add(Component.translatable("tooltip.potentional.suspicious_potato.hidden").withStyle(ChatFormatting.GRAY));
                contents.addToTooltip(event.getContext(), event.getToolTip()::add, event.getFlags(), stack);
            }
        }
    }

    /**
     * Builds the tooltip line for a Magic Bean from what the player has discovered with a Beanalyzer
     *
     * @param player the player looking at the tooltip
     * @param bean the bean item
     * @return the bean's effect, inert, or unknown line
     */
    private static Component beanLine(Player player, MagicBeanItem bean) {
        BeanKnowledge knowledge = player.getData(PotentionalAttachments.BEAN_KNOWLEDGE);
        return knowledge.get(bean.getVariety())
                .map(effectId -> {
                    if (effectId.equals(BeanKnowledge.INERT)) {
                        return (Component) Component.translatable("tooltip.potentional.magic_bean.inert").withStyle(ChatFormatting.DARK_GRAY);
                    }
                    MobEffect effect = BuiltInRegistries.MOB_EFFECT.getValue(effectId);
                    Component effectName = effect != null ? effect.getDisplayName() : Component.literal(effectId.toString());
                    return Component.translatable("tooltip.potentional.magic_bean.effect", effectName).withStyle(ChatFormatting.LIGHT_PURPLE);
                })
                .orElseGet(() -> Component.translatable("tooltip.potentional.magic_bean.unknown").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
    }
}
