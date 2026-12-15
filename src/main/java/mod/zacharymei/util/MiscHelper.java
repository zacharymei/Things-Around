package mod.zacharymei.util;

import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public abstract class MiscHelper {

    // ---------------------------------------------------------------------------------------------
    // Tree counting
    //
    // A tree = a connected group of logs (BlockTags.LOGS, 26-neighbour so acacia's diagonal branches
    // join) that
    //   1. touches at least MIN_NATURAL_LEAVES natural leaves (PERSISTENT=false, DISTANCE=1), and
    //   2. stands on ground: some log has soil (SUPPORTS_VEGETATION) directly below it, or mangrove
    //      roots that lead down to soil.
    // A tree is "around" the center if at least one of its logs is inside the sphere of the radius,
    // on the surface or in a cave alike.
    //
    // Search: every 16x16x16 chunk section touching the sphere is checked, but a section is skipped
    // at once if it is all air or its block palette has no log (a palette lookup, no block reads),
    // so stone, air and water sections cost almost nothing. Only sections that hold a log are read
    // block by block. Every log inside the sphere starts a flood fill unless an earlier fill already
    // reached it.
    //
    // Only already-loaded chunks are read; this never loads or generates chunks. Server thread only
    // (getChunkNow returns null elsewhere).
    // ---------------------------------------------------------------------------------------------

    /** Natural leaves that must touch a log group for it to count as a tree. */
    private static final int MIN_NATURAL_LEAVES = 3;
    /** Log groups bigger than this are treated as builds, not trees. */
    private static final int MAX_TREE_LOGS = 1024;
    /** Hard stop for one flood fill, so a huge log build can't stall the tick. */
    private static final int MAX_FLOOD_LOGS = 4096;
    /** Most mangrove root blocks to walk while looking for the ground. */
    private static final int MAX_ROOT_BLOCKS = 256;

    private static final Predicate<BlockState> IS_LOG = state -> state.is(BlockTags.LOGS);

    /** Number of trees with at least one log within {@code radius} (sphere) of {@code center}. */
    public static int countTreesAround(ServerLevel level, BlockPos center, int radius) {
        return findTreesAround(level, center, radius).size();
    }

    /** One position per tree found: its lowest log (which may itself be outside the sphere). */
    public static List<BlockPos> findTreesAround(ServerLevel level, BlockPos center, int radius) {
        List<BlockPos> trees = new ArrayList<>();
        LongSet visitedLogs = new LongOpenHashSet();
        long radiusSq = (long) radius * radius;
        int cx = center.getX(), cy = center.getY(), cz = center.getZ();

        int minChunkX = SectionPos.blockToSectionCoord(cx - radius);
        int maxChunkX = SectionPos.blockToSectionCoord(cx + radius);
        int minChunkZ = SectionPos.blockToSectionCoord(cz - radius);
        int maxChunkZ = SectionPos.blockToSectionCoord(cz + radius);
        int minSectionY = Math.max(level.getMinSectionY(), SectionPos.blockToSectionCoord(cy - radius));
        int maxSectionY = Math.min(level.getMaxSectionY(), SectionPos.blockToSectionCoord(cy + radius));

        for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(chunkX, chunkZ);
                if (chunk == null) continue;

                for (int sectionY = minSectionY; sectionY <= maxSectionY; sectionY++) {
                    int baseX = SectionPos.sectionToBlockCoord(chunkX);
                    int baseY = SectionPos.sectionToBlockCoord(sectionY);
                    int baseZ = SectionPos.sectionToBlockCoord(chunkZ);
                    if (distanceSqToBox(cx, cy, cz, baseX, baseY, baseZ) > radiusSq) continue;

                    LevelChunkSection section = chunk.getSection(chunk.getSectionIndexFromSectionY(sectionY));
                    if (section.hasOnlyAir() || !section.maybeHas(IS_LOG)) continue;

                    for (int ly = 0; ly < 16; ly++) {
                        long dy = baseY + ly - cy;
                        for (int lx = 0; lx < 16; lx++) {
                            long dx = baseX + lx - cx;
                            for (int lz = 0; lz < 16; lz++) {
                                long dz = baseZ + lz - cz;
                                if (dx * dx + dy * dy + dz * dz > radiusSq) continue;
                                if (!section.getBlockState(lx, ly, lz).is(BlockTags.LOGS)) continue;

                                long start = BlockPos.asLong(baseX + lx, baseY + ly, baseZ + lz);
                                if (visitedLogs.contains(start)) continue;

                                LongArrayList logs = collectLogs(level, start, visitedLogs);
                                if (logs.size() > MAX_TREE_LOGS) continue;
                                if (hasNaturalLeaves(level, logs) && isGrounded(level, logs)) {
                                    trees.add(BlockPos.of(lowest(logs)));
                                }
                            }
                        }
                    }
                }
            }
        }
        return trees;
    }

    /** Squared distance from a point to the nearest block of the 16x16x16 section at {@code base}. */
    private static long distanceSqToBox(int x, int y, int z, int baseX, int baseY, int baseZ) {
        long dx = Math.max(0, Math.max(baseX - x, x - (baseX + 15)));
        long dy = Math.max(0, Math.max(baseY - y, y - (baseY + 15)));
        long dz = Math.max(0, Math.max(baseZ - z, z - (baseZ + 15)));
        return dx * dx + dy * dy + dz * dz;
    }

    /** Flood fills connected logs (26-neighbour) from {@code start}, marking them visited. */
    private static LongArrayList collectLogs(ServerLevel level, long start, LongSet visitedLogs) {
        LongArrayList logs = new LongArrayList();
        LongArrayFIFOQueue queue = new LongArrayFIFOQueue();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        visitedLogs.add(start);
        queue.enqueue(start);
        while (!queue.isEmpty() && logs.size() < MAX_FLOOD_LOGS) {
            long pos = queue.dequeueLong();
            logs.add(pos);
            for (int ox = -1; ox <= 1; ox++) {
                for (int oy = -1; oy <= 1; oy++) {
                    for (int oz = -1; oz <= 1; oz++) {
                        if (ox == 0 && oy == 0 && oz == 0) continue;
                        long next = BlockPos.offset(pos, ox, oy, oz);
                        if (visitedLogs.contains(next)) continue;
                        BlockState state = loadedState(level, cursor.set(next));
                        if (state != null && state.is(BlockTags.LOGS)) {
                            visitedLogs.add(next);
                            queue.enqueue(next);
                        }
                    }
                }
            }
        }
        return logs;
    }

    /** True if at least MIN_NATURAL_LEAVES distinct natural leaves touch a face of the group. */
    private static boolean hasNaturalLeaves(ServerLevel level, LongArrayList logs) {
        LongSet leaves = new LongOpenHashSet();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int i = 0; i < logs.size(); i++) {
            long log = logs.getLong(i);
            for (Direction direction : Direction.values()) {
                long next = BlockPos.offset(log, direction);
                if (leaves.contains(next)) continue;
                BlockState state = loadedState(level, cursor.set(next));
                if (state != null && isNaturalLeafTouchingLog(state)) {
                    leaves.add(next);
                    if (leaves.size() >= MIN_NATURAL_LEAVES) return true;
                }
            }
        }
        return false;
    }

    private static boolean isNaturalLeafTouchingLog(BlockState state) {
        return state.hasProperty(LeavesBlock.PERSISTENT)
                && state.hasProperty(LeavesBlock.DISTANCE)
                && !state.getValue(LeavesBlock.PERSISTENT)
                && state.getValue(LeavesBlock.DISTANCE) == 1;
    }

    /** True if some log of the group stands on soil, directly or through mangrove roots. */
    private static boolean isGrounded(ServerLevel level, LongArrayList logs) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        LongSet visitedRoots = new LongOpenHashSet();
        for (int i = 0; i < logs.size(); i++) {
            long below = BlockPos.offset(logs.getLong(i), Direction.DOWN);
            BlockState state = loadedState(level, cursor.set(below));
            if (state == null) continue;
            if (isSoil(state)) return true;
            if (isMangroveRoot(state) && rootsReachSoil(level, below, visitedRoots)) return true;
        }
        return false;
    }

    /** Walks connected mangrove roots (26-neighbour) from {@code start} until one stands on soil. */
    private static boolean rootsReachSoil(ServerLevel level, long start, LongSet visitedRoots) {
        if (!visitedRoots.add(start)) return false;
        LongArrayFIFOQueue queue = new LongArrayFIFOQueue();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        queue.enqueue(start);
        int walked = 0;
        while (!queue.isEmpty() && walked++ < MAX_ROOT_BLOCKS) {
            long pos = queue.dequeueLong();
            BlockState below = loadedState(level, cursor.set(BlockPos.offset(pos, Direction.DOWN)));
            if (below != null && isSoil(below)) return true;
            for (int ox = -1; ox <= 1; ox++) {
                for (int oy = -1; oy <= 1; oy++) {
                    for (int oz = -1; oz <= 1; oz++) {
                        if (ox == 0 && oy == 0 && oz == 0) continue;
                        long next = BlockPos.offset(pos, ox, oy, oz);
                        if (visitedRoots.contains(next)) continue;
                        BlockState state = loadedState(level, cursor.set(next));
                        if (state != null && isMangroveRoot(state)) {
                            visitedRoots.add(next);
                            queue.enqueue(next);
                        }
                    }
                }
            }
        }
        return false;
    }

    /** Dirt, coarse/rooted dirt, mud, muddy mangrove roots, moss, grass, podzol, mycelium, farmland. */
    private static boolean isSoil(BlockState state) {
        return state.is(BlockTags.SUPPORTS_VEGETATION);
    }

    private static boolean isMangroveRoot(BlockState state) {
        return state.is(Blocks.MANGROVE_ROOTS) || state.is(Blocks.MUDDY_MANGROVE_ROOTS);
    }

    private static long lowest(LongArrayList logs) {
        long lowest = logs.getLong(0);
        for (int i = 1; i < logs.size(); i++) {
            long pos = logs.getLong(i);
            if (BlockPos.getY(pos) < BlockPos.getY(lowest)) lowest = pos;
        }
        return lowest;
    }

    private static @Nullable LevelChunk loadedChunk(ServerLevel level, int blockX, int blockZ) {
        return level.getChunkSource().getChunkNow(
                SectionPos.blockToSectionCoord(blockX), SectionPos.blockToSectionCoord(blockZ));
    }

    /** Block state if its chunk is loaded and it's inside build height, else null. Never loads chunks. */
    private static @Nullable BlockState loadedState(ServerLevel level, BlockPos pos) {
        if (level.isOutsideBuildHeight(pos)) return null;
        LevelChunk chunk = loadedChunk(level, pos.getX(), pos.getZ());
        return chunk == null ? null : chunk.getBlockState(pos);
    }
}
