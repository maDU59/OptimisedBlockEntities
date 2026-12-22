package fr.madu59.obe.client.registry;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import fr.madu59.obe.OBE;
import fr.madu59.obe.client.api.registry.RegistryApi;
import fr.madu59.obe.client.compat.blacklist.Blacklist;
import fr.madu59.obe.client.util.blockentity.type.BlockEntityTypeUtil;

import org.jetbrains.annotations.Nullable;

public class Registry {
    private static boolean isInit = false;

    private static final Map<String, Set<BlockEntityType<?>>> supportedBeTypes = new ConcurrentHashMap<>();
    private static final Map<Block, Optional<BlockEntityType<?>>> beTypeCache = new ConcurrentHashMap<>();
    private static final Map<Block, String> blockGroupCache = new ConcurrentHashMap<>();
    private static final Map<BlockEntityType<?>, String> beTypeGroupCache = new ConcurrentHashMap<>();
    private static final List<Runnable> onInitList = new ArrayList<>();

    private static final String noneGroupKey = "OBE_NONE";

    public static void init(){
        if(isInit) return;
        isInit = true;
        register("chest", BlockEntityType.CHEST, BlockEntityType.ENDER_CHEST, BlockEntityType.TRAPPED_CHEST);
        register("bell", BlockEntityType.BELL);
        register("skull", BlockEntityType.SKULL);
        register("banner", BlockEntityType.BANNER);
        register("shulker_box", BlockEntityType.SHULKER_BOX);
        register("decorated_pot", BlockEntityType.DECORATED_POT);
        register("sign", BlockEntityType.SIGN);
        register("hanging_sign", BlockEntityType.HANGING_SIGN);
        register("bed", BlockEntityType.BED);
        register("lectern", BlockEntityType.LECTERN);
        MaterialGetter.init();
        TransformationGetter.init();
        ModelLayerLocationGetter.init();
        SpecialModelGetter.init();
        ModelGetter.init();
        SpecialModelBuilderGetter.init();
        
        for(Runnable onInit : onInitList){
            onInit.run();
        }
    }

    public static void runWhenReady(Runnable runnable){
        if(isInit){
            runnable.run();
        }
        else{
            onInitList.add(runnable);
        }
    }

    private static void register(String group, BlockEntityType<?> ... types){
        for(BlockEntityType<?> type : types){
            if(type == null) continue;
            supportedBeTypes.computeIfAbsent(group, k -> new HashSet<>()).add(type);
            beTypeGroupCache.put(type, group);
        }
    }

    public static void registerGroup(String group){
        if(!isInit) init();
        if(supportedBeTypes.containsKey(group)){
            OBE.LOGGER.warn("An external mod tried to register an already-existing group ({}), this may cause issues and is probably due to to an incompatibility between 2 mods", group);
        }
        else{
            supportedBeTypes.put(group, new HashSet<>());
        }
    }

    public static void addBlockEntityTypeInGroup(String group, BlockEntityType<?> ... types){
        if(!isInit) init();
        if(!supportedBeTypes.containsKey(group)){
            OBE.LOGGER.error("An external mod tried registering a block entity type in a non existing group: {}", group);
        }
        else{
            for(BlockEntityType<?> type : types){
                if(type == null) continue;
                supportedBeTypes.get(group).add(type);
                beTypeGroupCache.put(type, group);
            }
        }
    }

    public static boolean isSupported(String group, BlockEntity be){
        if(!isInit) init();
        if(Blacklist.isBlacklisted(be.getBlockState(), group)) return false;

        // If a block entity has no renderer, then there's nothing to optimize anyway. It also highly likely means that another mod is modifying the block entity's rendering, so it should not try to optimize it as it will probably cause issues.
        BlockEntityRenderDispatcher beRenderDispatcher = Minecraft.getInstance().getBlockEntityRenderDispatcher();
        if(beRenderDispatcher != null && beRenderDispatcher.getRenderer(be) == null) return false;

        return isSupported(group, be.getType());
    }

