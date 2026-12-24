package fr.madu59.obe.client.registry;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import fr.madu59.obe.OBE;

public class ModelKeyRegistry {
    private final static Map<BlockEntityType<?>, Function<BlockEntity, Object>> modelKeys = new ConcurrentHashMap<>();
    private final static Map<String, Function<BlockEntity, Object>> defaultmodelKeys = new ConcurrentHashMap<>();

    public static void init() {
    }

    public static void registerDefault(String group, Function<BlockEntity, Object> key) {
        if (!Registry.hasGroup(group)) {
            OBE.LOGGER.error("An external mod tried registering a default model key in a non existing group: {}", group);
        } else {
            defaultmodelKeys.put(group, key);
        }
    }

    public static void register(BlockEntityType<?> beType, Function<BlockEntity, Object> key) {
        modelKeys.put(beType, key);
    }

    public static Function<BlockEntity, Object> getKey(BlockEntityType<?> beType) {
        Function<BlockEntity, Object> key = modelKeys.get(beType);
        if (key != null) return key;

        String group = Registry.getGroup(beType);
        if (group != null) key = defaultmodelKeys.get(group);
        return key;
    }
}
