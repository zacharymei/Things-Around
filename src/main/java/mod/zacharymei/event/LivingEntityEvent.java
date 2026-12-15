package mod.zacharymei.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

public final class LivingEntityEvent {

    private LivingEntityEvent() {}

    /**
     * Fired on the server when a living entity is hit, after the invulnerability / death / fire-resistance
     * checks pass and before shield blocking, armor, enchantment protection and absorption are applied.
     * For players, the damage has already been scaled by difficulty.
     */
    public static final Event<ModifyDamage> MODIFY_DAMAGE = EventFactory.createArrayBacked(
            ModifyDamage.class,
            listeners -> (damage, entity, level, source) -> {
                float modifiedDamage = damage;

                for (ModifyDamage listener : listeners) {
                    modifiedDamage = listener.modifyDamage(modifiedDamage, entity, level, source);
                }

                return modifiedDamage;
            }
    );

    @FunctionalInterface
    public interface ModifyDamage {
        float modifyDamage(float damage, LivingEntity entity, ServerLevel level, DamageSource source);
    }
}
