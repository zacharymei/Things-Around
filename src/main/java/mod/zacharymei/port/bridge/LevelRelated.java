package mod.zacharymei.port.bridge;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import mod.zacharymei.lifecycle.StageStateException;
import mod.zacharymei.lifecycle.StageServer;
import mod.zacharymei.port.ModResourceKey;
import mod.zacharymei.port.VanillaPorts;
import net.minecraft.world.level.Level;

import java.util.Set;

public abstract class LevelRelated {


    public static Set<ModResourceKey.Level> getAllLevels() {
        Set<ModResourceKey.Level> keys = new ObjectOpenHashSet<>();

        try {
            StageServer.getServer().getAllLevels().forEach(serverLevel->{
                keys.add(ModResourceKey.Level.of(serverLevel));
            });
        }
        catch (StageStateException _){}

        return keys;

    }

    public static Set<ModResourceKey.Level> getAllLevels(VanillaPorts.Server serverPort) {
        return getAllLevels();
    }

    public static boolean canHaveWeather(ModResourceKey.Level key){

        try {
            return StageServer.getServer().levelKeys().stream().filter(key::is).findAny()
                    .map(StageServer.getServer()::getLevel)
                    .map(Level::canHaveWeather).orElse(false);
        }
        catch (StageStateException _){}

        return false;

    }
}
