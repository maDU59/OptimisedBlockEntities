package fr.madu59.obe.client.mixin.renderer.compat.sodium;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockOcclusionCache;

import fr.madu59.obe.client.config.SettingsManager;
import fr.madu59.obe.client.renderer.blockentity.ext.BlockEntityExt;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

@Mixin(value = BlockOcclusionCache.class, remap = false)
public class BlockOcclusionCacheMixin {

    @WrapOperation(method = "shouldDrawSide",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockState;skipRendering(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Z",
                    remap = true))
    private boolean obe$bakedShulkerOccludes(BlockState instance, BlockState neighborState, Direction facing, Operation<Boolean> original, @Local(ordinal = 0) BlockPos.MutableBlockPos neighborPos, @Local(argsOnly = true) BlockGetter level) {
        if (original.call(instance, neighborState, facing)) return true;

        if(!SettingsManager.MOD_TOGGLE.getValue() || !SettingsManager.OPTIMISED_SHULKER_BOXES.getValue() || !SettingsManager.SHULKER_BOX_BLOCK_STATE_CULLING.getValue() || !(neighborState.getBlock() instanceof ShulkerBoxBlock)) return false;
        BlockEntity be = level.getBlockEntity(neighborPos);
        if ((be instanceof ShulkerBoxBlockEntity shulker && shulker.isClosed() && ((BlockEntityExt)be).obe$isEnabled() && ((BlockEntityExt)be).obe$isSupported() && !((BlockEntityExt)be).obe$forceEntity()) || be == null){
            return true;
        }
        return false;
    }
}
