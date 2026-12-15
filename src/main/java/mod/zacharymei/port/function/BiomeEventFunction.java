package mod.zacharymei.port.function;

import mod.zacharymei.impl.events.biomeevent.BiomeEvent;
import mod.zacharymei.impl.events.biomeevent.BiomeEventUtil;
import mod.zacharymei.port.ModResourceKey;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

import java.util.Optional;

public abstract class BiomeEventFunction {

    public static boolean isEventActive(BiomeEvent biomeEvent, ServerLevel level, BlockPos pos){
        ModResourceKey.Level levelKey = ModResourceKey.Level.of(level);
        Optional<ModResourceKey.Biome> biomeKey = ModResourceKey.Biome.of(level.getBiome(pos));

        if (biomeKey.isEmpty()) return false;

        return BiomeEventUtil.isActive(biomeEvent, levelKey, biomeKey.get());
    }

}
