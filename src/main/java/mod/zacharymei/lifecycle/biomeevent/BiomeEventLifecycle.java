package mod.zacharymei.lifecycle.biomeevent;

import mod.zacharymei.lifecycle.StageStateException;
import mod.zacharymei.impl.events.biomeevent.BiomeEvent;
import mod.zacharymei.impl.events.biomeevent.ServerBiomeEventRule;
import mod.zacharymei.port.ModResourceKey;
import mod.zacharymei.port.VanillaPorts;
import mod.zacharymei.port.biomeevent.IBiomeEventPorts;
import mod.zacharymei.impl.events.biomeevent.ModBiomeEvents;
import mod.zacharymei.impl.events.biomeevent.ServerBiomeEventManager;
import mod.zacharymei.port.bridge.BiomeRelated;
import mod.zacharymei.port.bridge.LevelRelated;

public abstract class BiomeEventLifecycle {

    public static void init() {
        ModBiomeEvents.init();
    }

    public static void initOnServer(VanillaPorts.Server serverPort, IBiomeEventPorts.ServerBiomeEventsData dataPort) {
        ServerBiomeEventManager manager = ServerBiomeEventManager.init(serverPort, dataPort);
        ServerBiomeEventRule rule = new ServerBiomeEventRule(serverPort);
        StageBiomeEvent.get().initStage(new StageBiomeEvent.Data(manager, rule));

        initAllowedLevelsBiomes(serverPort);
    }

    private static void initAllowedLevelsBiomes(VanillaPorts.Server serverPort){

        try {
            for (BiomeEvent be: ModBiomeEvents.getAllBiomeEvents()){

                for (ModResourceKey.Level level: LevelRelated.getAllLevels()){
                    StageBiomeEvent.getRule().addLevelAllowed(be, level);
                }

                for (ModResourceKey.Biome biome: BiomeRelated.getAllBiomes(serverPort)){
                    StageBiomeEvent.getRule().addBiomeAllowed(be, biome);
                }

            }
        } catch (StageStateException _){}

    }



    public static void cleanOnServer(){

    }


}
