package fr.madu59.obe.client.mixin.renderer.compat.embeddium;

import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import org.embeddedt.embeddium.api.render.chunk.BlockRenderContext;
import org.embeddedt.embeddium.impl.render.chunk.compile.tasks.ChunkBuilderMeshingTask;
import org.embeddedt.embeddium.impl.world.WorldSlice;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;

import fr.madu59.obe.client.renderer.blockentity.ext.BlockEntityExt;
import fr.madu59.obe.client.renderer.misc.RenderModeManager.RenderMode;
import fr.madu59.obe.client.util.meshing.SectionMeshingUtil;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

@Pseudo
@Mixin(value = ChunkBuilderMeshingTask.class, remap = false)
public abstract class ChunkBuilderMeshingTaskMixin {

    @Unique private SectionPos sectionPos;

    @WrapOperation(method = "execute", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getRenderShape()Lnet/minecraft/world/level/block/RenderShape;", ordinal = 1))
    private RenderShape obe$getRenderShape(BlockState state, Operation<RenderShape> original, @Share("be") LocalRef<BlockEntity> beRef, @Local WorldSlice slice, @Local(ordinal = 0) MutableBlockPos pos){
        RenderShape renderShape = original.call(state);
        if(state.hasBlockEntity()){
            if(sectionPos == null){
                sectionPos = SectionPos.of(pos);
            }
            BlockEntity be = slice.getBlockEntity(pos);
            beRef.set(be);
            return SectionMeshingUtil.getCorrectedRenderShape(state, be, sectionPos, renderShape);
        }
        else return renderShape;
    }

    @ModifyArg(
            method = "execute",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/embeddedt/embeddium/impl/render/chunk/compile/pipeline/BlockRenderer;renderModel(Lorg/embeddedt/embeddium/api/render/chunk/BlockRenderContext;Lorg/embeddedt/embeddium/impl/render/chunk/compile/ChunkBuildBuffers;)V"
            ),
            index = 0
    )
    public BlockRenderContext obe$wrapRenderModel(BlockRenderContext originalContext, @Share("be") LocalRef<BlockEntity> beRef, @Local(ordinal = 1) MutableBlockPos originPos) {
        BakedModel model = SectionMeshingUtil.getCorrectedModel(originalContext.state(), beRef.get(), originalContext.model());
        originalContext.update(originalContext.pos(), originPos, originalContext.state(), model, originalContext.seed(), originalContext.modelData(), originalContext.renderLayer());
        return originalContext;
    }

    @WrapOperation(
            method = "execute",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/blockentity/BlockEntityRenderDispatcher;getRenderer(Lnet/minecraft/world/level/block/entity/BlockEntity;)Lnet/minecraft/client/renderer/blockentity/BlockEntityRenderer;"
            )
    )
    private BlockEntityRenderer<BlockEntity> obe$wrapShouldRender(BlockEntityRenderDispatcher instance, BlockEntity be, Operation<BlockEntityRenderer<BlockEntity>> original) {
        BlockEntityExt ext = (BlockEntityExt) be;
        if(ext != null && ext.obe$isEnabled() && (!(ext.obe$forceEntity() || !ext.obe$isSupported() || ext.obe$renderModeDelayed() == RenderMode.ENTITY || ext.obe$renderBoth()) || ext.obe$shouldSkipRendering())) {
            return null;
        }
        return original.call(instance, be);
    }
}
