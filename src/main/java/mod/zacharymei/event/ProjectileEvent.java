package mod.zacharymei.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.HitResult;

public final class ProjectileEvent {

    private ProjectileEvent() {}

    /**
     * Fired on the server when any projectile hits an entity or a block, before vanilla handles the hit
     * (before damage, potion splash, explosions, etc.). Not fired when the projectile is deflected instead.
     * <p>
     * {@code hitResult} is an {@code EntityHitResult} or a {@code BlockHitResult} (check {@code getType()}).
     * {@code hitResult.getLocation()} is the impact point. A piercing arrow fires this once per entity it passes.
     */
    public static final Event<OnHit> ON_HIT = EventFactory.createArrayBacked(
            OnHit.class,
            listeners -> (projectile, level, hitResult) -> {
                for (OnHit listener : listeners) {
                    listener.onHit(projectile, level, hitResult);
                }
            }
    );

    @FunctionalInterface
    public interface OnHit {
        void onHit(Projectile projectile, ServerLevel level, HitResult hitResult);
    }
}
