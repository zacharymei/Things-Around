package mod.zacharymei.impl.events.biomeevent;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import mod.zacharymei.port.ModResourceKey;

import java.util.*;
import java.util.stream.Collectors;

public abstract class BiomeEvent {

    public final int DEFAULT_DURATION = 20000;

    public final String MOD_ID;

    protected BiomeEvent(String MOD_ID) {
        this.MOD_ID = MOD_ID;
    }

    protected abstract void init();

    protected void cleanup(){};


    public final String getName(){
        return ModBiomeEvents.getEnum(this).name();
    };

    public final String getID(){
        return String.join(".", MOD_ID, getName());
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        return o instanceof BiomeEvent && this.getName().equals(((BiomeEvent) o).getName());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getID());
    }





}
