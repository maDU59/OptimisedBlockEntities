package fr.madu59.obe.client.mixin.blockentity.renderers;

import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;

import fr.madu59.obe.client.compat.signs.ModdedSignsDetection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BlockEntityRenderDispatcher.class)
public class BlockEntityRenderDispatcherMixin {
    @Inject(
        method = "onResourceManagerReload",
        at = @At("RETURN")
    )
    private void obe$onResourceManagerReload(CallbackInfo ci) {
        ModdedSignsDetection.init();
    }
}
