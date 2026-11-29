package site.scalarstudios.potentional.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import site.scalarstudios.potentional.Potentional;
import site.scalarstudios.potentional.bean.MagicBeanVariety;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public class PotentionalBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Potentional.MODID);

    // Magic Bean Pods (one per variety, placed by the matching Magic Bean item)
    public static final Map<MagicBeanVariety, DeferredBlock<MagicBeanPodBlock>> MAGIC_BEAN_PODS;

    static {
        Map<MagicBeanVariety, DeferredBlock<MagicBeanPodBlock>> pods = new EnumMap<>(MagicBeanVariety.class);
        for (MagicBeanVariety variety : MagicBeanVariety.values()) {
            pods.put(variety, BLOCKS.registerBlock(
                    variety.podId(),
                    properties -> new MagicBeanPodBlock(variety, properties),
                    () -> BlockBehaviour.Properties.of()
                            .mapColor(MapColor.PLANT)
                            .randomTicks()
                            .strength(0.2F, 3.0F)
                            .sound(SoundType.WOOD)
                            .noOcclusion()
                            .pushReaction(PushReaction.POPPED)
            ));
        }
        MAGIC_BEAN_PODS = Collections.unmodifiableMap(pods);
    }

    // Goop Trail (left behind by the Goop effect, no item)
    public static final DeferredBlock<GoopTrailBlock> GOOP_TRAIL = BLOCKS.registerBlock(
            "goop_trail",
            GoopTrailBlock::new,
            () -> BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GREEN)
                    .replaceable()
                    .noCollision()
                    .instabreak()
                    .noOcclusion()
                    .noLootTable()
                    .sound(SoundType.SLIME_BLOCK)
                    .pushReaction(PushReaction.POPPED)
    );

    // Potion Mixer (mixes two potions into two of a mixed potion, see PotionMixerBlockEntity)
    public static final DeferredBlock<PotionMixerBlock> POTION_MIXER = BLOCKS.registerBlock(
            "potion_mixer",
            PotionMixerBlock::new,
            () -> BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .requiresCorrectToolForDrops()
                    .strength(3.0F, 6.0F)
                    .sound(SoundType.COPPER)
    );

    /**
     * Gets the pod block for a bean variety
     *
     * @param variety the bean variety
     * @return the variety's pod block
     */
    public static MagicBeanPodBlock pod(MagicBeanVariety variety) {
        return MAGIC_BEAN_PODS.get(variety).get();
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
