package site.scalarstudios.potentional.potion;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import site.scalarstudios.potentional.item.PotentionalItems;

/**
 * Hides a potion inside a potato: any drinkable potion with effects plus a potato makes a Suspicious Potato that
 * carries every effect from the potion (multi-effect potions included). The glass bottle is given back.
 */
public class SuspiciousPotatoRecipe extends CustomRecipe {
    public static final SuspiciousPotatoRecipe INSTANCE = new SuspiciousPotatoRecipe();
    public static final MapCodec<SuspiciousPotatoRecipe> MAP_CODEC = MapCodec.unit(INSTANCE);
    public static final StreamCodec<RegistryFriendlyByteBuf, SuspiciousPotatoRecipe> STREAM_CODEC = StreamCodec.unit(INSTANCE);
    public static final RecipeSerializer<SuspiciousPotatoRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return input.ingredientCount() == 2 && findPotion(input) != null && findPotato(input) != null;
    }

    public ItemStack assemble(CraftingInput input) {
        ItemStack potion = findPotion(input);
        if (potion == null) {
            return ItemStack.EMPTY;
        }
        ItemStack potato = new ItemStack(PotentionalItems.SUSPICIOUS_POTATO.get());
        potato.set(DataComponents.POTION_CONTENTS, potion.get(DataComponents.POTION_CONTENTS));
        return potato;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        // Hand back the empty bottle, like drinking it would
        NonNullList<ItemStack> remaining = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        for (int slot = 0; slot < input.size(); slot++) {
            if (input.getItem(slot).is(Items.POTION)) {
                remaining.set(slot, new ItemStack(Items.GLASS_BOTTLE));
            }
        }
        return remaining;
    }

    @Override
    public RecipeSerializer<SuspiciousPotatoRecipe> getSerializer() {
        return SERIALIZER;
    }

    /**
     * Finds the potion in the crafting grid
     *
     * @param input the crafting grid
     * @return the drinkable potion with at least one effect, or null if there isn't one
     */
    private static ItemStack findPotion(CraftingInput input) {
        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack stack = input.getItem(slot);
            PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
            if (stack.is(Items.POTION) && contents != null && contents.hasEffects()) {
                return stack;
            }
        }
        return null;
    }

    /**
     * Finds the plain potato in the crafting grid
     *
     * @param input the crafting grid
     * @return the potato, or null if there isn't one
     */
    private static ItemStack findPotato(CraftingInput input) {
        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack stack = input.getItem(slot);
            if (stack.is(Items.POTATO)) {
                return stack;
            }
        }
        return null;
    }
}
