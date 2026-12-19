package fr.madu59.obe.client.mixin.blockentity.renderers.bell;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.sugar.Local;

import fr.madu59.obe.client.renderer.blockentity.ext.BlockEntityRenderStateExt;
import fr.madu59.obe.client.renderer.misc.RenderModeManager;
import net.minecraft.client.renderer.blockentity.BellRenderer;
import net.minecraft.client.renderer.blockentity.state.BellRenderState;
import net.minecraft.world.level.block.entity.BellBlockEntity;

@Mixin(BellRenderer.class)
public abstract class BellRendererMixin {
    @Inject(method = "submit", at = @At("HEAD"), cancellable = true)
    public void obe$cancelSubmit(CallbackInfo ci, @Local BellRenderState state){
        if(((BlockEntityRenderStateExt)state).obe$isBaked()) ci.cancel();
    }

    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    public void obe$cancelExtract(CallbackInfo ci, @Local BellRenderState state, @Local BellBlockEntity be){
        boolean isBaked = RenderModeManager.isBaked(be);
        ((BlockEntityRenderStateExt)state).obe$isBaked(isBaked);
        if(isBaked) ci.cancel();
    }
}
