package mod.zacharymei.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import mod.zacharymei.event.CropBlockEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CropBlock.class)
public class CropBlockMixin {

    @ModifyReturnValue(method = "getGrowthSpeed", at = @At("RETURN"))
    private static float thingsaround$modifyGrowthSpeed(
            float original,
            Block type,
            BlockGetter level,
            BlockPos pos
    ) {
        return CropBlockEvent.MODIFY_GROWTH_SPEED.invoker().modifyGrowthSpeed(original, type, level, pos);
    }
}
