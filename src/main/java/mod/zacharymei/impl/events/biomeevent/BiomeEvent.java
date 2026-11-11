package mod.zacharymei.impl.events.biomeevent;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import it.unimi.dsi.fastutil.chars.CharSets;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import mod.zacharymei.ThingsAround;
import mod.zacharymei.adapter.ModResourceKey;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

import java.util.*;

public abstract class BiomeEvent {

    public final int DEFAULT_DURATION = 20000;

    public final Set<ModResourceKey.Level> LEVELS_ALLOWED = ObjectSets.unmodifiable(new ObjectOpenHashSet<>());
    public final Set<ModResourceKey.Biome> BIOMES_ALLOWED = ObjectSets.unmodifiable(new ObjectOpenHashSet<>());

    public final String MOD_ID;

    public final Map<ModResourceKey.Level, Map<ModResourceKey.Biome, Integer>> activeStates = new Object2ReferenceOpenHashMap<>();

    private final Map<ModResourceKey.Level, Integer> activeLevels = new Object2IntOpenHashMap<>();
    private final Map<ModResourceKey.Biome, Integer> activeBiomes =  new Object2IntOpenHashMap<>();

    public BiomeEvent(String MOD_ID) {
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        return o instanceof BiomeEvent && this.getName().equals(((BiomeEvent) o).getName());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getID());
    }



    public boolean isActive(ModResourceKey.Level level, ModResourceKey.Biome biome){

        return activeLevels.containsKey(level) && activeBiomes.containsKey(biome);
    }

    protected void addActive(BiomeEventInstance instance){
        for (ModResourceKey.Level level : instance.getLevels()){
            addActiveLevel(level);
        }
        for (ModResourceKey.Biome biome : instance.getBiomes()){
            addActiveBiome(biome);
        }
    }

    protected void removeActive(BiomeEventInstance instance){
        for (ModResourceKey.Level level : instance.getLevels()){
            removeActiveLevel(level);
        }
        for (ModResourceKey.Biome biome : instance.getBiomes()){
            removeActiveBiome(biome);
        }
    }

    protected void addActiveLevel(ModResourceKey.Level level){
        activeLevels.merge(level, 1, Integer::sum);
    }

    protected void addActiveBiome(ModResourceKey.Biome biome){
        activeBiomes.merge(biome, 1, Integer::sum);
    }

    protected void removeActiveLevel(ModResourceKey.Level level){
        activeLevels.computeIfPresent(level, (k, v) -> v == 1? null: v - 1);
    }

    protected void removeActiveBiome(ModResourceKey.Biome biome){
        activeBiomes.computeIfPresent(biome, (k, v) -> v == 1? null: v - 1);
    }

    public void clearActive(){
        activeLevels.clear();
        activeBiomes.clear();
    }



}
