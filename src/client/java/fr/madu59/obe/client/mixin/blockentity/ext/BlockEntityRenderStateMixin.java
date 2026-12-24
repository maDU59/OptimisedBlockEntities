package fr.madu59.obe.client.mixin.blockentity.ext;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import fr.madu59.obe.client.renderer.blockentity.ext.BlockEntityRenderStateExt;

@Mixin(BlockEntityRenderState.class)
public abstract class BlockEntityRenderStateMixin implements BlockEntityRenderStateExt {
    @Unique private boolean isBaked = false;

    @Override public void obe$isBaked(boolean isBaked) { this.isBaked = isBaked; }
    @Override public boolean obe$isBaked() { return isBaked; }
}
