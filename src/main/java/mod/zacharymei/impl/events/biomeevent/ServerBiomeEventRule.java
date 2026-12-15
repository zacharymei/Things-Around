package mod.zacharymei.impl.events.biomeevent;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import mod.zacharymei.port.ModResourceKey;
import mod.zacharymei.port.VanillaPorts;

import java.util.EnumMap;
import java.util.Set;

public class ServerBiomeEventRule {

    private final EnumMap<ModBiomeEvents, Set<ModResourceKey.Level>> LEVELS_ALLOWED = new EnumMap<>(ModBiomeEvents.class);
    private final EnumMap<ModBiomeEvents, Set<ModResourceKey.Biome>> BIOMES_ALLOWED = new EnumMap<>(ModBiomeEvents.class);
    VanillaPorts.Server serverPort;
    public ServerBiomeEventRule(VanillaPorts.Server serverPort) {
        this.serverPort = serverPort;
    }

    public Set<ModResourceKey.Level> getLevelsAllowedCopy(BiomeEvent biomeEvent) {
        return LEVELS_ALLOWED.containsKey(ModBiomeEvents.getEnum(biomeEvent)) ?
                Set.copyOf(LEVELS_ALLOWED.get(ModBiomeEvents.getEnum(biomeEvent))) : Set.of();
    }

    public Set<ModResourceKey.Biome> getBiomesAllowedCopy(BiomeEvent biomeEvent) {
        return BIOMES_ALLOWED.containsKey(ModBiomeEvents.getEnum(biomeEvent)) ?
                Set.copyOf(BIOMES_ALLOWED.get(ModBiomeEvents.getEnum(biomeEvent))) : Set.of();
    }

    public boolean isLevelAllowed(BiomeEvent biomeEvent, ModResourceKey.Level level) {
        return LEVELS_ALLOWED.getOrDefault(ModBiomeEvents.getEnum(biomeEvent), Set.of()).contains(level);
    }

    public boolean isBiomeAllowed(BiomeEvent biomeEvent, ModResourceKey.Biome biome) {
        return BIOMES_ALLOWED.getOrDefault(ModBiomeEvents.getEnum(biomeEvent), Set.of()).contains(biome);
    }

    public void addLevelAllowed(BiomeEvent biomeEvent, ModResourceKey.Level level) {

        LEVELS_ALLOWED.computeIfAbsent(ModBiomeEvents.getEnum(biomeEvent),
                k -> new ObjectOpenHashSet<>()).add(level);

    }

    public void addBiomeAllowed(BiomeEvent biomeEvent, ModResourceKey.Biome biome) {

        BIOMES_ALLOWED.computeIfAbsent(ModBiomeEvents.getEnum(biomeEvent),
                k -> new ObjectOpenHashSet<>()).add(biome);

    }
}
