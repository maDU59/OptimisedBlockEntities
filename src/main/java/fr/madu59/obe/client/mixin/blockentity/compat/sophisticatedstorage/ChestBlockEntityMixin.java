package fr.madu59.obe.client.mixin.blockentity.compat.sophisticatedstorage;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import fr.madu59.obe.client.renderer.blockentity.ext.BlockEntityExt;
import fr.madu59.obe.client.renderer.misc.RenderModeManager;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.p3pp3rf1y.sophisticatedstorage.block.ChestBlockEntity;

@Pseudo
@Mixin(value = ChestBlockEntity.class, remap = false)
public abstract class ChestBlockEntityMixin {
    @WrapMethod(method = "lidAnimateTick", order = 2000)
    private static void obe$lidAnimateTick(ChestBlockEntity be, Operation<Void> original) {
        original.call(be);

        BlockEntityExt ext = (BlockEntityExt)be;
        if(!ext.obe$isSupported() || !ext.obe$isEnabled()) return;

        if(be.getOpenNess(0.5f) > 0.0001){
            RenderModeManager.setRenderModeDelayed(be, RenderModeManager.RenderMode.ENTITY, be.getBlockPos());
        }
        else{
            RenderModeManager.setRenderModeDelayed(be, RenderModeManager.RenderMode.TERRAIN, be.getBlockPos());
        }
    }
}
