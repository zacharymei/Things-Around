package mod.zacharymei.impl.events.biomeevent;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import mod.zacharymei.adapter.IVanillaServerPorts;
import mod.zacharymei.adapter.biomeevent.IBiomeEventPorts;
import mod.zacharymei.event.ServerLevelEvent;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

import java.awt.*;
import java.util.Set;

public class ServerBiomeEventUpdater implements IBiomeEventPorts.Updater {

    private final ServerBiomeEventManager manager;
    private final IVanillaServerPorts.Server server;

    public ServerBiomeEventUpdater(ServerBiomeEventManager manager, IVanillaServerPorts.Server server) {
        this.manager = manager;
        this.server = server;
    }

    @Override
    public void tickServer() {
        long serverTime = server.getGameTime();
        Set<BiomeEventInstance> timeout_instances = manager.getTimeoutInstances(serverTime);
        if (!timeout_instances.isEmpty()){
            timeoutBiomeEventActive(timeout_instances);
        }
    }

    private void timeoutBiomeEventActive(Set<BiomeEventInstance> timeout_instances){

        for (BiomeEventInstance instance : timeout_instances){
            instance.getBiomeEvent().removeActive(instance);
        }

    }


//    public void sendUpdate(ServerLevel level, BiomeEvent biomeEvent, int message){
//        level.getPlayers(p->true).forEach(p->p.sendSystemMessage(Component.literal(biomeEvent.getName() + (message == 0 ? " end ": " start"))));
//    }




}
