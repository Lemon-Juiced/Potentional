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
import site.scalarstudios.potentional.potion.PotentionalPotions;

import java.util.List;

public class PotentionalCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Potentional.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> POTENTIONAL_TAB = CREATIVE_MODE_TABS.register("potentional", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.potentional"))
            .icon(() -> new ItemStack(PotentionalItems.bean(MagicBeanVariety.LIGHT_PURPLE)))
            .build());

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> POTIONS_TAB = CREATIVE_MODE_TABS.register("potions", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.potentional.potions"))
            .icon(() -> PotionContents.createItemStack(Items.POTION, PotentionalPotions.SILLY.base()))
            .withTabsBefore(POTENTIONAL_TAB.getId())
            .build());

    // Potions first, then splash, lingering and tipped arrows (the same order vanilla uses), then Suspicious Potatoes
    private static final List<Item> POTION_CONTAINERS = List.of(Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION, Items.TIPPED_ARROW);

    public static void registerTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTab() == POTENTIONAL_TAB.get()) {
            event.accept(PotentionalItems.POTION_MIXER.get());
            event.accept(PotentionalItems.BEANALYZER.get());
            event.accept(PotentionalItems.BREATHALYZER.get());
            event.accept(PotentionalItems.EMERALD_APPLE.get());
            event.accept(PotentionalItems.COPPER_APPLE.get());
            for (MagicBeanVariety variety : MagicBeanVariety.values()) {
                event.accept(PotentionalItems.bean(variety));
            }
        } else if (event.getTab() == POTIONS_TAB.get()) {
            for (Item container : POTION_CONTAINERS) {
                for (PotentionalPotions.PotionSet set : PotentionalPotions.ALL) {
                    for (Holder<Potion> potion : set.all()) {
                        event.accept(PotionContents.createItemStack(container, potion));
                    }
                }
            }
            for (PotentionalPotions.PotionSet set : PotentionalPotions.ALL) {
                for (Holder<Potion> potion : set.all()) {
                    event.accept(PotionContents.createItemStack(PotentionalItems.SUSPICIOUS_POTATO.get(), potion));
                }
            }
        }
    }

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