    public static boolean isSupported(String group, BlockEntityType<?> beType){
        if(!supportedBeTypes.containsKey(group)){
            OBE.LOGGER.warn("An external mod tried accessing a non existing group: {}", group);
            return false;
        }
        else{
            return supportedBeTypes.get(group).contains(beType);
        }
    }

    public static boolean isSupported(String group, BlockState state){
        if(!state.hasBlockEntity()) return false;
        if(!isInit) init();
        if(Blacklist.isBlacklisted(state, group)) return false;
        if(!supportedBeTypes.containsKey(group)){
            OBE.LOGGER.warn("An external mod tried accessing a non existing group: {}", group);
            return false;
        }
        else{
            return supportedBeTypes.get(group).contains(getBlockEntityType(state));
        }
    }

    public static boolean hasGroup(String group){
       return supportedBeTypes.containsKey(group);
    }

    public static String getGroup(BlockState state){
        if(!state.hasBlockEntity()) return null;
        Block block = state.getBlock();
        String group = blockGroupCache.get(block);
        if(group == null) group = blockGroupCache.computeIfAbsent(block, (key) -> {
            BlockEntityType<?> beType = getBlockEntityType(state);
            return getGroupInternal(beType);
        });
        return group.equals(noneGroupKey)? null : group;
    }

    public static String getGroup(BlockEntityType<?> beType){
        String group = getGroupInternal(beType);
        return group.equals(noneGroupKey)? null : group;
    }

    private static String getGroupInternal(BlockEntityType<?> beType){
        if(beType == null) return noneGroupKey;
        return beTypeGroupCache.computeIfAbsent(beType, (key) -> {
            for(Entry<String,Set<BlockEntityType<?>>> entry : supportedBeTypes.entrySet()){
                if(entry.getValue().contains(key)) return entry.getKey();
            }
            return noneGroupKey;
        });
    }

    public static BlockEntityType<?> getBlockEntityType(@Nullable BlockState state){
        if(state == null || !state.hasBlockEntity()) return null;
        Block block = state.getBlock();

        Optional<BlockEntityType<?>> cached = beTypeCache.get(block);
        if(cached != null){
            return cached.orElse(null);
        }

        BlockEntityType<?> match = null;
        Set<BlockEntityType<?>> matches = new HashSet<>();
        for(Set<BlockEntityType<?>> set : supportedBeTypes.values()){
            for(BlockEntityType<?> type : set){
                if(type.isValid(state)) matches.add(type);
            }
        }

        // Some mods register the same block in multiple BlockEntityTypes which causes issues. When that happens, it tries to guess the correct one by comparing the namespaces.
        if(matches.size() > 1){
            String namespace = BuiltInRegistries.BLOCK.getKey(block).getNamespace();
            List<BlockEntityType<?>> sameNamespace = matches.stream().filter(type -> BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type).getNamespace().equals(namespace)).toList();

            if(sameNamespace.size() != 1){
                OBE.LOGGER.warn("Inconsistent BlockEntityType match detected for block {}: {}", block, matches.stream().map(BuiltInRegistries.BLOCK_ENTITY_TYPE::getKey).toList());
                return null;
            }
            match = sameNamespace.getFirst();
        }
        else if(matches.isEmpty()){
            match = null;
        }
        else{
            match = matches.stream().findFirst().orElse(null);
        }

        beTypeCache.put(block, Optional.ofNullable(match));
        return match;
    }

    public static void registerBlock(Block block, BlockEntityType<?> type){
        beTypeCache.put(block, Optional.ofNullable(type));
    }

    public static void tryRegisterBlockEntityType(String group, String namespace, String path){
        BlockEntityType<?> type = BlockEntityTypeUtil.getBlockEntityType(namespace, path);
        if(type == null){
            return;
        }
        RegistryApi.registerBlockEntityType(group, type);
    }
}
