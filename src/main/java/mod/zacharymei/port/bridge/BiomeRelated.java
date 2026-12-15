package mod.zacharymei.port.bridge;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import mod.zacharymei.lifecycle.StageStateException;
import mod.zacharymei.lifecycle.StageServer;
import mod.zacharymei.port.ModResourceKey;
import mod.zacharymei.port.VanillaPorts;

import java.util.Set;

public class BiomeRelated {

    public static Set<ModResourceKey.Biome> getLevelBiomes(ModResourceKey.Level level) {

        Set<ModResourceKey.Biome> result_keys = new ObjectOpenHashSet<>();

        try {
            StageServer.getServer().getAllLevels().forEach(serverLevel -> {
                if (level.is(serverLevel.dimension())) {
                    serverLevel.getChunkSource().getGenerator().getBiomeSource().possibleBiomes().forEach(holder -> {
                        ModResourceKey.Biome.of(holder).ifPresent(result_keys::add);
                    });
                }
            });
        }
        catch (StageStateException _){}


        return result_keys;
    }


    public static Set<ModResourceKey.Biome> getAllBiomes(VanillaPorts.Server serverPort){
        Set<ModResourceKey.Biome> result_keys = new ObjectOpenHashSet<>();

        try {
            StageServer.getServer().getAllLevels().forEach(serverLevel->{

                serverLevel.getChunkSource().getGenerator().getBiomeSource().possibleBiomes().forEach(holder->{
                    ModResourceKey.Biome.of(holder).ifPresent(result_keys::add);
                });

            });
        }catch (StageStateException _){}




        return result_keys;

    }
}
