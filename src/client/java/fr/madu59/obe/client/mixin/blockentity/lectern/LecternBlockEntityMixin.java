package fr.madu59.obe.client.mixin.blockentity.lectern;

import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import fr.madu59.obe.client.registry.Registry;
import fr.madu59.obe.client.renderer.blockentity.ext.BlockEntityExt;

import com.llamalad7.mixinextras.sugar.Local;

@Mixin(LecternBlockEntity.class)
public abstract class LecternBlockEntityMixin{

    @Inject(method = "<init>", at = @At("TAIL"))
    private void obe$init(CallbackInfo ci, @Local BlockState state) {

        LecternBlockEntity be = (LecternBlockEntity)(Object)this;
        BlockEntityExt ext = (BlockEntityExt)be;

        ext.obe$isSupported(Registry.isSupported("lectern", be));
    }
}
