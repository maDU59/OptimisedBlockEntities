package fr.madu59.obe.client.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import fr.madu59.obe.client.model.bakery.ModelBaker;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;

@Mixin(Level.class)
public abstract class LevelMixin {
    @Shadow
    public abstract boolean isClientSide();

    @ModifyReturnValue(method = "getBlockState", at = @At(value = "RETURN"))
    private BlockState obe$wrapGetBlockState(BlockState original, @Local(argsOnly = true) BlockPos pos) {
        if(ModelBaker.isBaking() && this.isClientSide() && pos.equals(BlockPos.ZERO) && ModelBaker.getBakedBlockState() != null) return ModelBaker.getBakedBlockState();
        else return original;
    }
}
