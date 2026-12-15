package mod.zacharymei.base.enchantment.effect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import mod.zacharymei.data.DataAttachments;
import mod.zacharymei.util.MiscHelper;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;

/**
 * The Artemis biome event's bow features as an enchantment effect, working anywhere instead of only while the
 * event is active. Only arrows ({@code #minecraft:arrows}: arrow, spectral arrow) shot by players count, like in
 * the event.
 * <p>
 * Use it only in the {@code minecraft:projectile_spawned} component. When the bow fires, the effect works out
 * everything the hit will need from the enchantment level and the trees around the shooter, and stores it on the
 * arrow as {@link ArrowData}. On hit, the code listeners read it back from the arrow:
 * <ul>
 *     <li>{@link #modifyDamage}: adds the bonus damage ({@code (trees / 2) * 0.5}, capped at
 *     {@code max_bonus_damage}).</li>
 *     <li>{@link #afterDamage}: gives the mob effect ({@code effect}, Regeneration by default) to victims that are
 *     neither enemies nor players.</li>
 * </ul>
 * Since only arrows fired from an enchanted bow carry the data, no damage-source filter is needed in the JSON.
 */
public record ArtemisBlessingEffect(
        int radius,
        LevelBasedValue maxBonusDamage,
        Holder<MobEffect> effect,
        LevelBasedValue effectDuration,
        LevelBasedValue effectAmplifier
) implements EnchantmentEntityEffect {

    public static final MapCodec<ArtemisBlessingEffect> CODEC = RecordCodecBuilder.mapCodec(
            i -> i.group(
                    Codec.intRange(1, 64).optionalFieldOf("radius", 16).forGetter(ArtemisBlessingEffect::radius),
                    LevelBasedValue.CODEC.optionalFieldOf("max_bonus_damage", LevelBasedValue.constant(3.0F))
                            .forGetter(ArtemisBlessingEffect::maxBonusDamage),
                    MobEffect.CODEC.optionalFieldOf("effect", MobEffects.REGENERATION).forGetter(ArtemisBlessingEffect::effect),
                    // seconds
                    LevelBasedValue.CODEC.optionalFieldOf("effect_duration", LevelBasedValue.constant(5.0F))
                            .forGetter(ArtemisBlessingEffect::effectDuration),
                    LevelBasedValue.CODEC.optionalFieldOf("effect_amplifier", LevelBasedValue.constant(0.0F))
                            .forGetter(ArtemisBlessingEffect::effectAmplifier)
            ).apply(i, ArtemisBlessingEffect::new)
    );

    /** What a blessed arrow carries from the shot to the hit. */
    public record ArrowData(float bonusDamage, Holder<MobEffect> effect, int effectTicks, int effectAmplifier) {}

    @Override
    public void apply(ServerLevel serverLevel, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 position) {
        // arrow and spectral arrow only, the projectiles that deal DamageTypes.ARROW
        if (!entity.is(EntityTypeTags.ARROWS)) return;
        if (!(item.owner() instanceof Player shooter)) return;

        int treeCount = MiscHelper.countTreesAround(serverLevel, shooter.blockPosition(), this.radius);
        float bonusDamage = Math.max(0.0F, Math.min(this.maxBonusDamage.calculate(enchantmentLevel), (treeCount / 2) * 0.5F));
        int effectTicks = Math.max(0, Math.round(this.effectDuration.calculate(enchantmentLevel) * 20.0F));
        int effectAmplifier = Math.max(0, Math.round(this.effectAmplifier.calculate(enchantmentLevel)));

        entity.setAttached(DataAttachments.ARTEMIS_BLESSING_ARROW,
                new ArrowData(bonusDamage, this.effect, effectTicks, effectAmplifier));
    }

    /** {@code LivingEntityEvent.MODIFY_DAMAGE} listener: adds the arrow's bonus damage. */
    public static float modifyDamage(float damage, LivingEntity entity, ServerLevel level, DamageSource source) {
        ArrowData data = getArrowData(source);
        return data == null ? damage : damage + data.bonusDamage();
    }

    /**
     * Fabric {@code ServerLivingEntityEvents.AFTER_DAMAGE} listener: gives the mob effect once the hit has landed.
     * Not called when the hit killed the victim.
     */
    public static void afterDamage(LivingEntity entity, DamageSource source, float baseDamageTaken, float damageTaken, boolean blocked) {
        ArrowData data = getArrowData(source);
        if (data == null || data.effectTicks() <= 0) return;
        if (entity instanceof Enemy || entity instanceof Player) return;

        entity.addEffect(new MobEffectInstance(data.effect(), data.effectTicks(), data.effectAmplifier(), false, true));
    }

    private static ArrowData getArrowData(DamageSource source) {
        if (!source.is(DamageTypes.ARROW)) return null;

        Entity arrow = source.getDirectEntity();
        return arrow == null ? null : arrow.getAttached(DataAttachments.ARTEMIS_BLESSING_ARROW);
    }

    @Override
    public MapCodec<ArtemisBlessingEffect> codec() {
        return CODEC;
    }
}
