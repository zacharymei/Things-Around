package mod.zacharymei.impl.events.biomeevent;

import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import mod.zacharymei.port.ModResourceKey;

import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class BiomeEventInstance{





    private final BiomeEvent biomeEvent;

    private final Map<ModResourceKey.Level, Set<ModResourceKey.Biome>> levelBiomes = new Object2ReferenceOpenHashMap<>();

    private long endTime;



    protected BiomeEventInstance(BiomeEvent biomeEvent){
        this.biomeEvent = biomeEvent;
    }

    public static BiomeEventInstance reform(BiomeEvent biomeEvent, Map<ModResourceKey.Level, Set<ModResourceKey.Biome>> levelBiomes, long endTime){
        BiomeEventInstance instance = new BiomeEventInstance(biomeEvent);
        levelBiomes.forEach(instance::setLevelBiomes);
        return instance.setEndTime(endTime);
    }

    public BiomeEventInstance setLevelBiomes(ModResourceKey.Level level, Set<ModResourceKey.Biome> biomes){
        this.levelBiomes.compute(level, (k, v) -> {
            if (v == null) {
                v = new ObjectOpenHashSet<>();
            }
            v.addAll(biomes);
            return v;
        });
        return this;
    }


    public BiomeEventInstance setEndTime(long endTime){
        this.endTime = endTime;
        return this;
    }

    public Map<ModResourceKey.Level, Set<ModResourceKey.Biome>> getLevelBiomes(){
        return this.levelBiomes;
    }

    public long getEndTime() {
        return endTime;
    }

    public BiomeEvent getBiomeEvent(){
        return this.biomeEvent;
    }

    public boolean isBiomeEvent(BiomeEvent biomeEvent){
        return this.biomeEvent == biomeEvent;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BiomeEventInstance that = (BiomeEventInstance) o;
        return endTime == that.endTime && Objects.equals(biomeEvent, that.biomeEvent);
    }

    @Override
    public int hashCode() {
        return this.biomeEvent.hashCode();
    }
}
