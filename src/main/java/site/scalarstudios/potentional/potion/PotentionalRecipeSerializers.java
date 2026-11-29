package site.scalarstudios.potentional.potion;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.BrewingRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import site.scalarstudios.potentional.Potentional;

public class PotentionalRecipeSerializers {
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, Potentional.MODID);

    // Awkward Potion + Magic Bean, using this world's secret bean effects
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<BrewingRecipe>> BEAN_BREWING = RECIPE_SERIALIZERS.register("bean_brewing", () -> BeanBrewingRecipe.SERIALIZER);

    // Potion + Potato = Suspicious Potato
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SuspiciousPotatoRecipe>> SUSPICIOUS_POTATO = RECIPE_SERIALIZERS.register("suspicious_potato", () -> SuspiciousPotatoRecipe.SERIALIZER);

    public static void register(IEventBus eventBus) {
        RECIPE_SERIALIZERS.register(eventBus);
    }
}
