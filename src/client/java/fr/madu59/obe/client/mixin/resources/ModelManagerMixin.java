package fr.madu59.obe.client.mixin.resources;

import net.minecraft.client.resources.model.ModelManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import fr.madu59.obe.client.compat.blacklist.Blacklist;

@Mixin(ModelManager.class)
public abstract class ModelManagerMixin {

    @Inject(
        method = "apply",
        at = @At("TAIL")
    )
    private void obe$onTextureReloadComplete(CallbackInfo ci) {
        Blacklist.load();
    }
}
