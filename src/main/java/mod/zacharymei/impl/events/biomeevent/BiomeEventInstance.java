package mod.zacharymei.impl.events.biomeevent;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashBigSet;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import mod.zacharymei.adapter.ModResourceKey;
import net.minecraft.resources.Identifier;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BiomeEventInstance{





    private final BiomeEvent biomeEvent;

    private final Set<ModResourceKey.Level> levels = new ObjectOpenHashSet<>();
    private final Set<ModResourceKey.Biome> biomes = new ObjectOpenHashSet<>();;

    private long endTime;



    protected BiomeEventInstance(BiomeEvent biomeEvent){
        this.biomeEvent = biomeEvent;
    }

    public static BiomeEventInstance reform(BiomeEvent biomeEvent, Set<ModResourceKey.Level> levels, Set<ModResourceKey.Biome> biomes, long endTime){
        return new BiomeEventInstance(biomeEvent)
                .setLevels(levels)
                .setBiomes(biomes)
                .setEndTime(endTime);
    }




    public BiomeEventInstance setLevels(Set<ModResourceKey.Level> list_levels){
        levels.addAll(list_levels);
        return this;
    }

    public BiomeEventInstance setBiomes(Set<ModResourceKey.Biome> list_biomes){
        biomes.addAll(list_biomes);
        return this;
    }

    public BiomeEventInstance setEndTime(long endTime){
        this.endTime = endTime;
        return this;
    }


    public Set<ModResourceKey.Biome> getBiomes() {return biomes;}

    public Set<ModResourceKey.Level> getLevels() {return levels;}

    public long getEndTime() {
        return endTime;
    }

    public BiomeEvent getBiomeEvent(){
        return this.biomeEvent;
    }

    public boolean isBiomeEvent(BiomeEvent biomeEvent){
        return this.biomeEvent == biomeEvent;
    }



}
