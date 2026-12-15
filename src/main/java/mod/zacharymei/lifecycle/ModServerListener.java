package mod.zacharymei.lifecycle;


import com.google.auto.service.AutoService;
import mod.zacharymei.ModListener;
import mod.zacharymei.port.VanillaPorts;
import mod.zacharymei.port.adapter.ServerPort;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;

@AutoService(ModListener.class)
public class ModServerListener implements ModListener {

    public void register(){
        ServerLifecycleEvents.SERVER_STARTED.register(ModServerListener::onServerStarted);
    }


    public static void onServerStarted(MinecraftServer server) {
        StageServer.get().initStage(new StageServer.Data(server));
    }
}
