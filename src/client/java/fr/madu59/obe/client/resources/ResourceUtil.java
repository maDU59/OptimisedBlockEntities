package fr.madu59.obe.client.resources;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import fr.madu59.obe.client.compat.ModCompat;
import fr.madu59.obe.client.compat.emf.EMFCompat;
import fr.madu59.obe.client.config.SettingsManager;
import fr.madu59.obe.client.model.BlockEntityStateModel;
import fr.madu59.obe.client.model.bakery.ModelBaker;
import fr.madu59.obe.client.registry.Registry;
import fr.madu59.obe.client.util.entity.CushionUtil;

import org.jetbrains.annotations.Nullable;

public class ResourceUtil{

    private static Map<BlockState, BlockStateModel> transformedModelCache = new ConcurrentHashMap<>();
    private static Map<SpecialModelCacheKey, BlockStateModel> transformedSpecialModelCache = new ConcurrentHashMap<>();
    private static Map<BakedLayerKey, ModelPart> bakedLayersCache = new ConcurrentHashMap<>();

    public static TextureAtlasSprite getSprite(Identifier id) {
        if(id.getPath().endsWith(".png")) id = entityTextureFormatter(id);
        return Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS).getSprite(id);
    }

    public static BlockStateModel getOrCreateModel(ModelLayerLocation modelLayerLocation, Identifier texture, BlockState blockState, PoseStack poseStack, boolean useAo, Material.Baked particleMaterial){
        return transformedModelCache.computeIfAbsent(blockState, layer -> new BlockEntityStateModel(modelLayerLocation, texture, poseStack, useAo, blockState, particleMaterial));
    }

    public static BlockStateModel getOrCreateModel(ModelLayerLocation modelLayerLocation, Identifier texture, BlockState blockState, Object cacheKey, PoseStack poseStack, boolean useAo, Material.Baked particleMaterial){
        return transformedSpecialModelCache.computeIfAbsent(new SpecialModelCacheKey(blockState, cacheKey), layer -> new BlockEntityStateModel(modelLayerLocation, texture, poseStack, useAo, blockState, particleMaterial));
    }

    public static BlockStateModel getModel(BlockState state){
        return transformedModelCache.get(state);
    }

    public static BlockStateModel getModel(BlockState state, Object cacheKey){
        return transformedSpecialModelCache.get(new SpecialModelCacheKey(state, cacheKey));
    }

    public static boolean cacheContains(BlockState state){
        return transformedModelCache.containsKey(state);
    }

    public static boolean cacheContains(BlockState state, Object cacheKey){
        return transformedSpecialModelCache.containsKey(new SpecialModelCacheKey(state, cacheKey));
    }

    public static void cache(BlockState blockState, BlockStateModel model){
        transformedModelCache.put(blockState, model);
    }

    public static void cache(BlockState blockState, Object cacheKey, BlockStateModel model){
        transformedSpecialModelCache.put(new SpecialModelCacheKey(blockState, cacheKey), model);
    }

    public static ModelPart bakeLayer(ModelLayerLocation modelLayerLocation, @Nullable BlockState state){
        BlockEntityType<?> type = null;
        if(ModCompat.isEMFLoaded() && SettingsManager.EMF_COMPAT.getValue()) type = Registry.getBlockEntityType(state);
        BakedLayerKey key = new BakedLayerKey(modelLayerLocation, type);
        return bakedLayersCache.computeIfAbsent(key, k -> {
            if(k.type != null) EMFCompat.setCurrentSpecifiedModelLoading(k.type);
            ModelPart modelPart = Minecraft.getInstance().getEntityModels().bakeLayer(k.layer);
            if(k.type != null) EMFCompat.resetCurrentSpecifiedModelLoading();
            return modelPart;
        });
    }

    public static void clearCache(){
        transformedSpecialModelCache.clear();
        transformedModelCache.clear();
        bakedLayersCache.clear();
        CushionUtil.clearCache();
        ModelBaker.bakeSimpleModels();
    }

    public static Identifier entityTextureFormatter(Identifier identifier){
        return Identifier.tryBuild(identifier.getNamespace(), identifier.getPath().replace(".png", "").replace("textures/", ""));
    }

    public static BlockStateModel getDefaultModel(BlockState blockState){
        BlockStateModelSet modelSet = Minecraft.getInstance().getModelManager().getBlockStateModelSet();
        if(Registry.getGroup(blockState) != null){
            return modelSet.modelByState.getOrDefault(blockState, modelSet.missingModel());
        }
        else{
            return modelSet.get(blockState);
        }
    }

    public record SpecialModelCacheKey(BlockState blockState, Object cacheKey) {}
    public record BakedLayerKey( ModelLayerLocation layer, @Nullable BlockEntityType<?> type) {}
}