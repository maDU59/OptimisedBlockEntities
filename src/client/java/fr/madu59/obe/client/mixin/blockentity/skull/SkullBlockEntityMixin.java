package fr.madu59.obe.client.mixin.blockentity.skull;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import fr.madu59.obe.client.renderer.misc.RenderModeManager;
import fr.madu59.obe.client.renderer.misc.RenderModeManager.RenderMode;
import fr.madu59.obe.client.util.blockentity.SkullBlockUtil;

@Mixin(SkullBlockEntity.class)
public abstract class SkullBlockEntityMixin{
    @Inject(method = "animation", at = @At("TAIL"))
    private static void obe$updateAnimation(final Level level, final BlockPos pos, final BlockState state, final SkullBlockEntity entity, CallbackInfo ci){
        SkullBlockEntity be = (SkullBlockEntity) entity;
        if(be.isAnimating || obe$isDynamicTexture(be)){
            RenderModeManager.setRenderModeDelayed(be, RenderMode.ENTITY, be.getBlockPos());
        }
        else{
            RenderModeManager.setRenderModeDelayed(be, RenderMode.TERRAIN, be.getBlockPos());
        }
    }

    @Unique
    private static boolean obe$isDynamicTexture(SkullBlockEntity be) {
        return be.getOwnerProfile() != null && !SkullBlockUtil.hasBuiltInTexture(be);
    }
}
