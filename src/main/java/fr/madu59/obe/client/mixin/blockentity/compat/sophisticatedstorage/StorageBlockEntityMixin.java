package fr.madu59.obe.client.mixin.blockentity.compat.sophisticatedstorage;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import fr.madu59.obe.client.api.blockentity.BlockEntityAPI;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.p3pp3rf1y.sophisticatedstorage.block.ChestBlock;
import net.p3pp3rf1y.sophisticatedstorage.block.ChestBlockEntity;
import net.p3pp3rf1y.sophisticatedstorage.block.StorageBlockEntity;

@Pseudo
@Mixin(value = StorageBlockEntity.class, remap = false)
public abstract class StorageBlockEntityMixin {
    @WrapMethod(method = "setUpdateBlockRender")
    private void obe$onSetUpdateBlockRender(Operation<Void> original) {
        original.call();
        StorageBlockEntity be = (StorageBlockEntity) (Object) this;
        BlockEntityAPI.updateModel(be);
        if(be instanceof ChestBlockEntity chestBe && chestBe.getLevel() != null && chestBe.getLevel().isClientSide()) {
            BlockPos otherPos = chestBe.getBlockPos().relative(ChestBlock.getConnectedDirection(chestBe.getBlockState()));
            BlockEntity otherBe = chestBe.getLevel().getBlockEntity(otherPos);
            if(otherBe instanceof ChestBlockEntity){
                BlockEntityAPI.updateModel(otherBe);
            }
        }
    }

    @WrapMethod(method = "toggleUpgradesVisiblity")
    private void obe$onToggleUpgradesVisibility(Operation<Void> original) {
        original.call();
        StorageBlockEntity be = (StorageBlockEntity) (Object) this;
        BlockEntityAPI.updateModel(be);
        if(be instanceof ChestBlockEntity chestBe && chestBe.getLevel() != null && chestBe.getLevel().isClientSide()) {
            BlockPos otherPos = chestBe.getBlockPos().relative(ChestBlock.getConnectedDirection(chestBe.getBlockState()));
            BlockEntity otherBe = chestBe.getLevel().getBlockEntity(otherPos);
            if(otherBe instanceof ChestBlockEntity){
                BlockEntityAPI.updateModel(otherBe);
            }
        }
    }
}
