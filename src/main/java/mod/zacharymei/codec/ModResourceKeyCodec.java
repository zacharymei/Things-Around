package mod.zacharymei.codec;

import com.mojang.serialization.Codec;
import mod.zacharymei.port.ModResourceKey;
import net.minecraft.resources.Identifier;

public class ModResourceKeyCodec {

    public static final Codec<ModResourceKey.Level> LEVEL_KEY_CODEC = Identifier.CODEC.xmap(
            id -> new ModResourceKey.Level(id.getNamespace(), id.getPath()),
            key -> Identifier.fromNamespaceAndPath(key.namespace(), key.name())
    );

    public static final Codec<ModResourceKey.Biome> BIOME_KEY_CODEC = Identifier.CODEC.xmap(
            id -> new ModResourceKey.Biome(id.getNamespace(), id.getPath()),
            key -> Identifier.fromNamespaceAndPath(key.namespace(), key.name())
    );

}
