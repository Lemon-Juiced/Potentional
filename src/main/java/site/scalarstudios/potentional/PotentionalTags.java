package site.scalarstudios.potentional;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.level.block.Block;

public class PotentionalTags {
    /**
     * Blocks Magic Bean pods can grow on (logs by default)
     */
    public static final TagKey<Block> SUPPORTS_MAGIC_BEANS = TagKey.create(Registries.BLOCK, id("supports_magic_beans"));

    /**
     * The pool of effects that get secretly assigned to bean varieties in each world
     */
    public static final TagKey<MobEffect> BEAN_EFFECTS = TagKey.create(Registries.MOB_EFFECT, id("bean_effects"));

    /**
     * Creates an identifier in the Potentional namespace
     *
     * @param path the identifier path
     * @return the identifier potentional:path
     */
    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Potentional.MODID, path);
    }
}
