package site.scalarstudios.potentional.bean;

import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import site.scalarstudios.potentional.Potentional;
import site.scalarstudios.potentional.PotentionalTags;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * The secret, per-world mapping of bean varieties to potion effects.
 *
 * The effect pool is the potentional:bean_effects mob effect tag. Each effect goes to at most one bean variety,
 * picked at random the first time it is needed and then saved with the world, so it never changes under the players.
 * Varieties without an effect are inert. When effects are added to the tag later, they go to inert varieties;
 * effects removed from the tag free their variety up again.
 */
public class BeanEffectAssignments extends SavedData {
    private static final Codec<BeanEffectAssignments> CODEC = Codec.unboundedMap(MagicBeanVariety.CODEC, Identifier.CODEC)
            .fieldOf("assignments")
            .codec()
            .xmap(BeanEffectAssignments::new, data -> data.assignments);

    public static final SavedDataType<BeanEffectAssignments> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(Potentional.MODID, "bean_effect_assignments"),
            BeanEffectAssignments::new,
            CODEC
    );

    private final Map<MagicBeanVariety, Identifier> assignments = new EnumMap<>(MagicBeanVariety.class);

    public BeanEffectAssignments() {}

    private BeanEffectAssignments(Map<MagicBeanVariety, Identifier> assignments) {
        this.assignments.putAll(assignments);
    }

    /**
     * Gets the world's assignments, filling in any effects that were added to the pool since they were last checked
     *
     * @param server the running server
     * @return the world's bean effect assignments
     */
    public static BeanEffectAssignments get(MinecraftServer server) {
        BeanEffectAssignments data = server.getDataStorage().computeIfAbsent(TYPE);
        data.refresh(server.overworld().getRandom());
        return data;
    }

    /**
     * Gets the effect a bean variety carries in this world
     *
     * @param variety the bean variety
     * @return the effect, or empty if the bean is inert
     */
    public Optional<Holder<MobEffect>> getEffect(MagicBeanVariety variety) {
        Identifier id = this.assignments.get(variety);
        return id == null ? Optional.empty() : BuiltInRegistries.MOB_EFFECT.get(id).map(holder -> holder);
    }

    /**
     * Gets the id of the effect a bean variety carries in this world
     *
     * @param variety the bean variety
     * @return the effect id, or BeanKnowledge.INERT if the bean is inert
     */
    public Identifier getEffectId(MagicBeanVariety variety) {
        return this.assignments.getOrDefault(variety, BeanKnowledge.INERT);
    }

    /**
     * Drops effects that left the pool and assigns any unassigned effects to inert varieties
     *
     * @param random the random source used to shuffle new assignments
     */
    private void refresh(RandomSource random) {
        List<Identifier> pool = new ArrayList<>();
        for (Holder<MobEffect> effect : BuiltInRegistries.MOB_EFFECT.getTagOrEmpty(PotentionalTags.BEAN_EFFECTS)) {
            effect.unwrapKey().ifPresent(key -> pool.add(key.identifier()));
        }

        // Drop effects that are no longer in the pool (tag edited or effect's mod removed)
        boolean changed = this.assignments.values().removeIf(id -> !pool.contains(id));

        Set<Identifier> taken = new HashSet<>(this.assignments.values());
        List<Identifier> freeEffects = new ArrayList<>(pool.stream().filter(id -> !taken.contains(id)).toList());
        List<MagicBeanVariety> freeVarieties = new ArrayList<>();
        for (MagicBeanVariety variety : MagicBeanVariety.values()) {
            if (!this.assignments.containsKey(variety)) {
                freeVarieties.add(variety);
            }
        }

        if (!freeEffects.isEmpty() && !freeVarieties.isEmpty()) {
            // Sort first so the result only depends on the random, not on tag iteration order
            freeEffects.sort(null);
            Util.shuffle(freeEffects, random);
            Util.shuffle(freeVarieties, random);
            int count = Math.min(freeEffects.size(), freeVarieties.size());
            for (int i = 0; i < count; i++) {
                this.assignments.put(freeVarieties.get(i), freeEffects.get(i));
            }
            changed = true;
        }

        if (changed) {
            this.setDirty();
        }
    }
}
