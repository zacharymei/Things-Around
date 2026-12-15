package mod.zacharymei.mixin;

import mod.zacharymei.ThingsAround;
import mod.zacharymei.event.BowItemEvent;
import mod.zacharymei.event.ItemStackEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStack.class)
public class ItemStackMixin {

    @Inject(method = "inventoryTick", at = @At("TAIL"))
    public void inventoryTick(final Level level, final Entity owner, @Nullable final EquipmentSlot slot, CallbackInfo info){
        ItemStackEvent.END_INVENTORY_TICK.invoker().endInventoryTick((ItemStack) (Object) this, level, owner, slot);
    }

    // Called every tick from LivingEntity.updateUsingItem while an item is in use, on both sides,
    // with ticksRemaining read before that tick's decrement (first tick: ticksRemaining == useDuration).
    @Inject(method = "onUseTick", at = @At("HEAD"))
    private void thingsaround$onUseTick(final Level level, final LivingEntity livingEntity, final int ticksRemaining, CallbackInfo ci) {
        ItemStack self = (ItemStack) (Object) this;
        if (self.getItem() instanceof BowItem
                && livingEntity instanceof Player player
                && level instanceof ServerLevel serverLevel) {
            int ticksHeld = self.getUseDuration(player) - ticksRemaining + 1;
            BowItemEvent.DRAW_TICK.invoker().onDrawTick(player, serverLevel, self, ticksHeld, BowItem.getPowerForTime(ticksHeld));
        }
    }

}
