package fr.madu59.obe.client.util.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;

import fr.madu59.obe.client.util.Backports;

import org.jetbrains.annotations.Nullable;

public class ChestUtil {
    public static @Nullable ChestBlockEntity getOtherHalf(final Level level, final BlockPos pos, final BlockState state){
        ChestType type = Backports.getValueOrElse(state, BlockStateProperties.CHEST_TYPE, ChestType.SINGLE);
        if (type == ChestType.SINGLE) {
            return null;
        }

        BlockPos connectedPos = pos.relative(ChestBlock.getConnectedDirection(state));

        BlockState connectedState = level.getBlockState(connectedPos);
        BlockEntity connectedEntity = level.getBlockEntity(connectedPos);

        if (connectedEntity instanceof ChestBlockEntity neighborChest && connectedState.is(state.getBlock())) {
            return neighborChest;
        }

        return null;
    }
}
