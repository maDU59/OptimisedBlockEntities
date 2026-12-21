package fr.madu59.obe.client.mixin.blockentity.renderers.lectern;

import net.minecraft.client.renderer.blockentity.LecternRenderer;
import net.minecraft.world.level.block.entity.LecternBlockEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import fr.madu59.obe.client.renderer.misc.RenderModeManager;

import com.llamalad7.mixinextras.sugar.Local;

@Mixin(LecternRenderer.class)
public abstract class LecternRendererMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    public void obe$cancelSubmit(CallbackInfo ci, @Local LecternBlockEntity be){
        if(RenderModeManager.isBaked(be)) ci.cancel();
    }
}
