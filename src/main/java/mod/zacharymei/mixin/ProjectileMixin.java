package mod.zacharymei.mixin;

import mod.zacharymei.event.ProjectileEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Projectile.class)
public abstract class ProjectileMixin {

    // Every projectile reaches onHit through Projectile.hitTargetOrDeflectSelf, and every vanilla override
    // calls super.onHit first, so HEAD here runs before any subclass hit logic.
    @Inject(method = "onHit", at = @At("HEAD"))
    private void thingsaround$onHit(HitResult hitResult, CallbackInfo ci) {
        Projectile self = (Projectile) (Object) this;
        if (self.level() instanceof ServerLevel serverLevel) {
            ProjectileEvent.ON_HIT.invoker().onHit(self, serverLevel, hitResult);
        }
    }
}
