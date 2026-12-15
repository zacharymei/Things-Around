package mod.zacharymei.port;

import net.minecraft.server.MinecraftServer;

public interface VanillaPorts {

    interface GameClock {
        long getGameTime();
        float getTickRate();
        long millisecondToTick(int millisecond);
    }

    interface Server extends GameClock{

    }

}
