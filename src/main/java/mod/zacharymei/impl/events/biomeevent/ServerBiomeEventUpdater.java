package mod.zacharymei.impl.events.biomeevent;

import mod.zacharymei.lifecycle.StageStateException;
import mod.zacharymei.lifecycle.biomeevent.StageBiomeEvent;

import java.util.Set;

public class ServerBiomeEventUpdater {

    public static void tickServer() {

        try {
            ServerBiomeEventManager manager = StageBiomeEvent.getManager();
            long serverTime = manager.getServerPort().getGameTime();
            Set<BiomeEventInstance> timeout_instances = manager.timeoutInstances(serverTime);
        }
        catch (StageStateException _) {}





    }







}
