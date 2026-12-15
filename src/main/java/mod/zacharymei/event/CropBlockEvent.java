package mod.zacharymei.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;

public final class CropBlockEvent {

    private CropBlockEvent() {}

    public static final Event<ModifyGrowthSpeed> MODIFY_GROWTH_SPEED = EventFactory.createArrayBacked(
            ModifyGrowthSpeed.class,
            listeners -> (growthSpeed, crop, level, pos) -> {
                float modifiedGrowthSpeed = growthSpeed;

                for (ModifyGrowthSpeed listener : listeners) {
                    modifiedGrowthSpeed = listener.modifyGrowthSpeed(modifiedGrowthSpeed, crop, level, pos);
                }

                return modifiedGrowthSpeed;
            }
    );

    @FunctionalInterface
    public interface ModifyGrowthSpeed {
        float modifyGrowthSpeed(float growthSpeed, Block crop, BlockGetter level, BlockPos pos);
    }
}
