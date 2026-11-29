package site.scalarstudios.potentional.item;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import site.scalarstudios.potentional.Potentional;
import site.scalarstudios.potentional.bean.MagicBeanVariety;

import java.util.List;

public class PotentionalCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Potentional.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> POTENTIONAL_TAB = CREATIVE_MODE_TABS.register("potentional", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.potentional"))
            .icon(() -> new ItemStack(PotentionalItems.bean(MagicBeanVariety.LIGHT_PURPLE)))
            .build());

    public static void registerTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTab() == POTENTIONAL_TAB.get()) {
            event.accept(PotentionalItems.BEANALYZER.get());
            for (MagicBeanVariety variety : MagicBeanVariety.values()) {
                event.accept(PotentionalItems.bean(variety));
            }
        }
    }

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
