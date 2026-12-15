package mod.zacharymei.impl.events.biomeevent;

import mod.zacharymei.lifecycle.StageStateException;
import mod.zacharymei.lifecycle.biomeevent.StageBiomeEvent;
import mod.zacharymei.port.ModResourceKey;

public abstract class BiomeEventUtil {

    public static boolean isActive(BiomeEvent biomeEvent, ModResourceKey.Level level, ModResourceKey.Biome biome){

        try {
            return StageBiomeEvent.getManager().isActiveBiomeEvent(biomeEvent, level, biome);
        }catch (StageStateException _) {
            return false;
        }

    }



}
