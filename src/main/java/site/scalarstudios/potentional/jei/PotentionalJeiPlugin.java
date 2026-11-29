package site.scalarstudios.potentional.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import site.scalarstudios.potentional.Potentional;
import site.scalarstudios.potentional.block.PotentionalBlocks;
import site.scalarstudios.potentional.block.entity.PotionMixerBlockEntity;
import site.scalarstudios.potentional.client.PotionMixerScreen;
import site.scalarstudios.potentional.menu.PotentionalMenuTypes;
import site.scalarstudios.potentional.menu.PotionMixerMenu;
import site.scalarstudios.potentional.potion.PotentionalPotions;
import site.scalarstudios.potentional.potion.PotionMixing;

import java.util.ArrayList;
import java.util.List;

/**
 * Potentional's JEI support: the Potion Mixer page.
 * Bean brewing stays out of JEI on purpose, since which bean makes which potion is a per-world secret.
 */
@JeiPlugin
public class PotentionalJeiPlugin implements IModPlugin {
    private static final Identifier UID = Identifier.fromNamespaceAndPath(Potentional.MODID, "jei_plugin");

    @Override
    public Identifier getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new PotionMixingCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        // Every possible mix can't be listed, so show each Potentional potion mixed with the next one
        List<PotionMixingCategory.MixExample> examples = new ArrayList<>();
        List<PotentionalPotions.PotionSet> sets = PotentionalPotions.ALL;
        for (int i = 0; i < sets.size(); i++) {
            ItemStack first = PotionContents.createItemStack(Items.POTION, sets.get(i).base());
            ItemStack second = PotionContents.createItemStack(Items.POTION, sets.get((i + 1) % sets.size()).base());
            PotionMixing.mix(first, second).ifPresent(result -> examples.add(new PotionMixingCategory.MixExample(first, second, result)));
        }
        registration.addRecipes(PotionMixingCategory.TYPE, examples);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(PotionMixingCategory.TYPE, PotentionalBlocks.POTION_MIXER.get());
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addRecipeClickArea(PotionMixerScreen.class, PotionMixerScreen.ARROW_X, PotionMixerScreen.ARROW_Y,
                PotionMixerScreen.ARROW_WIDTH, PotionMixerScreen.ARROW_HEIGHT, PotionMixingCategory.TYPE);
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        registration.addRecipeTransferHandler(PotionMixerMenu.class, PotentionalMenuTypes.POTION_MIXER.get(), PotionMixingCategory.TYPE,
                PotionMixerBlockEntity.FIRST_INPUT, 2, PotionMixerBlockEntity.SLOT_COUNT, 36);
    }
}
