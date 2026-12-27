package fr.madu59.obe.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;

import fr.madu59.obe.client.model.bakery.ModelBaker;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

@Mixin(Level.class)
public class LevelMixin {
    @WrapMethod(method = "getBlockState")
    private BlockState obe$wrapGetBlockState(BlockPos pos, Operation<BlockState> original){
        if(ModelBaker.isBaking() && Minecraft.getInstance().isSameThread() && pos.equals(BlockPos.ZERO) && ModelBaker.getBakedBlockState() != null) return ModelBaker.getBakedBlockState();
        else return original.call(pos);
    }
}
