package mod.zacharymei.impl.events.biomeevent;

import it.unimi.dsi.fastutil.objects.*;
import mod.zacharymei.lifecycle.StageStateException;
import mod.zacharymei.lifecycle.biomeevent.StageBiomeEvent;
import mod.zacharymei.port.VanillaPorts;
import mod.zacharymei.port.ModResourceKey;
import mod.zacharymei.port.biomeevent.IBiomeEventPorts;
import org.jspecify.annotations.NonNull;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

public class ServerBiomeEventManager {



    private final VanillaPorts.Server serverPort;
    private final IBiomeEventPorts.ServerBiomeEventsData data;


    private ServerBiomeEventManager(VanillaPorts.Server serverPort, IBiomeEventPorts.ServerBiomeEventsData data) {
        this.serverPort = serverPort;
        this.data = data;
    }


    public static ServerBiomeEventManager init(VanillaPorts.Server server, IBiomeEventPorts.ServerBiomeEventsData data){
        return new ServerBiomeEventManager(server,data);
    }

    public VanillaPorts.Server getServerPort() {
        return serverPort;
    }

    private BiomeEventInstance initEventDuration(BiomeEvent biomeEvent, Map<ModResourceKey.Level, Set<ModResourceKey.Biome>> levelBiomes, int durations) throws InvalidCreateException
    {
        if(biomeEvent == null || levelBiomes == null || durations <= 0) throw new InvalidCreateException("Invalid biome event");

        long endTime = serverPort.getGameTime() + serverPort.millisecondToTick(durations);

        return initEventEndTime(biomeEvent, levelBiomes, endTime);
    }

    private BiomeEventInstance initEventEndTime(BiomeEvent biomeEvent, Map<ModResourceKey.Level, Set<ModResourceKey.Biome>> levelBiomes, long endTime) throws InvalidCreateException
    {
        if(biomeEvent == null || levelBiomes == null || endTime <= 0) throw new InvalidCreateException("Invalid biome event");

        BiomeEventInstance biomeEventInstance = new BiomeEventInstance(biomeEvent);
        levelBiomes.forEach(biomeEventInstance::setLevelBiomes);
        biomeEventInstance.setEndTime(endTime);
        return biomeEventInstance;
    }

    public void startDefault(BiomeEvent biomeEvent){
       start(biomeEvent, Map.of(), biomeEvent.DEFAULT_DURATION);
    }

    public void start(BiomeEvent biomeEvent, Map<ModResourceKey.Level, Set<ModResourceKey.Biome>> levelBiomes, int durations){

        try {
            Set<ModResourceKey.Level> levelsAllowed = StageBiomeEvent.getRule().getLevelsAllowedCopy(biomeEvent);
            Set<ModResourceKey.Biome> biomesAllowed = StageBiomeEvent.getRule().getBiomesAllowedCopy(biomeEvent);

            Map<ModResourceKey.Level, Set<ModResourceKey.Biome>> filteredLevelBiomes = createFilteredLevelBiomes(levelBiomes, levelsAllowed, biomesAllowed);

            if(filteredLevelBiomes.isEmpty() && !levelBiomes.isEmpty()){
                throw new InvalidCreateException("Levels or Biomes not allowed");
            }

            BiomeEventInstance instance = initEventDuration(biomeEvent, filteredLevelBiomes, durations);
            data.add(instance);
        }
        catch (StageStateException | InvalidCreateException _){}


    }

    private static @NonNull Map<ModResourceKey.Level, Set<ModResourceKey.Biome>> createFilteredLevelBiomes(Map<ModResourceKey.Level, Set<ModResourceKey.Biome>> levelBiomes, Set<ModResourceKey.Level> levelsAllowed, Set<ModResourceKey.Biome> biomesAllowed) {
        Map<ModResourceKey.Level, Set<ModResourceKey.Biome>> filteredLevelBiomes = new Object2ObjectArrayMap<>();
        for (Map.Entry<ModResourceKey.Level, Set<ModResourceKey.Biome>> entry : levelBiomes.entrySet()) {
            if (levelsAllowed.contains(entry.getKey())){
                Set<ModResourceKey.Biome> filteredBiomes = new ObjectOpenHashSet<>();
                for (ModResourceKey.Biome b : entry.getValue()){
                    if (biomesAllowed.contains(b)){
                        filteredBiomes.add(b);
                    }
                }
                if (!filteredBiomes.isEmpty()) filteredLevelBiomes.put(entry.getKey(), filteredBiomes);
            }
        }
        return filteredLevelBiomes;
    }


    public boolean end(BiomeEventInstance instance){

        if (instance == null) return false;

        return data.remove(instance);

        // TODO Broadcast
    }

    public Set<BiomeEventInstance> getServerActiveInstances(){
        return data.getData();
    }


    public Set<BiomeEventInstance> timeoutInstances(long serverTime){
        Set<BiomeEventInstance> serverBiomeEvents = data.getData();
        Set<BiomeEventInstance> timeoutInstances = new ObjectOpenHashSet<>();
        Set<BiomeEventInstance> removedInstances = new ObjectOpenHashSet<>();
        for (BiomeEventInstance instance : serverBiomeEvents){
            if(instance.getEndTime() <= serverTime){
                timeoutInstances.add(instance);
            }
        }

        for(BiomeEventInstance instance : timeoutInstances){
            if(end(instance)){
                removedInstances.add(instance);
            };
        }

        return removedInstances;
    }

    public boolean isActiveBiomeEvent(BiomeEvent biomeEvent, ModResourceKey.Level level, ModResourceKey.Biome biome){
        for (BiomeEventInstance instance : getServerActiveInstances()){
            if (!instance.isBiomeEvent(biomeEvent)) continue;

            Map<ModResourceKey.Level, Set<ModResourceKey.Biome>> levelBiomes = instance.getLevelBiomes();
            if (levelBiomes.isEmpty()) return true;

            Set<ModResourceKey.Biome> biomes = levelBiomes.get(level);
            if (biomes != null && (biomes.isEmpty() || biomes.contains(biome))) return true;
        }
        return false;
    }




    private static void broadcast(BiomeEvent biomeEvent, int message){

    }




}
