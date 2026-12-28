package fr.madu59.obe.client.resources;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import fr.madu59.obe.client.model.bakery.ModelBaker;
import fr.madu59.obe.client.registry.ModelKeyRegistry;
import fr.madu59.obe.client.registry.Registry;

public class ResourceUtil{

    private static Map<BlockState, BakedModel> transformedModelCache = new ConcurrentHashMap<>();
    private static Map<SpecialModelCacheKey, BakedModel> transformedSpecialModelCache = new ConcurrentHashMap<>();
    private static Map<Object, BakedModel> entityModelCache = new ConcurrentHashMap<>();

    private static ResourceLocation blockAtlas = ResourceLocation.tryParse("minecraft:textures/atlas/blocks.png");

    public static TextureAtlasSprite getSprite(ResourceLocation id) {
        if(id.getPath().endsWith(".png")) {
            id = ResourceLocation.fromNamespaceAndPath(id.getNamespace(), id.getPath().replace(".png", "").replace("textures/", ""));
        }
        return Minecraft.getInstance().getTextureAtlas(blockAtlas).apply(id);
    }

    public static BakedModel getModel(BlockState state){
        return transformedModelCache.get(state);
    }

    public static BakedModel getModel(BlockState state, BlockEntity be){
        if(be == null) return ResourceUtil.getModel(state);
        Function<BlockEntity, Object> keyFunction = ModelKeyRegistry.getKey(be.getType());
        if(keyFunction == null) return ResourceUtil.getModel(state);

        Object key = keyFunction.apply(be);

        if(key == null) return ResourceUtil.getModel(state);

        return ResourceUtil.getModel(state, key);
    }

    public static BakedModel getModel(BlockState state, Object cacheKey){
        return transformedSpecialModelCache.get(new SpecialModelCacheKey(state, cacheKey));
    }

    public static BakedModel getEntityModel(Object key){
        return entityModelCache.get(key);
    }

    public static void cache(BlockState blockState, BakedModel model){
        transformedModelCache.put(blockState, model);
    }

    public static void cache(BlockState blockState, Object cacheKey, BakedModel model){
        transformedSpecialModelCache.put(new SpecialModelCacheKey(blockState, cacheKey), model);
    }

    public static void cache(Object cacheKey, BakedModel model){
        entityModelCache.put(cacheKey, model);
    }

    public static void clearCache(){
        transformedSpecialModelCache.clear();
        transformedModelCache.clear();
        entityModelCache.clear();
        ModelBaker.bakeModels();
    }

    public static BakedModel getDefaultModel(BlockState blockState){
        BlockModelShaper modelSet = Minecraft.getInstance().getModelManager().getBlockModelShaper();
        if(Registry.getGroup(blockState) != null){
            return modelSet.modelByStateCache.getOrDefault(blockState, modelSet.getModelManager().getMissingModel());
        }
        else{
            return modelSet.getBlockModel(blockState);
        }
    }

    public record SpecialModelCacheKey(BlockState blockState, Object cacheKey) {}
}