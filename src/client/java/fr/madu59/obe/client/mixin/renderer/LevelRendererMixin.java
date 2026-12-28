package fr.madu59.obe.client.mixin.renderer;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.renderer.chunk.SectionMesh;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.Cushion;
import net.minecraft.world.level.block.entity.BlockEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import fr.madu59.obe.client.config.SettingsManager;
import fr.madu59.obe.client.renderer.blockentity.SpecialBlockEntityRenderingManager;
import fr.madu59.obe.client.renderer.blockentity.ext.BlockEntityExt;
import fr.madu59.obe.client.renderer.entity.ext.EntityExt;
import fr.madu59.obe.client.renderer.misc.RenderModeManager;
import fr.madu59.obe.client.renderer.misc.RenderModeManager.RenderMode;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

@Mixin(LevelExtractor.class)
public abstract class LevelRendererMixin {

    @WrapOperation(
        method = "extractVisibleBlockEntities",
        at = @At(
            value = "INVOKE", 
            target = "Lnet/minecraft/client/renderer/chunk/SectionMesh;getRenderableBlockEntities()Ljava/util/List;"
        )
    )
    private <T extends SectionMesh> List<BlockEntity> obe$redirectGetRenderableBlockEntities(T sectionMeshInstance, Operation<List<BlockEntity>> original) {
        List<BlockEntity> list = original.call(sectionMeshInstance);

        if (list == null || list.isEmpty())  return list;

        List<BlockEntity> res = new ArrayList<>();

        for (int i = list.size() - 1; i >= 0; i--) {
            if (list.get(i) instanceof BlockEntityExt ext){
                if(ext.obe$isEnabled() && (!RenderModeManager.shouldRenderEntity(ext) || SpecialBlockEntityRenderingManager.shouldSkipRendering((BlockEntity)ext))){
                    continue;
                }
            }
            res.add(list.get(i));
        }

        return res;
    }

    @Inject(
        method = "isEntityVisible",
        at = @At("HEAD"),
        cancellable = true
    )
    private void obe$shouldRenderEntity(CallbackInfoReturnable<Boolean> cir, @Local Entity entity) {
        if(entity instanceof EntityExt ext && ext.obe$isSupported()){
            boolean modToggle = SettingsManager.MOD_TOGGLE.getValue();
            if(entity instanceof Cushion) ext.obe$isEnabled(SettingsManager.OPTIMISED_CUSHIONS.getValue() && modToggle);
            if(ext.obe$isEnabled() && ext.obe$renderMode() == RenderMode.TERRAIN && !entity.shouldShowName()){
                cir.setReturnValue(false);
            }
        }
    }
}
