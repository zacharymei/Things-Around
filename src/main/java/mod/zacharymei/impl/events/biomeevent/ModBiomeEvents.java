package mod.zacharymei.impl.events.biomeevent;

import mod.zacharymei.impl.events.biomeevent.modevents.RainyDayEvent;

import java.util.Optional;
import java.util.stream.Stream;

public enum ModBiomeEvents {

    RainyDayEvent(new RainyDayEvent());

    private final BiomeEvent biomeEvent;

    private ModBiomeEvents(BiomeEvent biomeEvent) {
        this.biomeEvent = biomeEvent;
    }

    public static void init(){}

    public BiomeEvent getBiomeEvent(){
        return this.biomeEvent;
    }

    public static Optional<BiomeEvent> getBiomeEvent(String name){

        if (name == null) return Optional.empty();

        for(ModBiomeEvents biomeEvent : ModBiomeEvents.values()){
            if(biomeEvent.name().equalsIgnoreCase(name.trim())) return Optional.of(biomeEvent.getBiomeEvent());
        }

        return Optional.empty();
    }

    public static ModBiomeEvents getEnum(BiomeEvent biomeEvent){
        return Stream.of(values()).filter(e->e.biomeEvent == biomeEvent).findAny().get();
    }

    public String toString(){
        return this.biomeEvent.getName().toLowerCase();
    }

}
