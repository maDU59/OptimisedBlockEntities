package fr.madu59.obe.client.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.data.ModelData;

public class CompositeBlockStateModel implements BakedModel {
    private final BakedModel[] models;

    public CompositeBlockStateModel(BakedModel... models) {
        this.models = Arrays.stream(models)
            .filter(model -> model != null && model != this)
            .toArray(BakedModel[]::new);
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        for(BakedModel model : models){
            TextureAtlasSprite particleIcon = model.getParticleIcon();
            if(particleIcon != null && particleIcon.atlasLocation() != null) return particleIcon;
        }
        return null;
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random) {
        List<BakedQuad> output = new ArrayList<>();

        for(BakedModel model : models){
            List<BakedQuad> quads = model.getQuads(state, side, random);
            if (quads != null) output.addAll(quads);
        }
        return output;
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
        for (BakedModel model : models) {
            data = model.getModelData(level, pos, state, data);
        }
        return data;
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource rand, ModelData data, RenderType type) {
        List<BakedQuad> output = new ArrayList<>();
        for (BakedModel model : models) {
            output.addAll(model.getQuads(state, side, rand, data, null));
        }
        return output;
    }

    @Override
    public ItemTransforms getTransforms() {
        return models[0].getTransforms();
    }

    @Override
    public boolean isGui3d() {
        return models[0].isGui3d();
    }

    @Override
    public boolean useAmbientOcclusion() {
        return models[0].useAmbientOcclusion();
    }

    @Override
    public boolean usesBlockLight() {
        return models[0].usesBlockLight();
    }

    @Override
    public boolean isCustomRenderer() {
        return models[0].isCustomRenderer();
    }

    @Override
    public ItemOverrides getOverrides() {
        return models[0].getOverrides();
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
        return ChunkRenderTypeSet.of(RenderType.cutoutMipped());
    }
}