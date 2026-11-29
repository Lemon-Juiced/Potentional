package site.scalarstudios.potentional.jei;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import site.scalarstudios.potentional.Potentional;
import site.scalarstudios.potentional.block.PotentionalBlocks;
import site.scalarstudios.potentional.block.entity.PotionMixerBlockEntity;
import site.scalarstudios.potentional.client.PotionMixerScreen;

/**
 * The JEI page for the Potion Mixer, drawn from textures/gui/potion_mixer_jei.png with the arrow filling up from
 * the main GUI texture. Mixes can't all be listed, so it shows worked examples.
 */
public class PotionMixingCategory implements IRecipeCategory<PotionMixingCategory.MixExample> {
    public static final IRecipeType<MixExample> TYPE = IRecipeType.create(Identifier.fromNamespaceAndPath(Potentional.MODID, "potion_mixing"), MixExample.class);

    private static final Identifier JEI_TEXTURE = Identifier.fromNamespaceAndPath(Potentional.MODID, "textures/gui/potion_mixer_jei.png");
    private static final int WIDTH = 148;
    private static final int HEIGHT = 39;
    private static final int ARROW_X = 65;
    private static final int ARROW_Y = 10;

    private final IDrawable background;
    private final IDrawable arrow;
    private final IDrawable icon;

    public PotionMixingCategory(IGuiHelper guiHelper) {
        this.background = guiHelper.createDrawable(JEI_TEXTURE, 0, 0, WIDTH, HEIGHT);
        IDrawableStatic arrowFill = guiHelper.createDrawable(PotionMixerScreen.TEXTURE, PotionMixerScreen.ARROW_U, PotionMixerScreen.ARROW_V,
                PotionMixerScreen.ARROW_WIDTH, PotionMixerScreen.ARROW_HEIGHT);
        this.arrow = guiHelper.createAnimatedDrawable(arrowFill, PotionMixerBlockEntity.MIX_TIME, IDrawableAnimated.StartDirection.LEFT, false);
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(PotentionalBlocks.POTION_MIXER.get()));
    }

    @Override
    public IRecipeType<MixExample> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.potentional.potion_mixing");
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public IDrawable getIcon() {
        return this.icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, MixExample recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 23, 10).add(recipe.first());
        builder.addSlot(RecipeIngredientRole.INPUT, 41, 10).add(recipe.second());
        builder.addSlot(RecipeIngredientRole.OUTPUT, 104, 10).add(recipe.result());
        builder.addSlot(RecipeIngredientRole.OUTPUT, 122, 10).add(recipe.result());
    }

    @Override
    public void draw(MixExample recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor graphics, double mouseX, double mouseY) {
        this.background.draw(graphics);
        this.arrow.draw(graphics, ARROW_X, ARROW_Y);
    }

    /**
     * One example mix to show in JEI
     *
     * @param first the first potion
     * @param second the second potion
     * @param result what they mix into (two of these come out)
     */
    public record MixExample(ItemStack first, ItemStack second, ItemStack result) {}
}
