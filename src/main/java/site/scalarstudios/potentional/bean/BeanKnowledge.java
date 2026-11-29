package site.scalarstudios.potentional.bean;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import site.scalarstudios.potentional.Potentional;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiPredicate;

/**
 * What a single player has discovered with a Beanalyzer: bean variety to effect id (INERT for beans with no effect).
 * Stored as a player attachment and synced only to its owner, so tooltips can show it client side.
 */
public record BeanKnowledge(Map<MagicBeanVariety, Identifier> discovered) {
    public static final Identifier INERT = Identifier.fromNamespaceAndPath(Potentional.MODID, "inert");
    public static final BeanKnowledge EMPTY = new BeanKnowledge(Map.of());

    public static final MapCodec<BeanKnowledge> CODEC = Codec.unboundedMap(MagicBeanVariety.CODEC, Identifier.CODEC)
            .fieldOf("discovered")
            .xmap(BeanKnowledge::new, BeanKnowledge::discovered);
    public static final StreamCodec<ByteBuf, BeanKnowledge> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC.codec());

    public BeanKnowledge {
        discovered = Map.copyOf(discovered);
    }

    /**
     * Gets what the player has discovered about a bean variety
     *
     * @param variety the bean variety
     * @return the discovered effect id (or INERT), or empty if the bean hasn't been analyzed
     */
    public Optional<Identifier> get(MagicBeanVariety variety) {
        return Optional.ofNullable(this.discovered.get(variety));
    }

    /**
     * Returns a copy with a discovery added or replaced
     *
     * @param variety the bean variety that was analyzed
     * @param effect the effect id it carries, or INERT
     * @return the updated knowledge
     */
    public BeanKnowledge with(MagicBeanVariety variety, Identifier effect) {
        Map<MagicBeanVariety, Identifier> copy = new EnumMap<>(MagicBeanVariety.class);
        copy.putAll(this.discovered);
        copy.put(variety, effect);
        return new BeanKnowledge(copy);
    }

    /**
     * Returns a copy keeping only the entries the predicate accepts
     *
     * @param keep tests each bean variety and its discovered effect id
     * @return the filtered knowledge
     */
    public BeanKnowledge retain(BiPredicate<MagicBeanVariety, Identifier> keep) {
        Map<MagicBeanVariety, Identifier> copy = new EnumMap<>(MagicBeanVariety.class);
        this.discovered.forEach((variety, effect) -> {
            if (keep.test(variety, effect)) {
                copy.put(variety, effect);
            }
        });
        return new BeanKnowledge(copy);
    }
}
