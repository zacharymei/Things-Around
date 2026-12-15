package mod.zacharymei.port.adapter;

import mod.zacharymei.port.VanillaPorts;
import net.minecraft.server.MinecraftServer;

public class ServerPort implements VanillaPorts.Server {

    private final MinecraftServer server;

    public ServerPort(MinecraftServer server) {
        this.server = server;
    }


    @Override
    public long getGameTime() {
        return server.overworld().getGameTime();
    }

    @Override
    public float getTickRate() {
        return server.tickRateManager().tickrate();
    }

    @Override
    public long millisecondToTick(int millisecond) {
        return (long) (getTickRate() * millisecond / 1000f);
    }

}
