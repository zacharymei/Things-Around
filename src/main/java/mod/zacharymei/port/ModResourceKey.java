package mod.zacharymei.port;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Supplier;

public sealed interface ModResourceKey<T extends ModResourceKey<T>> permits ModResourceKey.Level, ModResourceKey.Biome{

    String namespace();
    String name();

    private static <T extends ModResourceKey<T>> T of(Identifier identifier, BiFunction<String, String, T> constructor){
        return constructor.apply(identifier.getNamespace(), identifier.getPath());
    }

    private static boolean is(ModResourceKey<?> key, Identifier identifier){
        return identifier.getNamespace().equals(key.namespace()) && identifier.getPath().equals(key.name());
    }


    record Level(String namespace, String name) implements ModResourceKey<ModResourceKey.Level>{

        public Level {
            Objects.requireNonNull(namespace);
            Objects.requireNonNull(name);
        }

        public static ModResourceKey.Level of(ServerLevel serverLevel){
            return ModResourceKey.of(serverLevel.dimension().identifier(), ModResourceKey.Level::new);
        }

        public static ModResourceKey.Level of(ResourceKey<net.minecraft.world.level.Level> key){
            return ModResourceKey.of(key.identifier(), ModResourceKey.Level::new);

        }


        public boolean is(ResourceKey<net.minecraft.world.level.Level> key){
            return ModResourceKey.is(this, key.identifier());
        }





    }

    record Biome(String namespace, String name) implements ModResourceKey<ModResourceKey.Biome>{

        public Biome {
            Objects.requireNonNull(namespace);
            Objects.requireNonNull(name);
        }

        public static Optional<ModResourceKey.Biome> of(Holder<net.minecraft.world.level.biome.Biome> holder){
            return holder.unwrapKey().flatMap(k-> Optional.of(ModResourceKey.of(k.identifier(), Biome::new)));
        }



        public boolean is(ResourceKey<net.minecraft.world.level.biome.Biome> key){
            return ModResourceKey.is(this, key.identifier());
        }

        public boolean is(Holder<net.minecraft.world.level.biome.Biome> holder){
            if (holder.unwrapKey().isEmpty()) return false;
            Identifier identifier = holder.unwrapKey().get().identifier();
            return ModResourceKey.is(this, identifier);
        }





    }



}
