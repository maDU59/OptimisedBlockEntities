package fr.madu59.obe.client.resources;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import fr.madu59.obe.client.model.bakery.ModelBaker;
import fr.madu59.obe.client.registry.Registry;
import fr.madu59.obe.client.renderer.entity.MeshableEntityTracker;

import org.jetbrains.annotations.Nullable;

public class ResourceUtil{

    private static Map<BlockState, BlockStateModel> transformedModelCache = new ConcurrentHashMap<>();
    private static Map<SpecialModelCacheKey, BlockStateModel> transformedSpecialModelCache = new ConcurrentHashMap<>();
    private static Map<Object, BlockStateModel> entityModelCache = new ConcurrentHashMap<>();

    public static TextureAtlasSprite getSprite(Identifier id) {
        if(id.getPath().endsWith(".png")) {
            id = Identifier.fromNamespaceAndPath(id.getNamespace(), id.getPath().replace(".png", "").replace("textures/", ""));
        }
        return Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS).getSprite(id);
    }

    public static BlockStateModel getModel(BlockState state){
        return transformedModelCache.get(state);
    }

    public static BlockStateModel getModel(BlockState state, Object cacheKey){
        return transformedSpecialModelCache.get(new SpecialModelCacheKey(state, cacheKey));
    }

    public static BlockStateModel getEntityModel(Object key){
        return entityModelCache.get(key);
    }

    public static void cache(BlockState blockState, BlockStateModel model){
        transformedModelCache.put(blockState, model);
    }

    public static void cache(BlockState blockState, Object cacheKey, BlockStateModel model){
        transformedSpecialModelCache.put(new SpecialModelCacheKey(blockState, cacheKey), model);
    }

    public static void cache(Object cacheKey, BlockStateModel model){
        entityModelCache.put(cacheKey, model);
    }

    public static void clearCache(){
        transformedSpecialModelCache.clear();
        transformedModelCache.clear();
        entityModelCache.clear();
        ModelBaker.bakeModels();
        MeshableEntityTracker.updateAllModels();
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