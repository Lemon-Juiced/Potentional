package site.scalarstudios.potentional.potion;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.BrewingInput;
import net.minecraft.world.item.crafting.BrewingRecipe;
import net.minecraft.world.item.crafting.PotionIngredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import site.scalarstudios.potentional.bean.BeanEffectAssignments;
import site.scalarstudios.potentional.item.MagicBeanItem;

import java.util.Optional;

/**
 * Brews a Magic Bean into whichever potion its effect is in this world.
 *
 * A normal brewing recipe has a fixed output, but bean effects are a per-world secret, so this recipe looks up
 * BeanEffectAssignments when it brews. Inert beans don't brew. The output in the recipe file is only a placeholder.
 */
public class BeanBrewingRecipe extends BrewingRecipe {
    public static final MapCodec<BrewingRecipe> MAP_CODEC = BrewingRecipe.MAP_CODEC.xmap(BeanBrewingRecipe::of, recipe -> recipe);
    public static final StreamCodec<RegistryFriendlyByteBuf, BrewingRecipe> STREAM_CODEC = BrewingRecipe.STREAM_CODEC.map(BeanBrewingRecipe::of, recipe -> recipe);
    public static final RecipeSerializer<BrewingRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    public BeanBrewingRecipe(PotionIngredient input, PotionIngredient reagent, ItemStackTemplate output) {
        super(input, reagent, output);
    }

    /**
     * Turns a decoded plain brewing recipe into a bean brewing recipe
     *
     * @param recipe the decoded recipe
     * @return a bean brewing recipe with the same input, reagent and placeholder output
     */
    private static BrewingRecipe of(BrewingRecipe recipe) {
        return new BeanBrewingRecipe(recipe.getInput(), recipe.getReagent(), recipe.getOutput());
    }

    @Override
    public boolean matches(BrewingInput input, Level level) {
        return this.matches(input) && resultPotion(input, level.getServer()).isPresent();
    }

    @Override
    public ItemStack assemble(BrewingInput input) {
        return resultPotion(input, ServerLifecycleHooks.getCurrentServer())
                .map(potion -> PotionContents.createItemStack(input.input().getItem(), potion))
                .orElseGet(() -> input.input().copy());
    }

    @Override
    public RecipeSerializer<BrewingRecipe> getSerializer() {
        return SERIALIZER;
    }

    /**
     * Works out which potion the bean in the brewing stand makes in this world
     *
     * @param input the brewing stand's potion and reagent
     * @param server the running server
     * @return the potion to brew, or empty if the reagent isn't a bean or the bean is inert
     */
    private static Optional<Holder<Potion>> resultPotion(BrewingInput input, MinecraftServer server) {
        if (server == null || !(input.reagent().getItem() instanceof MagicBeanItem bean)) {
            return Optional.empty();
        }
        return BeanEffectAssignments.get(server).getEffect(bean.getVariety()).flatMap(PotentionalPotions::baseFor);
    }
}
