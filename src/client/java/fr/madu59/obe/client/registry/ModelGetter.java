package fr.madu59.obe.client.registry;

import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

public class ModelGetter {

    @FunctionalInterface
    public interface ModelBuilder {
        @Nullable
        BlockStateModel build(BlockState state, BlockStateModel originalModel);
    }
}
