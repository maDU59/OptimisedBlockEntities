package fr.madu59.obe.client.mixin.renderer;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher.CompiledSection;
import net.minecraft.world.level.block.entity.BlockEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import fr.madu59.obe.client.renderer.blockentity.SpecialBlockEntityRenderingManager;
import fr.madu59.obe.client.renderer.blockentity.ext.BlockEntityExt;
import fr.madu59.obe.client.renderer.misc.RenderModeManager;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

@Mixin(value = LevelRenderer.class, priority = 1001) //We don't want to prevent sodium from injecting here
public abstract class LevelRendererMixin {

    @WrapOperation(
        method = "renderBlockEntities",
        at = @At(
            value = "INVOKE", 
            target = "Lnet/minecraft/client/renderer/chunk/SectionRenderDispatcher$CompiledSection;getRenderableBlockEntities()Ljava/util/List;"
        ),
        require = 0
    )
    private <T extends CompiledSection> List<BlockEntity> obe$redirectGetRenderableBlockEntities(T sectionMeshInstance, Operation<List<BlockEntity>> original) {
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
}
