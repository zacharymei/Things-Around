package mod.zacharymei.codec.biomeevent;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import mod.zacharymei.port.ModResourceKey;
import mod.zacharymei.port.biomeevent.ServerBiomeEventDataAdapter;
import mod.zacharymei.impl.events.biomeevent.BiomeEvent;
import mod.zacharymei.impl.events.biomeevent.BiomeEventInstance;
import mod.zacharymei.impl.events.biomeevent.ModBiomeEvents;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static mod.zacharymei.codec.ModResourceKeyCodec.BIOME_KEY_CODEC;
import static mod.zacharymei.codec.ModResourceKeyCodec.LEVEL_KEY_CODEC;

public class BiomeEventCodec {

    public static final Codec<BiomeEvent> BIOME_EVENT_CODEC = Codec.STRING.comapFlatMap(
            name -> ModBiomeEvents.getBiomeEvent(name)
                    .map(DataResult::success)
                    .orElseGet(() -> DataResult.error(() -> "Unknown biome event: " + name)),
            BiomeEvent::getName
    );

    // Stored as a list, decoded into a mutable set so the instance can keep merging into it.
    public static final Codec<Set<ModResourceKey.Biome>> BIOME_SET_CODEC = BIOME_KEY_CODEC.listOf().xmap(
            list -> (Set<ModResourceKey.Biome>) new ObjectOpenHashSet<>(list),
            List::copyOf
    );

    // { "minecraft:overworld": ["minecraft:plains", ...], ... }
    public static final Codec<Map<ModResourceKey.Level, Set<ModResourceKey.Biome>>> LEVEL_BIOMES_CODEC =
            Codec.unboundedMap(LEVEL_KEY_CODEC, BIOME_SET_CODEC);

    public static final Codec<BiomeEventInstance> BIOME_EVENT_INSTANCE_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BIOME_EVENT_CODEC.fieldOf("biome_event").forGetter(BiomeEventInstance::getBiomeEvent),
            LEVEL_BIOMES_CODEC.optionalFieldOf("level_biomes", Map.of()).forGetter(BiomeEventInstance::getLevelBiomes),
            Codec.LONG.fieldOf("end_time").forGetter(BiomeEventInstance::getEndTime)
    ).apply(instance, BiomeEventInstance::reform));

    public static final Codec<ServerBiomeEventDataAdapter> SERVER_BIOME_EVENT_DATA_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BIOME_EVENT_INSTANCE_CODEC.listOf().optionalFieldOf("server_biome_events", List.of()).forGetter(d -> List.copyOf(d.getData()))
    ).apply(instance, ServerBiomeEventDataAdapter::reform));

}
