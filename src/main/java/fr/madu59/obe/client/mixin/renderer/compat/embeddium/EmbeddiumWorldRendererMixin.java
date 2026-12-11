package fr.madu59.obe.client.mixin.renderer.compat.embeddium;

import com.llamalad7.mixinextras.sugar.Local;
import fr.madu59.obe.client.renderer.blockentity.SpecialBlockEntityRenderingManager;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.embeddedt.embeddium.impl.render.EmbeddiumWorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(value = EmbeddiumWorldRenderer.class, remap = false)
public abstract class EmbeddiumWorldRendererMixin {

    @Inject(method = "renderBlockEntity", at = @At("HEAD"), cancellable = true)
    private static void obe$preventUselessExtraction(CallbackInfo ci, @Local(argsOnly = true) BlockEntity be){
        if(SpecialBlockEntityRenderingManager.shouldSkipRendering(be)){
            ci.cancel();
        }
    }
}
