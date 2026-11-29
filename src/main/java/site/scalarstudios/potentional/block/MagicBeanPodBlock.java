package site.scalarstudios.potentional.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import site.scalarstudios.potentional.PotentionalTags;
import site.scalarstudios.potentional.bean.MagicBeanVariety;

/**
 * A Magic Bean pod. Grows like cocoa (3 stages), but on anything in the potentional:supports_magic_beans tag (logs).
 */
public class MagicBeanPodBlock extends CocoaBlock {
    private final MagicBeanVariety variety;

    public MagicBeanPodBlock(MagicBeanVariety variety, BlockBehaviour.Properties properties) {
        super(properties);
        this.variety = variety;
    }

    /**
     * Gets the bean variety growing in this pod
     *
     * @return the bean variety
     */
    public MagicBeanVariety getVariety() {
        return this.variety;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        BlockPos supportPos = pos.relative(facing);
        BlockState support = level.getBlockState(supportPos);
        // Neo: let the support block decide whether it can sustain this plant
        var soilDecision = support.canSustainPlant(level, supportPos, facing.getOpposite(), state);
        if (!soilDecision.isDefault()) {
            return soilDecision.isTrue();
        }
        return support.is(PotentionalTags.SUPPORTS_MAGIC_BEANS);
    }
}
