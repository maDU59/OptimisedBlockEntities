package fr.madu59.obe.client.mixin.entity.ext;

import net.minecraft.client.renderer.entity.state.EntityRenderState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import fr.madu59.obe.client.renderer.entity.ext.EntityRenderStateExt;

@Mixin(EntityRenderState.class)
public abstract class EntityRenderStateMixin implements EntityRenderStateExt {
    @Unique private boolean isBaked = false;

    @Override public void obe$isBaked(boolean isBaked) { this.isBaked = isBaked; }
    @Override public boolean obe$isBaked() { return isBaked; }
}
