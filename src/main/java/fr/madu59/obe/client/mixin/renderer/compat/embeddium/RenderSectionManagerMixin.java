package fr.madu59.obe.client.mixin.renderer.compat.embeddium;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fr.madu59.obe.client.chunk.ChunkTaskHolder;
import org.embeddedt.embeddium.impl.render.chunk.RenderSection;
import org.embeddedt.embeddium.impl.render.chunk.RenderSectionManager;
import org.embeddedt.embeddium.impl.render.chunk.data.BuiltSectionInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(value = RenderSectionManager.class, remap = false)
public abstract class RenderSectionManagerMixin {
    @WrapOperation(method = "processChunkBuildResults", at = @At(value = "INVOKE", target = "Lorg/embeddedt/embeddium/impl/render/chunk/RenderSectionManager;updateSectionInfo(Lorg/embeddedt/embeddium/impl/render/chunk/RenderSection;Lorg/embeddedt/embeddium/impl/render/chunk/data/BuiltSectionInfo;)V"))
    private void obe$wrapProcessChunkBuildResults(RenderSectionManager instance, RenderSection section, BuiltSectionInfo info, Operation<Void> original) {
        ChunkTaskHolder.executeTasks(section.getPosition());
        original.call(instance, section, info);
    }
}
