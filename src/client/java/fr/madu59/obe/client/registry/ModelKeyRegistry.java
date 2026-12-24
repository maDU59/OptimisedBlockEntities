package fr.madu59.obe.client.registry;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.entity.PotDecorations;

import fr.madu59.obe.OBE;
import fr.madu59.obe.client.util.blockentity.SkullBlockUtil;

public class ModelKeyRegistry {
    private final static Map<BlockEntityType<?>, Function<BlockEntity, Object>> modelKeys = new ConcurrentHashMap<>();
    private final static Map<String, Function<BlockEntity, Object>> defaultModelKeys = new ConcurrentHashMap<>();

    public static void init() {
        registerDefault("decorated_pot", (be) -> be instanceof DecoratedPotBlockEntity decoratedPotBlockEntity ? decoratedPotBlockEntity.getDecorations() : PotDecorations.EMPTY);
        register(BlockEntityTypes.SKULL, SkullBlockUtil::getModelKey);
    }

    public static void registerDefault(String group, Function<BlockEntity, Object> key) {
        if (!Registry.hasGroup(group)) {
            OBE.LOGGER.error("An external mod tried registering a default model key in a non existing group: {}", group);
        } else {
            defaultModelKeys.put(group, key);
        }
    }

    public static void register(BlockEntityType<?> beType, Function<BlockEntity, Object> key) {
        modelKeys.put(beType, key);
    }

    public static Function<BlockEntity, Object> getKey(BlockEntityType<?> beType) {
        Function<BlockEntity, Object> key = modelKeys.get(beType);
        if (key != null) return key;

        String group = Registry.getGroup(beType);
        if (group != null) key = defaultModelKeys.get(group);
        return key;
    }
}
