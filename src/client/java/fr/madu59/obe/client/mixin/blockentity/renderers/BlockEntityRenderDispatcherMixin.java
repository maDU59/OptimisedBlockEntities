package fr.madu59.obe.client.mixin.blockentity.renderers;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.server.packs.resources.ResourceManager;

import fr.madu59.obe.client.compat.signs.ModdedSignsDetection;
import org.spongepowered.asm.mixin.Mixin;

import fr.madu59.obe.client.resources.ResourceUtil;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

@Mixin(BlockEntityRenderDispatcher.class)
public class BlockEntityRenderDispatcherMixin {
    @WrapMethod(method = "onResourceManagerReload")
    public void obe$onResourceManagerReload(ResourceManager resourceManager, Operation<Void> original) {
        original.call(resourceManager);
        ModdedSignsDetection.init();
        if(Minecraft.getInstance().level != null) {
            ResourceUtil.clearCache();
        }
    }
}
