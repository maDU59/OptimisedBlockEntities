package fr.madu59.obe.client.mixin.blockentity.compat.netherchested;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import fr.madu59.obe.client.registry.Registry;
import fr.madu59.obe.client.renderer.blockentity.ext.BlockEntityExt;
import fr.madu59.obe.client.renderer.misc.RenderModeManager;
import fr.madu59.obe.client.util.blockentity.ChestUtil;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fuzs.netherchested.world.level.block.entity.NetherChestBlockEntity;

@Pseudo
@Mixin(value = NetherChestBlockEntity.class, remap = false)
public class NetherChestBlockEntityMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void obe$init(CallbackInfo ci) {

        BlockEntity be = (BlockEntity)(Object)this;
        BlockEntityExt ext = (BlockEntityExt)be;

        ext.obe$isSupported(Registry.isSupported("chest", be));
    }

    @WrapMethod(method = "lidAnimateTick", order = 2000)
    private static void obe$lidAnimateTick(Level level, BlockPos pos, BlockState state, NetherChestBlockEntity entity, Operation<Void> original) {
        original.call(level, pos, state, entity);

        BlockEntityExt ext = (BlockEntityExt)entity;
        if(!ext.obe$isSupported() || !ext.obe$isEnabled()) return;

        ChestBlockEntity doubleChest = ChestUtil.getOtherHalf(entity.getLevel(), entity.getBlockPos(), entity.getBlockState());
        float openness = entity.getOpenNess(0.5f);
        if(doubleChest != null) openness = Math.max(openness, doubleChest.getOpenNess(0.5f));

        RenderModeManager.RenderMode mode = openness > 0 ? RenderModeManager.RenderMode.ENTITY : RenderModeManager.RenderMode.TERRAIN;
        RenderModeManager.setRenderModeDelayed(ext, mode, entity.getBlockPos());
        if(doubleChest != null) RenderModeManager.setRenderModeDelayed(doubleChest, mode, entity.getBlockPos());
    }
}
