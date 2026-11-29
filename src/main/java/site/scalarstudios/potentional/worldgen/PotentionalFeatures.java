package site.scalarstudios.potentional.worldgen;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import site.scalarstudios.potentional.Potentional;

public class PotentionalFeatures {
    public static final DeferredRegister<MapCodec<? extends Feature>> FEATURE_TYPES = DeferredRegister.create(Registries.FEATURE_TYPE, Potentional.MODID);

    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<BeanPodFeature>> BEAN_PODS = FEATURE_TYPES.register("bean_pods", () -> BeanPodFeature.CODEC);

    public static void register(IEventBus eventBus) {
        FEATURE_TYPES.register(eventBus);
    }
}
