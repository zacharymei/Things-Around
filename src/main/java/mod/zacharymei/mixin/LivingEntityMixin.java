package mod.zacharymei.mixin;

import mod.zacharymei.event.LivingEntityEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    // Injects right before `ItemStack itemInUse = this.getUseItem();`, which runs after the early-return
    // checks and the negative-damage clamp, and before applyItemBlocking reads the damage.
    @ModifyVariable(
            method = "hurtServer",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;getUseItem()Lnet/minecraft/world/item/ItemStack;",
                    ordinal = 0
            ),
            argsOnly = true
    )
    private float thingsaround$modifyDamage(float damage, ServerLevel level, DamageSource source) {
        float modified = LivingEntityEvent.MODIFY_DAMAGE.invoker()
                .modifyDamage(damage, (LivingEntity) (Object) this, level, source);
        return Math.max(modified, 0.0F);
    }
}
