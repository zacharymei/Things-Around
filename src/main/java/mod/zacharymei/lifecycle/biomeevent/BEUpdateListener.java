package mod.zacharymei.lifecycle.biomeevent;

import com.google.auto.service.AutoService;
import mod.zacharymei.ModListener;
import mod.zacharymei.impl.events.biomeevent.ServerBiomeEventUpdater;
import mod.zacharymei.lifecycle.StageStateException;
import mod.zacharymei.port.biomeevent.IBiomeEventPorts;
import mod.zacharymei.impl.events.biomeevent.ServerBiomeEventManager;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import org.jspecify.annotations.NonNull;

@AutoService(ModListener.class)
public class BEUpdateListener implements ModListener {

    @Override
    public void register(){
        ServerTickEvents.END_SERVER_TICK.register(BEUpdateListener::onEndTick);
    }


    public static void onEndTick(MinecraftServer server) {
        ServerBiomeEventUpdater.tickServer();

        // TEST

        try {
            ServerLevel level = server.overworld();
            StageBiomeEvent.getManager().getServerActiveInstances().forEach(instance -> {
                level.getPlayers(p->true).forEach(p->p.sendSystemMessage(Component.literal(
                        instance.getBiomeEvent().getName() + " " + String.valueOf((level.getGameTime() - instance.getEndTime())/20)
                )));
            });
        }catch (StageStateException _){}




    }


}
