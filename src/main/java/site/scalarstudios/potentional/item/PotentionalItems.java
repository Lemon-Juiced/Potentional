package site.scalarstudios.potentional.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.food.Foods;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.component.TooltipDisplay;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import site.scalarstudios.potentional.Potentional;
import site.scalarstudios.potentional.bean.MagicBeanVariety;
import site.scalarstudios.potentional.block.PotentionalBlocks;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public class PotentionalItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Potentional.MODID);

    // Magic Beans (one per variety, each plants its matching pod)
    public static final Map<MagicBeanVariety, DeferredItem<MagicBeanItem>> MAGIC_BEANS;

    static {
        Map<MagicBeanVariety, DeferredItem<MagicBeanItem>> beans = new EnumMap<>(MagicBeanVariety.class);
        for (MagicBeanVariety variety : MagicBeanVariety.values()) {
            beans.put(variety, ITEMS.registerItem(variety.beanId(), properties -> new MagicBeanItem(PotentionalBlocks.pod(variety), properties.useItemDescriptionPrefix())));
        }
        MAGIC_BEANS = Collections.unmodifiableMap(beans);
    }

    // Beanalyzer
    public static final DeferredItem<BeanalyzerItem> BEANALYZER = ITEMS.registerItem("beanalyzer", BeanalyzerItem::new, () -> new Item.Properties().durability(64));

    // Potion Mixer
    public static final DeferredItem<BlockItem> POTION_MIXER = ITEMS.registerItem("potion_mixer", properties -> new BlockItem(PotentionalBlocks.POTION_MIXER.get(), properties.useBlockDescriptionPrefix()));

    // Breathalyzer
    public static final DeferredItem<BreathalyzerItem> BREATHALYZER = ITEMS.registerItem("breathalyzer", BreathalyzerItem::new, () -> new Item.Properties().durability(64));

    // Toxicity cures (the toxicity part is handled in ToxicityEvents)
    // Emerald Apple: a Golden Apple that also clears all toxicity
    public static final DeferredItem<Item> EMERALD_APPLE = ITEMS.registerItem("emerald_apple", Item::new, () -> new Item.Properties().rarity(Rarity.UNCOMMON).food(Foods.GOLDEN_APPLE, Consumables.GOLDEN_APPLE));
    // Copper Apple: removes 5% toxicity, always edible so it can be used to cure on a full stomach
    public static final DeferredItem<Item> COPPER_APPLE = ITEMS.registerItem("copper_apple", Item::new, () -> new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.3F).alwaysEdible().build()));

    // Suspicious Potato: a potato with a potion hidden inside (see SuspiciousPotatoRecipe). It carries the potion's
    // contents, which vanilla applies when it's eaten, and hides them from the tooltip so nobody knows what's inside.
    // For maximum trolling it borrows vanilla's own "Potato" name (in every language); only creative players see the
    // contents (PotentionalClient)
    public static final DeferredItem<Item> SUSPICIOUS_POTATO = ITEMS.registerItem("suspicious_potato", Item::new, () -> new Item.Properties()
            .food(Foods.POTATO)
            .overrideDescription("item.minecraft.potato")
            .component(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT.withHidden(DataComponents.POTION_CONTENTS, true)));

    /**
     * Gets the bean item for a bean variety
     *
     * @param variety the bean variety
     * @return the variety's Magic Bean item
     */
    public static MagicBeanItem bean(MagicBeanVariety variety) {
        return MAGIC_BEANS.get(variety).get();
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
