package fr.madu59.obe.client.mixin.blockentity;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import fr.madu59.obe.client.compat.framedblocks.FramedBlocksCompat;
import fr.madu59.obe.client.platform.PlatformHelper;

@Mixin(BlockEntity.class)
public abstract class BlockEntityMixin {

    @Inject(method = "setBlockState", at = @At("TAIL"))
    private void obe$onSetBlockState(BlockState newBlockState, CallbackInfo ci) {
        if (!Minecraft.getInstance().isSameThread()) return;
        if(PlatformHelper.isModLoaded("framedblocks")){
            FramedBlocksCompat.update((BlockEntity)(Object)this);
        }
    }
}
