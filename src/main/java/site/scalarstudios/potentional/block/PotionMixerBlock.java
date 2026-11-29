package site.scalarstudios.potentional.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;
import site.scalarstudios.potentional.block.entity.PotentionalBlockEntities;
import site.scalarstudios.potentional.block.entity.PotionMixerBlockEntity;

/**
 * The Potion Mixer block. Opens its menu when used; the mixing happens in PotionMixerBlockEntity.
 * Its contents drop when it's broken.
 */
public class PotionMixerBlock extends BaseEntityBlock {
    public PotionMixerBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PotionMixerBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level instanceof ServerLevel ? createTickerHelper(type, PotentionalBlockEntities.POTION_MIXER.get(), PotionMixerBlockEntity::serverTick) : null;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof PotionMixerBlockEntity mixer) {
            player.openMenu(mixer);
        }
        return InteractionResult.SUCCESS;
    }
}
