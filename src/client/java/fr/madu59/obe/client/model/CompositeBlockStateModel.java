package fr.madu59.obe.client.model;

import java.util.Arrays;
import java.util.List;

import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

public class CompositeBlockStateModel implements BlockStateModel {
    private final BlockStateModel[] models;

    public CompositeBlockStateModel(BlockStateModel... models) {
        this.models = Arrays.stream(models)
            .filter(model -> model != null && model != this)
            .toArray(BlockStateModel[]::new);
    }

    @Override
    public void collectParts(RandomSource random, List<BlockModelPart> output) {
        for(BlockStateModel model : models){
            model.collectParts(random, output);
        }
    }

    @Override
    public TextureAtlasSprite particleIcon() {
        for(BlockStateModel model : models){
            TextureAtlasSprite particleIcon = model.particleIcon();
            if(particleIcon != null && particleIcon.atlasLocation() != null) return particleIcon;
        }
        return null;
    }

    @Override
    public TextureAtlasSprite particleSprite(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        for(BlockStateModel model : models){
            TextureAtlasSprite particleIcon = model.particleSprite(level, pos, state);
            if(particleIcon != null && particleIcon.atlasLocation() != null) return particleIcon;
        }
        return null;
    }
}