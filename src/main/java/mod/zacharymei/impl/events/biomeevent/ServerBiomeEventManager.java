package mod.zacharymei.impl.events.biomeevent;

import it.unimi.dsi.fastutil.objects.*;
import mod.zacharymei.adapter.IVanillaServerPorts;
import mod.zacharymei.adapter.ModResourceKey;
import mod.zacharymei.adapter.biomeevent.IBiomeEventPorts;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class ServerBiomeEventManager {

    public final ServerBiomeEventUpdater updater;

    private final IVanillaServerPorts.Server server;
    private final IBiomeEventPorts.ServerBiomeEventsData data;

    private static ServerBiomeEventManager manager;

    private ServerBiomeEventManager(IVanillaServerPorts.Server server,  IBiomeEventPorts.ServerBiomeEventsData data) {
        this.server = server;
        this.data = data;
        this.updater = new ServerBiomeEventUpdater(this, server);
    }

    public static ServerBiomeEventManager getManager(){
        return manager;
    }

    public static ServerBiomeEventManager init(IVanillaServerPorts.Server server,  IBiomeEventPorts.ServerBiomeEventsData data){
        return manager = new ServerBiomeEventManager(server,data);
    }

    public static void clean(){
        manager = null;
    }

    private Optional<BiomeEventInstance> initEventDuration(BiomeEvent biomeEvent, Set<ModResourceKey.Level> levels, Set<ModResourceKey.Biome> biomes, int durations)
    {
        if(levels == null || biomes == null || durations <= 0) return Optional.empty();
        BiomeEventInstance biomeEventInstance = new BiomeEventInstance(biomeEvent).setLevels(levels).setBiomes(biomes);
        long endTime = server.getGameTime() + server.millisecondToTick(durations);
        biomeEventInstance.setEndTime(endTime);

        return Optional.of(biomeEventInstance);
    }

    private Optional<BiomeEventInstance> initEventEndTime(BiomeEvent biomeEvent, Set<ModResourceKey.Level> levels, Set<ModResourceKey.Biome> biomes, long endTime)
    {
        if(levels == null || biomes == null || endTime <= 0) return Optional.empty();
        BiomeEventInstance biomeEventInstance = new BiomeEventInstance(biomeEvent).setLevels(levels).setBiomes(biomes).setEndTime(endTime);
        return Optional.of(biomeEventInstance);
    }

    public void startDefault(BiomeEvent biomeEvent){
       start(biomeEvent, Set.of(), Set.of(), biomeEvent.DEFAULT_DURATION);
    }

    public void start(BiomeEvent biomeEvent, Set<ModResourceKey.Level> levels, Set<ModResourceKey.Biome> biomes, int durations){

        if (!biomeEvent.LEVELS_ALLOWED.isEmpty()) levels.removeIf(Predicate.not(biomeEvent.LEVELS_ALLOWED::contains));
        if (!biomeEvent.BIOMES_ALLOWED.isEmpty()) biomes.removeIf(Predicate.not(biomeEvent.BIOMES_ALLOWED::contains));

        Optional<BiomeEventInstance> instance = initEventDuration(biomeEvent, levels, biomes, durations);
        instance.ifPresent(data::add);
        instance.ifPresent(ins->{
            ins.getBiomeEvent().addActive(ins);
        });
    }

    public void endInstance(BiomeEventInstance instance){

        if (instance == null) return;

        data.remove(instance);
        instance.getBiomeEvent().removeActive(instance);

        // TODO Broadcast
    }

    protected IBiomeEventPorts.ServerBiomeEventsData getData(){
        return data;
    }

    public Set<BiomeEventInstance> getServerActiveInstances(){
        return data.getData();
    }


    public Set<BiomeEventInstance> getTimeoutInstances(long serverTime){
        Set<BiomeEventInstance> serverBiomeEvents = data.getData();
        Set<BiomeEventInstance> timeoutInstances = new ObjectOpenHashSet<>();
        Set<BiomeEventInstance> removedInstances = new ObjectOpenHashSet<>();
        for (BiomeEventInstance instance : serverBiomeEvents){
            if(instance.getEndTime() <= serverTime){
                timeoutInstances.add(instance);
            }
        }

        for(BiomeEventInstance instance : timeoutInstances){
            if(data.remove(instance)){
                removedInstances.add(instance);
            };
        }

        return removedInstances;
    }

    public void reformActiveStates(){
        for(BiomeEventInstance instance : data.getData()){
            instance.getBiomeEvent().addActive(instance);
        }
    }


    private static void broadcast(BiomeEvent biomeEvent, int message){

    }




}
