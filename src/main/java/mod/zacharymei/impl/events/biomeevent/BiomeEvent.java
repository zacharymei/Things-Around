package mod.zacharymei.impl.events.biomeevent;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import mod.zacharymei.port.ModResourceKey;

import java.util.*;
import java.util.stream.Collectors;

public abstract class BiomeEvent {

    public final int DEFAULT_DURATION = 20000;

//    protected final Set<ModResourceKey.Level> LEVELS_ALLOWED = ObjectSets.unmodifiable(new ObjectOpenHashSet<>());
//    protected final Set<ModResourceKey.Biome> BIOMES_ALLOWED = ObjectSets.unmodifiable(new ObjectOpenHashSet<>());

    public final String MOD_ID;

    protected BiomeEvent(String MOD_ID) {
        this.MOD_ID = MOD_ID;
    }

    protected abstract void init();

    protected void cleanup(){};


    public final String getName(){
        return ModBiomeEvents.getEnum(this).name();
    };

    public final String getID(){
        return String.join(".", MOD_ID, getName());
    }

    public abstract boolean isLevelAllowed(ModResourceKey.Level level);

    public abstract boolean isBiomeAllowed(ModResourceKey.Biome biome);


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        return o instanceof BiomeEvent && this.getName().equals(((BiomeEvent) o).getName());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getID());
    }





}
