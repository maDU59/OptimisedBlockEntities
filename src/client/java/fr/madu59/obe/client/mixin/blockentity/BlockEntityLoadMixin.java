package fr.madu59.obe.client.mixin.blockentity;

import net.minecraft.world.level.block.entity.BlockEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import fr.madu59.obe.client.api.blockentity.BlockEntityAPI;

@Mixin(targets = {"net.minecraft.world.level.block.entity.BlockEntity", "net.minecraft.world.level.block.entity.DecoratedPotBlockEntity"})
public class BlockEntityLoadMixin {
    @Inject(method = "load(Lnet/minecraft/nbt/CompoundTag;)V", at = @At("TAIL"))
    private void obe$onLoadAdditional(CallbackInfo ci) {
        BlockEntityAPI.updateModel((BlockEntity) (Object) this);
    }
}
