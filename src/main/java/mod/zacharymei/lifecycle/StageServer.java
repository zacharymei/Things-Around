package mod.zacharymei.lifecycle;

import mod.zacharymei.port.VanillaPorts;
import net.minecraft.server.MinecraftServer;

public class StageServer implements ModStage<StageServer.Data> {

    private static MinecraftServer server;


    public static MinecraftServer getServer() throws StageStateException {
        Instance.INSTANCE.checkState("server");
        return server;
    }


    private static void setServer(MinecraftServer server) {
        StageServer.server = server;
    }


    @Override
    public void initStage(Data data) {
        setServer(data.server);
    }

    @Override
    public boolean isReady() {
        return server != null;
    }

    public static StageServer get() {
        return Instance.INSTANCE;
    }


    public record Data(MinecraftServer server){}

    private static class Instance{
        private static final StageServer INSTANCE = new StageServer();
    }

}
