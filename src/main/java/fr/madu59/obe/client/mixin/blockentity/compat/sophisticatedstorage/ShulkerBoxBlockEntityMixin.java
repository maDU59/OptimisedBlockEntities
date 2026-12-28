package fr.madu59.obe.client.mixin.blockentity.compat.sophisticatedstorage;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import fr.madu59.obe.client.renderer.blockentity.ext.BlockEntityExt;
import fr.madu59.obe.client.renderer.misc.RenderModeManager;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.p3pp3rf1y.sophisticatedstorage.block.ShulkerBoxBlockEntity;

@Pseudo
@Mixin(value = ShulkerBoxBlockEntity.class, remap = false)
public abstract class ShulkerBoxBlockEntityMixin {

    @WrapMethod(method = "updateAnimation", order = 2000)
    private void obe$lidAnimateTick(Level level, BlockPos pos, BlockState state, Operation<Void> original) {
        original.call(level, pos, state);

        ShulkerBoxBlockEntity be = (ShulkerBoxBlockEntity)(Object)this;
        BlockEntityExt ext = (BlockEntityExt)be;

        if(!ext.obe$isSupported() || !ext.obe$isEnabled()) return;

        if(be.getAnimationStatus() != ShulkerBoxBlockEntity.AnimationStatus.CLOSED){
            RenderModeManager.setRenderModeDelayed(be, RenderModeManager.RenderMode.ENTITY, be.getBlockPos());
        }
        else{
            RenderModeManager.setRenderModeDelayed(be, RenderModeManager.RenderMode.TERRAIN, be.getBlockPos());
        }
    }
}
