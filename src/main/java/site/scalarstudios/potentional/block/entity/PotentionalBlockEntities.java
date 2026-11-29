package site.scalarstudios.potentional.block.entity;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import site.scalarstudios.potentional.Potentional;
import site.scalarstudios.potentional.block.PotentionalBlocks;

import java.util.Set;

public class PotentionalBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Potentional.MODID);

    // Goop Trail (remembers who left it)
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GoopTrailBlockEntity>> GOOP_TRAIL = BLOCK_ENTITIES.register("goop_trail", () -> new BlockEntityType<>(GoopTrailBlockEntity::new, Set.of(PotentionalBlocks.GOOP_TRAIL.get())));

    // Potion Mixer (holds the potions being mixed)
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PotionMixerBlockEntity>> POTION_MIXER = BLOCK_ENTITIES.register("potion_mixer", () -> new BlockEntityType<>(PotionMixerBlockEntity::new, Set.of(PotentionalBlocks.POTION_MIXER.get())));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
