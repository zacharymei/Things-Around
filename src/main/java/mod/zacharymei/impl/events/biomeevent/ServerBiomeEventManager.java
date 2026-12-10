package mod.zacharymei.impl.events.biomeevent;

import it.unimi.dsi.fastutil.objects.*;
import mod.zacharymei.lifecycle.StageStateException;
import mod.zacharymei.lifecycle.biomeevent.StageBiomeEvent;
import mod.zacharymei.port.VanillaPorts;
import mod.zacharymei.port.ModResourceKey;
import mod.zacharymei.port.biomeevent.IBiomeEventPorts;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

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
            Set<ModResourceKey.Level> levelsAllowed = StageBiomeEvent.getRule().getLevelsAllowed(biomeEvent);
            Set<ModResourceKey.Biome> biomesAllowed = StageBiomeEvent.getRule().getBiomesAllowed(biomeEvent);
            levelBiomes.keySet().removeIf(level -> !levelsAllowed.contains(level));
            levelBiomes.values().forEach(biomes -> biomes.removeIf(biome -> !biomesAllowed.contains(biome)));

            BiomeEventInstance instance = initEventDuration(biomeEvent, levelBiomes, durations);
            data.add(instance);
        }
        catch (StageStateException | InvalidCreateException _){}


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
        Set<BiomeEventInstance> matched_instances = getServerActiveInstances().stream()
                .filter(instance -> instance.isBiomeEvent(biomeEvent)).collect(Collectors.toSet());
        for (BiomeEventInstance instance: matched_instances){
            Map<ModResourceKey.Level, Set<ModResourceKey.Biome>> levelBiomes = instance.getLevelBiomes();
            if (levelBiomes.isEmpty()) return true;
            return levelBiomes.containsKey(level) && (levelBiomes.get(level).contains(biome) || levelBiomes.get(level).isEmpty());
        }
        return false;
    }




    private static void broadcast(BiomeEvent biomeEvent, int message){

    }




}
