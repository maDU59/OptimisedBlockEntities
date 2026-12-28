package fr.madu59.obe.client.mixin.blockentity.compat.lootr;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import fr.madu59.obe.client.renderer.blockentity.ext.BlockEntityExt;
import fr.madu59.obe.client.renderer.misc.RenderModeManager;
import fr.madu59.obe.client.renderer.misc.RenderModeManager.RenderMode;

import net.zestyblaze.lootr.block.entities.LootrChestBlockEntity;

@Pseudo
@Mixin(value = LootrChestBlockEntity.class, remap = false)
public abstract class LootrChestBlockEntityMixin {
    @Inject(method = "lootrLidAnimateTick", at = @At("HEAD"))
    private static <T extends BlockEntity> void obe$lidAnimateTick(Level level, BlockPos pos, BlockState state, T blockEntity, CallbackInfo ci) {
        LootrChestBlockEntity be = (LootrChestBlockEntity)blockEntity;

        BlockEntityExt ext = (BlockEntityExt)be;
        if(!ext.obe$isSupported() || !ext.obe$isEnabled()) return;

        if(be.getOpenNess(0.5f) > 0.0001){
            RenderModeManager.setRenderModeDelayed(ext, RenderMode.ENTITY, pos);
        }
        else{
            RenderModeManager.setRenderModeDelayed(ext, RenderMode.TERRAIN, pos);
        }
    }
}
