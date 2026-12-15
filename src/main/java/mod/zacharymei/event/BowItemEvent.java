package mod.zacharymei.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;

public final class BowItemEvent {

    private BowItemEvent() {}

    /**
     * Fired on the server every tick a player is drawing a bow (crossbows are not included).
     * <p>
     * {@code ticksHeld} counts this tick, so the first tick of drawing is 1. {@code power} is
     * {@code BowItem.getPowerForTime(ticksHeld)} (0..1, 1 = fully drawn): the charge the arrow would have
     * if the player let go right after this tick. Vanilla won't fire below 0.1.
     */
    public static final Event<DrawTick> DRAW_TICK = EventFactory.createArrayBacked(
            DrawTick.class,
            listeners -> (player, level, bow, ticksHeld, power) -> {
                for (DrawTick listener : listeners) {
                    listener.onDrawTick(player, level, bow, ticksHeld, power);
                }
            }
    );

    /**
     * Fired on the server once for each projectile a player fires from a bow, after its velocity is set and
     * before it is added to the world. Data attachments set here are on the entity from its first tick.
     * <p>
     * {@code power} is the bow charge (0.1..1, 1 = fully drawn). In vanilla the projectile is an
     * {@code AbstractArrow}; {@code AbstractArrow.getWeaponItem()} holds a copy of the bow.
     */
    public static final Event<Shoot> SHOOT = EventFactory.createArrayBacked(
            Shoot.class,
            listeners -> (player, level, bow, projectile, power) -> {
                for (Shoot listener : listeners) {
                    listener.onShoot(player, level, bow, projectile, power);
                }
            }
    );

    @FunctionalInterface
    public interface DrawTick {
        void onDrawTick(Player player, ServerLevel level, ItemStack bow, int ticksHeld, float power);
    }

    @FunctionalInterface
    public interface Shoot {
        void onShoot(Player player, ServerLevel level, ItemStack bow, Projectile projectile, float power);
    }
}
