package fr.madu59.obe.client.mixin.blockentity;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import fr.madu59.obe.client.registry.Registry;
import fr.madu59.obe.client.renderer.blockentity.ext.BlockEntityExt;

@Mixin(BlockEntity.class)
public class BlockEntityMixin {
    @Inject(method = "setLevel", at = @At("TAIL"))
    private void obe$revalidateType(Level level, CallbackInfo ci) {
        BlockEntityExt ext = (BlockEntityExt) (Object) this;
        if (!ext.obe$isSupported()) return;

        BlockEntity self = (BlockEntity) (Object) this;
        if (Registry.getGroup(self.getType()) == null) {
            ext.obe$isSupported(false);
        }
    }
}
