package mod.zacharymei.util;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;

public class BlocksHelper {

    public static boolean isUnderRain(ServerLevel serverLevel, BlockPos pos){


        return serverLevel.isRainingAt(pos.above());





    }

}
