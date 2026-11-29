package site.scalarstudios.potentional.bean;

import com.mojang.serialization.Codec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import site.scalarstudios.potentional.Potentional;

public class PotentionalAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, Potentional.MODID);

    // Per-player bean discoveries; survives death and only syncs to the player who owns it, so nobody can peek at others' notes
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<BeanKnowledge>> BEAN_KNOWLEDGE = ATTACHMENT_TYPES.register(
            "bean_knowledge",
            () -> AttachmentType.builder(() -> BeanKnowledge.EMPTY)
                    .serialize(BeanKnowledge.CODEC)
                    .copyOnDeath()
                    .sync((holder, player) -> holder == player, BeanKnowledge.STREAM_CODEC)
                    .build()
    );

    // Hidden Toxicity meter in points out of 20; saved with the player but not kept through death and never synced
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> TOXICITY = ATTACHMENT_TYPES.register(
            "toxicity",
            () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("toxicity"))
                    .build()
    );

    public static void register(IEventBus eventBus) {
        ATTACHMENT_TYPES.register(eventBus);
    }
}
