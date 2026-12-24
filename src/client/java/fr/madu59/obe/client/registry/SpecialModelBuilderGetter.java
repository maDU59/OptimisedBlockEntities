package fr.madu59.obe.client.registry;

import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

public class SpecialModelBuilderGetter {

    public interface SpecialModelBuilder{
        @Nullable
        BlockStateModel build(BlockState state, BlockEntity be, BlockStateModel originalModel);

        Object getCacheKey(BlockEntity be);
    }
}
