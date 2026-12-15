package mod.zacharymei.port.biomeevent;

import mod.zacharymei.impl.events.biomeevent.BiomeEventInstance;

import java.util.Set;

public interface IBiomeEventPorts {

    interface ServerBiomeEventsData {
        Set<BiomeEventInstance> getData();
        boolean add(BiomeEventInstance instance);
        boolean remove(BiomeEventInstance instance);
    }

    interface Updater {
        void tickServer();
    }

}
