package mod.zacharymei.mixin;

import mod.zacharymei.event.BowItemEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.BowItem;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BowItem.class)
public abstract class BowItemMixin {

    // Path: BowItem.releaseUsing (players only) -> ProjectileWeaponItem.shoot -> Projectile.spawnProjectile,
    // whose shoot function calls this once per projectile before addFreshEntity. TAIL = velocity already set.
    // releaseUsing passes power as charge * 3. The bow is still the player's use item here (stopUsingItem runs later).
    @Inject(method = "shootProjectile", at = @At("TAIL"))
    private void thingsaround$onShootProjectile(LivingEntity shooter, Projectile projectileEntity, int index, float power,
                                                float uncertainty, float angle, @Nullable LivingEntity targetOverride,
                                                CallbackInfo ci) {
        if (shooter instanceof Player player && player.level() instanceof ServerLevel serverLevel) {
            BowItemEvent.SHOOT.invoker().onShoot(player, serverLevel, player.getUseItem(), projectileEntity, power / 3.0F);
        }
    }
}
