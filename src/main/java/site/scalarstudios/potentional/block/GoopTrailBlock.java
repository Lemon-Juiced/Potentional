package site.scalarstudios.potentional.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;
import site.scalarstudios.potentional.block.entity.GoopTrailBlockEntity;
import site.scalarstudios.potentional.effect.PotentionalEffects;

/**
 * The slime trail left behind by anything with the Goop effect.
 *
 * Works like frosted ice: it ages a step at a time on a timer and disappears after its last step.
 * It sits flat on top of a solid block, has no collision and can be replaced by anything.
 *
 * Goop is infectious: a player who touches someone else's goop gets the Goop effect too. Each piece of trail
 * remembers who left it (see GoopTrailBlockEntity), so nobody can goop themselves.
 */
public class GoopTrailBlock extends Block implements EntityBlock {
    public static final int MAX_AGE = 3;
    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
    private static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0);
    private static final int MIN_AGE_TICKS = 25;
    private static final int MAX_AGE_TICKS = 45;
    // How long Goop lasts when you catch it from someone's trail (30 seconds)
    private static final int INFECTION_TICKS = 600;
    private static final int GOOP_COLOR = 0x84CC16;

    public GoopTrailBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
    }

    /**
     * Checks whether a fresh goop trail can be put at a position: only into empty air, on top of a solid face,
     * so it never replaces grass, carpets or anything else
     *
     * @param level the level
     * @param pos the position to check
     * @return whether a trail can go there
     */
    public boolean canPlaceAt(LevelReader level, BlockPos pos) {
        return level.getBlockState(pos).isAir() && this.defaultBlockState().canSurvive(level, pos);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        level.scheduleTick(pos, this, Mth.nextInt(level.getRandom(), MIN_AGE_TICKS, MAX_AGE_TICKS));
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int age = state.getValue(AGE);
        if (age < MAX_AGE) {
            level.setBlock(pos, state.setValue(AGE, age + 1), Block.UPDATE_CLIENTS);
        } else {
            level.removeBlock(pos, false);
        }
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        return level.getBlockState(below).isFaceSturdy(level, below, Direction.UP);
    }

    @Override
    protected BlockState updateShape(
            BlockState state,
            LevelReader level,
            ScheduledTickAccess ticks,
            BlockPos pos,
            Direction directionToNeighbour,
            BlockPos neighbourPos,
            BlockState neighbourState,
            RandomSource random
    ) {
        return directionToNeighbour == Direction.DOWN && !state.canSurvive(level, pos)
                ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier, boolean isPrecise) {
        if (!(entity instanceof ServerPlayer player) || player.isSpectator() || player.hasEffect(PotentionalEffects.GOOP)) {
            return;
        }
        if (!(level.getBlockEntity(pos) instanceof GoopTrailBlockEntity goop) || goop.isOwner(player)) {
            return;
        }

        player.addEffect(new MobEffectInstance(PotentionalEffects.GOOP, INFECTION_TICKS));
        player.sendSystemMessage(Component.translatable("message.potentional.gooped", goop.getOwnerName()).withColor(GOOP_COLOR));

        // Let the gooper know, if they're a player who's online
        ServerPlayer gooper = goop.getOwner() == null ? null : player.level().getServer().getPlayerList().getPlayer(goop.getOwner());
        if (gooper != null) {
            gooper.sendSystemMessage(Component.translatable("message.potentional.gooped_someone", player.getName()).withColor(GOOP_COLOR));
        }
    }

    @Override
    protected VoxelShape getEntityInsideCollisionShape(BlockState state, BlockGetter level, BlockPos pos, Entity entity) {
        // Only stepping in the goop itself counts, not just being in the same block space
        return SHAPE;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GoopTrailBlockEntity(pos, state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }
}
