package fr.madu59.obe.client.mixin.blockentity.chest;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;

import fr.madu59.obe.client.renderer.blockentity.ext.BlockEntityExt;
import fr.madu59.obe.client.renderer.misc.RenderModeManager;
import fr.madu59.obe.client.renderer.misc.RenderModeManager.RenderMode;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

@Mixin(EnderChestBlockEntity.class)
public abstract class EnderChestBlockEntityMixin{
    @WrapMethod(method = "lidAnimateTick", order = 2000)
    private static void obe$lidAnimateTick(final Level level, final BlockPos pos, final BlockState state, final EnderChestBlockEntity entity, Operation<Void> original) {
        original.call(level, pos, state, entity);
        
        BlockEntityExt ext = (BlockEntityExt)entity;
        if(!ext.obe$isSupported() || !ext.obe$isEnabled()) return;

        if(entity.getOpenNess(0.5f) > 0){
            RenderModeManager.setRenderModeDelayed(ext, RenderMode.ENTITY, pos);
        }
        else{
            RenderModeManager.setRenderModeDelayed(ext, RenderMode.TERRAIN, pos);
        }
    }
}
