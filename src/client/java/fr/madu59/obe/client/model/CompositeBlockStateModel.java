package fr.madu59.obe.client.model;

import java.util.Arrays;
import java.util.List;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad.MaterialFlags;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

public class CompositeBlockStateModel implements BlockStateModel {
    private final BlockStateModel[] models;

    public CompositeBlockStateModel(BlockStateModel... models) {
        this.models = Arrays.stream(models)
            .filter(model -> model != null && model != this)
            .toArray(BlockStateModel[]::new);
    }

    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
        for(BlockStateModel model : models){
            model.collectParts(random, output);
        }
    }

    @Override
    public @MaterialFlags int materialFlags() {
        int flags = 0;
        for (BlockStateModel model : models) {
            if (model != null)  flags |= model.materialFlags();
        }
        return flags;
    }

    @Override
    public @MaterialFlags int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
        int flags = 0;
        for (BlockStateModel model : models) {
            if (model != null)  flags |= model.materialFlags(level, pos, state, random);
        }
        return flags;
    }

    @Override
    public @MaterialFlags Material.Baked particleMaterial() {
        for(BlockStateModel model : models){
            Material.Baked particleMaterial = model.particleMaterial();
            if(particleMaterial != null && particleMaterial.sprite() != null) return particleMaterial;
        }
        return null;
    }

    @Override
    public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        for(BlockStateModel model : models){
            Material.Baked particleMaterial = model.particleMaterial(level, pos, state);
            if(particleMaterial != null && particleMaterial.sprite() != null) return particleMaterial;
        }
        return null;
    }
}