package mod.zacharymei.impl.events.biomeevent.modevents;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import mod.zacharymei.ThingsAround;
import mod.zacharymei.adapter.ModResourceKey;
import mod.zacharymei.event.AbstractFurnaceBlockEntityEvent;
import mod.zacharymei.event.CropBlockEvent;
import mod.zacharymei.impl.events.biomeevent.BiomeEvent;
import mod.zacharymei.mixin.AbstractFurnaceBlockEntityAccessor;
import mod.zacharymei.util.BlocksHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;
import java.util.Set;

public class RainyDayEvent extends BiomeEvent implements AbstractFurnaceBlockEntityEvent.LitDecrement, CropBlockEvent.ModifyGrowthSpeed {

    public final Set<ModResourceKey.Level>  LEVELS_ALLOWED = ObjectSets.unmodifiable(new ObjectOpenHashSet<>(
            Set.of(new ModResourceKey.Level("minecraft", "overworld"))
    ));



    public static int burnIncreaseAmount = 1;
    public static final float growth_multiplier = 1.5f;


    public RainyDayEvent() {
        super(ThingsAround.MOD_ID);
        this.init();
    }

    @Override
    protected void init() {
        AbstractFurnaceBlockEntityEvent.ON_LIT_DECREMENT.register(this);
        CropBlockEvent.MODIFY_GROWTH_SPEED.register(this);
    }



    @Override
    public void onLitDecrement(ServerLevel level, BlockPos pos, BlockState state, AbstractFurnaceBlockEntity blockEntity) {



        Optional<ModResourceKey.Level> levelKey = ModResourceKey.Level.of(level);
        Optional<ModResourceKey.Biome> biomeKey = ModResourceKey.Biome.of(level.getBiome(pos));

        if (levelKey.isEmpty() || biomeKey.isEmpty()) return;

        if (!isActive(levelKey.get(), biomeKey.get())) return;

        if (!BlocksHelper.isUnderRain(level, pos)) return;

        AbstractFurnaceBlockEntityAccessor accessor = (AbstractFurnaceBlockEntityAccessor) blockEntity;
        accessor.setLitTimeRemaining(accessor.getLitTimeRemaining() - burnIncreaseAmount);
    }

    @Override
    public float modifyGrowthSpeed(float original, Block crop, BlockGetter level, BlockPos pos) {

        if(!(level instanceof ServerLevel serverLevel)) return original;
        if (!BlocksHelper.isUnderRain(serverLevel, pos)) return original;

        Optional<ModResourceKey.Level> levelKey = ModResourceKey.Level.of(serverLevel);
        Optional<ModResourceKey.Biome> biomeKey = ModResourceKey.Biome.of(serverLevel.getBiome(pos));

        if (levelKey.isEmpty() || biomeKey.isEmpty()) return original;

        if (!isActive(levelKey.get(), biomeKey.get())) return original;

        return original * growth_multiplier;
    }

}
