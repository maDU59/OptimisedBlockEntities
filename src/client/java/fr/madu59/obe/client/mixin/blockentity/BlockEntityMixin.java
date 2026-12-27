package fr.madu59.obe.client.mixin.blockentity;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import fr.madu59.obe.client.api.blockentity.BlockEntityAPI;
import fr.madu59.obe.client.model.bakery.ModelBaker;
import fr.madu59.obe.client.registry.ModelKeyRegistry;
import fr.madu59.obe.client.registry.Registry;
import fr.madu59.obe.client.renderer.blockentity.ext.BlockEntityExt;

import org.jetbrains.annotations.Nullable;

@Mixin(BlockEntity.class)
public abstract class BlockEntityMixin {

    @Shadow
    @Nullable
    protected Level level;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void obe$onInit(CallbackInfo ci) {
        BlockEntityExt ext = (BlockEntityExt) (Object) this;
        if(ext.obe$isDummy()) return;

        BlockEntity be = (BlockEntity) (Object) this;
        String group = Registry.getGroup(be.getType());
        if(group == null) return;

        ext.obe$isSupported(Registry.isSupported(group, be));
    }

    @Inject(method = "setLevel", at = @At("TAIL"))
    private void obe$onSetLevel(CallbackInfo ci) {
        if (!(level instanceof ClientLevel)) return;

        BlockEntityExt ext = (BlockEntityExt) (Object) this;
        if(ext.obe$isDummy()) return;

        BlockEntity be = (BlockEntity) (Object) this;
        String group = Registry.getGroup(be.getType());
        if(group == null) return;

        ext.obe$isSupported(Registry.isSupported(group, be));

        if(ModelKeyRegistry.getKey(be.getType()) != null) {
            ext.obe$hasSpecialRenderer(true);
            ModelBaker.registerSpecialBlockEntity(be);
            BlockEntityAPI.updateModel((BlockEntity) (Object) this, null);
        }
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void obe$onLoadAdditional(CallbackInfo ci) {
        BlockEntityAPI.updateModel((BlockEntity) (Object) this);
    }

    @Inject(method = "applyImplicitComponents", at = @At("TAIL"))
    private void obe$onApplyImplicitComponents(CallbackInfo ci) {
        BlockEntityAPI.updateModel((BlockEntity) (Object) this);
    }

    @Inject(method = "loadWithComponents", at = @At("TAIL"))
    private void obe$onLoadWithComponents(CallbackInfo ci) {
        BlockEntityAPI.updateModel((BlockEntity) (Object) this);
    }

    @Inject(method = "setChanged()V", at = @At("TAIL"))
    private void obe$onSetChanged(CallbackInfo ci) {
        BlockEntityAPI.updateModel((BlockEntity) (Object) this);
    }

    @Inject(method = "setBlockState", at = @At("TAIL"))
    private void obe$onSetBlockState(CallbackInfo ci) {
        BlockEntityAPI.updateModel((BlockEntity) (Object) this);
    }
}
