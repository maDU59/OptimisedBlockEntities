package fr.madu59.obe.client.resources.loader;

import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.block.entity.BlockEntityType;

import fr.madu59.obe.OBE;
import fr.madu59.obe.client.api.registry.RegistryApi;
import fr.madu59.obe.client.platform.PlatformHelper;
import fr.madu59.obe.client.registry.Registry;
import fr.madu59.obe.client.util.blockentity.type.BlockEntityTypeUtil;

import com.google.gson.Gson;

public class BlockEntityRegistryConfigLoader  implements PreparableReloadListener {
    private static final Gson GSON = new Gson();
    private static final Path CONFIG_PATH = PlatformHelper.getConfigDir().resolve("obe/block-entity-groups.json");
    private static final Identifier RESOURCE_IDENTIFIER = Identifier.fromNamespaceAndPath("obe", "block-entity-groups.json");

    private static List<BlockEntityRegistryConfig> readAllConfigs() {
        List<BlockEntityRegistryConfig> configs = new ArrayList<>();
        readFromResource(configs);
        readFromConfig(configs);
        return configs;
    }

    private static void readFromResource(List<BlockEntityRegistryConfig> configs) {
        ResourceManager resourceManager = Minecraft.getInstance().getResourceManager();

        for(Resource resource : resourceManager.getResourceStack(RESOURCE_IDENTIFIER)) {
            try (InputStreamReader reader = new InputStreamReader(resource.open())) {
                BlockEntityRegistryConfig blockEntityRegistryConfig = GSON.fromJson(reader, BlockEntityRegistryConfig.class);
                configs.add(blockEntityRegistryConfig);
            } catch (Exception e) {
                OBE.LOGGER.error("Failed to load blockEntityRegistryConfig from resource: {}", e);
            }
        }
    }

    private static void readFromConfig(List<BlockEntityRegistryConfig> configs) {
        try {
            if (Files.exists(CONFIG_PATH)) {
                String content = Files.readString(CONFIG_PATH);
                BlockEntityRegistryConfig blockEntityRegistryConfig = GSON.fromJson(content, BlockEntityRegistryConfig.class);
                configs.add(blockEntityRegistryConfig);
            }
        } catch (Exception e) {
            OBE.LOGGER.error("Failed to load blockEntityRegistryConfig from config: {}", e);
        }
    }

    private static void applyAllConfigs(List<BlockEntityRegistryConfig> configs) {
        if (configs == null) {
            return;
        }
        for (BlockEntityRegistryConfig config : configs) {
            applyBlockEntityRegistryConfig(config);
        }
    }

    private static void applyBlockEntityRegistryConfig(BlockEntityRegistryConfig blockEntityRegistryConfig){
        if (blockEntityRegistryConfig == null || blockEntityRegistryConfig.groups == null) {
            return;
        }
        for(Map.Entry<String, List<String>> entry : blockEntityRegistryConfig.groups.entrySet()){
            String group = entry.getKey();
            List<String> types = entry.getValue();
            if (group == null || types == null) continue;
            if(!Registry.hasGroup(group)) Registry.registerGroup(group);
            for(String type : types){
                if(type == null || !type.contains(":")) continue;
                Identifier beTypeIdentifier = Identifier.tryParse(type);
                if (beTypeIdentifier == null) continue;
                BlockEntityType<?> beType = BlockEntityTypeUtil.getBlockEntityType(beTypeIdentifier);
                if(beType == null) continue;
                if(Registry.getGroup(beType) != null) continue;
                RegistryApi.registerBlockEntityType(group, beType);
            }
        }
    }

    @Override
    public CompletableFuture<Void> reload(SharedState currentReload, Executor taskExecutor, PreparationBarrier preparationBarrier, Executor reloadExecutor) {
        return CompletableFuture.supplyAsync(BlockEntityRegistryConfigLoader::readAllConfigs, taskExecutor).thenCompose(preparationBarrier::wait).thenAcceptAsync(BlockEntityRegistryConfigLoader::applyAllConfigs, reloadExecutor);
    }

    private static class BlockEntityRegistryConfig {
        Map<String, List<String>> groups;
    }
}

