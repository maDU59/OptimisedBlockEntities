package fr.madu59.obe.client.api.blockentity;

import java.util.function.Consumer;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.block.entity.BlockEntity;

import fr.madu59.obe.client.model.bakery.ModelBaker;
import fr.madu59.obe.client.registry.ModelKeyRegistry;
import fr.madu59.obe.client.renderer.blockentity.ext.BlockEntityExt;

public class BlockEntityAPI {

    /**
     * Adds a special renderer to a block entity
     * @param be The block entity to which a special renderer must be added
     * @since 1.1.21
     */
    public static void addSpecialRenderer(BlockEntity be){
        if(be instanceof BlockEntityExt ext) ext.obe$hasSpecialRenderer(true);
    }

    /**
     * Updates the modelPart of a block entity if it has a modelPart key registered
     * @param be The block entity for which to update the modelPart
     * @since 2.0.0
     */
    public static void updateModel(BlockEntity be){
        if (be.getLevel() == null || !be.getLevel().isClientSide()) return;

        BlockEntityExt ext = (BlockEntityExt) (Object) be;
        if(ext.obe$isDummy() || !ext.obe$isSupported()) return;

        if(ModelKeyRegistry.getKey(be.getType()) != null) {
            ModelBaker.updateModel(ext, null);
        }
    }

    /**
     * Updates the modelPart of a block entity if it has a modelPart key registered
     * @param be The block entity for which to update the modelPart
     * @param onUpdate The consumer to call when and if the modelPart is updated
     * @since 2.0.0
     */
    public static void updateModel(BlockEntity be, Consumer<BlockEntity> onUpdate){
        if (!(be.getLevel() instanceof ClientLevel)) return;

        BlockEntityExt ext = (BlockEntityExt) (Object) be;
        if(ext.obe$isDummy()) return;

        if(ModelKeyRegistry.getKey(be.getType()) != null) {
            ModelBaker.updateModel(ext, onUpdate);
        }
    }
}
