package fr.madu59.obe.client.mixin.blockentity.decoratedpot;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import fr.madu59.obe.client.api.blockentity.BlockEntityAPI;

@Mixin(DecoratedPotBlockEntity.class)
public class DecoratedPotMixin {
    @Inject(method = "load", at = @At("TAIL"))
    private void obe$onLoadAdditional(CallbackInfo ci) {
        BlockEntityAPI.updateModel((BlockEntity) (Object) this);
    }
}
