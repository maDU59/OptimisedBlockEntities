package fr.madu59.obe.client.mixin.blockentity.compat.ironchest;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import fr.madu59.obe.client.renderer.misc.RenderModeManager;
import fr.madu59.obe.client.renderer.misc.RenderModeManager.RenderMode;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.progwml6.ironchest.common.block.regular.entity.AbstractIronChestBlockEntity;

@Pseudo
@Mixin(value = AbstractIronChestBlockEntity.class, remap = false)
public abstract class AbstractIronChestBlockEntityMixin {
    @WrapMethod(method = "lidAnimateTick", order = 2000)
    private static void obe$lidAnimateTick(Level level, BlockPos pos, BlockState state, AbstractIronChestBlockEntity be, Operation<Void> original) {
        original.call(level, pos, state, be);

        if(be.getOpenNess(0.5f) > 0.0001){
            RenderModeManager.setRenderModeDelayed(be, RenderMode.ENTITY, pos);
        }
        else{
            RenderModeManager.setRenderModeDelayed(be, RenderMode.TERRAIN, pos);
        }
    }
}