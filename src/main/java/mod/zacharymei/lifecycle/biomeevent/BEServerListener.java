package mod.zacharymei.lifecycle.biomeevent;

import com.google.auto.service.AutoService;
import mod.zacharymei.ModListener;
import mod.zacharymei.port.VanillaPorts;
import mod.zacharymei.port.biomeevent.IBiomeEventPorts;
import mod.zacharymei.port.biomeevent.ServerBiomeEventDataAdapter;
import mod.zacharymei.port.adapter.ServerPort;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;

@AutoService(ModListener.class)
public class BEServerListener implements ModListener {

    @Override
    public void register() {
        ServerLifecycleEvents.SERVER_STARTED.register(BEServerListener::initOnServer);
        ServerLifecycleEvents.SERVER_STOPPED.register(BEServerListener::cleanOnServer);
    }



    private static void initOnServer(MinecraftServer server){
        VanillaPorts.Server serverPort = new ServerPort(server);
        IBiomeEventPorts.ServerBiomeEventsData dataPort = server.getDataStorage().computeIfAbsent(ServerBiomeEventDataAdapter.TYPE);

        BiomeEventLifecycle.initOnServer(serverPort, dataPort);

    }

    private static void cleanOnServer(MinecraftServer server){
        BiomeEventLifecycle.cleanOnServer();
    }







}
