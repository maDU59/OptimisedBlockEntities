package fr.madu59.obe.client.api.registry;

import java.util.function.Function;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import fr.madu59.obe.client.registry.ModelKeyRegistry;
import fr.madu59.obe.client.registry.Registry;

public class RegistryApi {
    /**
     * Registers a new group of optimised block entities
     * @param id The id of the group to register
     * @since 1.1.0
     */
    public static void registerGroup(String id){
        Registry.registerGroup(id);
    }

    /**
     * Registers a block entity type in a group
     * @param type The block entity type to register
     * @param id The id of the group to register the block entity type in
     * @since 1.1.0
     * @deprecated Use {@link #registerBlockEntityType(String, BlockEntityType[])} instead
     */
    @Deprecated
    public static void registerBlockEntityType(BlockEntityType<?> type, String id){
        Registry.addBlockEntityTypeInGroup(id, type);
    }

    /**
     * Registers one or multiple block entity type(s) in a given group
     * @param id The id of the group to register the block entity type in
     * @param types The block entity types to register
     * @since 1.2.2
     */
    public static void registerBlockEntityType(String id, BlockEntityType<?> ... types){
        Registry.addBlockEntityTypeInGroup(id, types);
    }

    /**
     * Registers a modelPart key for the specified block entity types
     * @param key The modelPart key to register
     * @param beTypes The block entity types to register the modelPart key for
     * @since 2.0.0
     */
    public static void registerModelKey(Function<BlockEntity, Object> key, BlockEntityType<?> ... beTypes){
        for(BlockEntityType<?> beType : beTypes){
            ModelKeyRegistry.register(beType, key);
        }
    }

    /**
     * Executes code if the registry is ready, delays it otherwise
     * @param runnable The code to run once the registry is ready
     * @since 1.1.46
     */
    public static void runWhenReady(Runnable runnable){
        Registry.runWhenReady(runnable);
    }
}
