package site.scalarstudios.potentional.worldgen;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import site.scalarstudios.potentional.PotentionalTags;
import site.scalarstudios.potentional.bean.MagicBeanVariety;
import site.scalarstudios.potentional.block.PotentionalBlocks;

import java.util.ArrayList;
import java.util.List;

/**
 * Grows a small cluster of Magic Bean pods (all one variety) on the side of a tree trunk near the origin.
 *
 * Vanilla tree features can't be extended with decorators (that's how beehives get on trees), so instead this runs
 * after trees have generated: placed at the top of the canopy, it searches down for log blocks with open air next to them.
 * How often it spawns is set by the placed feature's rarity filter, see data/potentional/worldgen/placed_feature/bean_pods.json.
 */
public record BeanPodFeature() implements Feature {
    public static final MapCodec<BeanPodFeature> CODEC = MapCodec.unit(BeanPodFeature::new);

    private static final int SEARCH_RADIUS = 4;
    private static final int SEARCH_DEPTH = 20;
    private static final int CLUSTER_RADIUS = 2;
    private static final int MAX_PODS = 3;

    @Override
    public MapCodec<BeanPodFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
        List<Spot> spots = new ArrayList<>();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dx = -SEARCH_RADIUS; dx <= SEARCH_RADIUS; dx++) {
            for (int dz = -SEARCH_RADIUS; dz <= SEARCH_RADIUS; dz++) {
                for (int dy = 0; dy >= -SEARCH_DEPTH; dy--) {
                    pos.setWithOffset(origin, dx, dy, dz);
                    if (!level.getBlockState(pos).is(PotentionalTags.SUPPORTS_MAGIC_BEANS)) {
                        continue;
                    }
                    for (Direction side : Direction.Plane.HORIZONTAL) {
                        BlockPos podPos = pos.relative(side);
                        if (level.isEmptyBlock(podPos)) {
                            spots.add(new Spot(podPos, side.getOpposite()));
                        }
                    }
                }
            }
        }

        if (spots.isEmpty()) {
            return false;
        }

        Spot anchor = Util.getRandom(spots, random);
        MagicBeanVariety variety = Util.getRandom(MagicBeanVariety.values(), random);
        List<Spot> cluster = new ArrayList<>(spots.stream().filter(spot -> spot.pos.distManhattan(anchor.pos) <= CLUSTER_RADIUS).toList());
        Util.shuffle(cluster, random);

        int pods = 1 + random.nextInt(MAX_PODS);
        int placed = 0;
        for (Spot spot : cluster) {
            if (placed >= pods) {
                break;
            }
            if (!level.isEmptyBlock(spot.pos)) {
                // Two logs can offer the same air block, only fill it once
                continue;
            }
            BlockState pod = PotentionalBlocks.pod(variety).defaultBlockState()
                    .setValue(CocoaBlock.FACING, spot.facing)
                    .setValue(CocoaBlock.AGE, random.nextInt(CocoaBlock.MAX_AGE + 1));
            level.setBlock(spot.pos, pod, 2);
            placed++;
        }
        return placed > 0;
    }

    /**
     * An empty block next to a log, and the direction a pod placed there must face to hang on that log
     *
     * @param pos the empty block a pod can go in
     * @param facing the direction from the pod to the log
     */
    private record Spot(BlockPos pos, Direction facing) {}
}
