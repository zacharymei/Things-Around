package mod.zacharymei.port.biomeevent;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import mod.zacharymei.ThingsAround;
import mod.zacharymei.codec.biomeevent.BiomeEventCodec;
import mod.zacharymei.impl.events.biomeevent.BiomeEventInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.List;
import java.util.Set;

public class ServerBiomeEventDataAdapter extends SavedData implements IBiomeEventPorts.ServerBiomeEventsData {



    public static final SavedDataType<ServerBiomeEventDataAdapter> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(ThingsAround.MOD_ID, "server_biome_event_instances"),
            ServerBiomeEventDataAdapter::new,
            BiomeEventCodec.SERVER_BIOME_EVENT_DATA_CODEC,
            null
    );

    private final Set<BiomeEventInstance> serverBiomeEvents = new ObjectOpenHashSet<>();

    public ServerBiomeEventDataAdapter() {

    }

    public static ServerBiomeEventDataAdapter reform(List<BiomeEventInstance> instances){
        ServerBiomeEventDataAdapter data = new ServerBiomeEventDataAdapter();
        data.serverBiomeEvents.addAll(instances);
        return data;
    }

    @Override
    public Set<BiomeEventInstance> getData(){
        return serverBiomeEvents;
    }

    @Override
    public boolean add(BiomeEventInstance instance){
        boolean bl = serverBiomeEvents.add(instance);
        if (bl) setDirty();
        return bl;
    }

    @Override
    public boolean remove(BiomeEventInstance instance){
        boolean bl = serverBiomeEvents.remove(instance);
        if (bl) setDirty();
        return bl;
    }


}
