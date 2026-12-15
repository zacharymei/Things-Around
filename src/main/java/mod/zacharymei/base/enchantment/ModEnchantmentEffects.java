package mod.zacharymei.base.enchantment;

import com.mojang.serialization.MapCodec;
import mod.zacharymei.ThingsAround;
import mod.zacharymei.base.enchantment.effect.ArtemisBlessingEffect;
import mod.zacharymei.event.LivingEntityEvent;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;

public final class ModEnchantmentEffects {

    private ModEnchantmentEffects() {}

    public static final MapCodec<ArtemisBlessingEffect> ARTEMIS_BLESSING = registerEntityEffect("artemis_blessing", ArtemisBlessingEffect.CODEC);

    private static <T extends EnchantmentEntityEffect> MapCodec<T> registerEntityEffect(String name, MapCodec<T> codec) {
        return Registry.register(
                BuiltInRegistries.ENCHANTMENT_ENTITY_EFFECT_TYPE,
                Identifier.fromNamespaceAndPath(ThingsAround.MOD_ID, name),
                codec
        );
    }

    public static void initialize() {
        LivingEntityEvent.MODIFY_DAMAGE.register(ArtemisBlessingEffect::modifyDamage);
        ServerLivingEntityEvents.AFTER_DAMAGE.register(ArtemisBlessingEffect::afterDamage);
    }
}
