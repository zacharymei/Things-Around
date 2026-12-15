package mod.zacharymei.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;

public abstract class BiomeHelper {

    public static Holder<Biome> getBiome(BlockPos blockPos, ServerLevel level){

        return level.getBiome(blockPos);

    }

}
