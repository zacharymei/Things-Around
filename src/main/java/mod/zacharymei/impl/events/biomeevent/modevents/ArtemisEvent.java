package mod.zacharymei.impl.events.biomeevent.modevents;

import mod.zacharymei.data.DataAttachments;
import mod.zacharymei.event.BowItemEvent;
import mod.zacharymei.event.LivingEntityEvent;
import mod.zacharymei.impl.events.biomeevent.BiomeEvent;
import mod.zacharymei.impl.events.biomeevent.BiomeEventUtil;
import mod.zacharymei.port.function.BiomeEventFunction;
import mod.zacharymei.util.MiscHelper;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;

public class ArtemisEvent extends BiomeEvent
        implements LivingEntityEvent.ModifyDamage,
        ServerLivingEntityEvents.AllowDamage,
        BowItemEvent.DrawTick,
        BowItemEvent.Shoot{

    private static final float DAMAGE_MODIFIER = 0.5f;
    private static final OnHitEffect ON_HIT_EFFECT = new OnHitEffect(MobEffects.REGENERATION, 100, 0, false, true);


    protected ArtemisEvent(String MOD_ID) {
        super(MOD_ID);
    }

    @Override
    protected void init() {

    }


    @Override
    public float modifyDamage(float damage, LivingEntity entity, ServerLevel level, DamageSource source) {

        if(source.getEntity() == null) return damage;

        BlockPos fire_pos = source.getEntity().blockPosition();
        boolean isActive = BiomeEventFunction.isEventActive(this, level, fire_pos);

        if (isActive) {
            // if hit by arrow fired by a Player
            if(source.is(DamageTypes.ARROW) && source.getEntity() instanceof Player player){

                if (source.getDirectEntity() == null) return damage;

                // Increase on hit damage
                int tree_count = source.getDirectEntity().getAttachedOrElse(DataAttachments.ARROW_TREE_COUNT, 0);
                return damage + Math.min(3, (tree_count /2) * 0.5f );
            }
        }



        return damage;
    }

    @Override
    public boolean allowDamage(LivingEntity entity, DamageSource source, float amount) {

        if(source.getEntity() == null) return true;

        if (!(entity.level() instanceof ServerLevel serverLevel)) return true;

        BlockPos fire_pos = source.getEntity().blockPosition();
        boolean isActive = BiomeEventFunction.isEventActive(this, serverLevel, fire_pos);

        if (isActive) {
            // if hit by arrow fired by a Player
            if(source.is(DamageTypes.ARROW) && source.getEntity() instanceof Player player){

                if (!(entity instanceof Enemy) && !(entity instanceof Player)){
                    // give regen effect to entity hit that are not enemies or players
                    entity.addEffect(new MobEffectInstance(ON_HIT_EFFECT.effectHolder, ON_HIT_EFFECT.duration, ON_HIT_EFFECT.amplifier, ON_HIT_EFFECT.ambient, ON_HIT_EFFECT.particles));
                }
            }
        }



        return true;
    }

    @Override
    public void onDrawTick(Player player, ServerLevel level, ItemStack bow, int ticksHeld, float power) {

    }

    @Override
    public void onShoot(Player player, ServerLevel level, ItemStack bow, Projectile projectile, float power) {
        boolean isActive = BiomeEventFunction.isEventActive(this, level, player.blockPosition());

        if(isActive){
            int tree_count = MiscHelper.countTreesAround(level, player.blockPosition(), 16);
            projectile.setAttached(DataAttachments.ARROW_TREE_COUNT, tree_count);
        }

    }

    record OnHitEffect(Holder<MobEffect> effectHolder, int duration, int amplifier, boolean ambient, boolean particles){}
}
