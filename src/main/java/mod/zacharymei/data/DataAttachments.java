package mod.zacharymei.data;

import mod.zacharymei.ThingsAround;
import mod.zacharymei.base.enchantment.effect.ArtemisBlessingEffect;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.resources.Identifier;

public class DataAttachments {

    public static final AttachmentType<Integer> ARROW_TREE_COUNT = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath(ThingsAround.MOD_ID, "arrow_tree_count")
    );

    /** What an arrow shot from an Artemis Blessing bow does on hit. Set at spawn, not saved. */
    public static final AttachmentType<ArtemisBlessingEffect.ArrowData> ARTEMIS_BLESSING_ARROW = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath(ThingsAround.MOD_ID, "artemis_blessing_arrow")
    );

}
