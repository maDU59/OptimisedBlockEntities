package fr.madu59.obe.client.renderer.blockentity.ext;

import net.minecraft.world.level.block.entity.BlockEntity;

public interface BlockEntityRenderStateExt {
    void blockEntity(BlockEntity blockEntity);
    BlockEntity blockEntity();

    void isBaked(boolean isBaked);
    boolean isBaked();
}
