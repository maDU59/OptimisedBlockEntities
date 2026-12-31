package fr.madu59.obe.client.resources.loader;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntityType;

import fr.madu59.obe.OBE;
import fr.madu59.obe.client.api.registry.RegistryApi;
import fr.madu59.obe.client.compat.ModCompat;
import fr.madu59.obe.client.platform.PlatformHelper;
import fr.madu59.obe.client.registry.Registry;
import fr.madu59.obe.client.util.blockentity.type.BlockEntityTypeUtil;

import com.google.gson.Gson;

public class RegistryJSONLoader {
    private static final Gson GSON = new Gson();
    private static final Path CONFIG_PATH = PlatformHelper.getConfigDir().resolve("obe/registry.json");
    private static final String BUILT_IN_PATH = "/assets/obe/registry.json";

    public static void load() {
        applyAllConfigs(readAllConfigs());
    }

    private static List<RegistryConfig> readAllConfigs() {
        List<RegistryConfig> configs = new ArrayList<>();
        readFromResource(configs);
        readFromConfig(configs);
        return configs;
    }

    private static void readFromResource(List<RegistryConfig> configs) {
        try (InputStream in = RegistryJSONLoader.class.getResourceAsStream(BUILT_IN_PATH)) {
            if (in != null) configs.add(GSON.fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), RegistryConfig.class));
        } catch (Exception e) {
            OBE.LOGGER.error("Failed to read built-in registry from JSON", e);
        }
    }

    private static void readFromConfig(List<RegistryConfig> configs) {
        try {
            if (Files.exists(CONFIG_PATH)) {
                String content = Files.readString(CONFIG_PATH);
                RegistryConfig registryConfig = GSON.fromJson(content, RegistryConfig.class);
                configs.add(registryConfig);
            }
        } catch (Exception e) {
            OBE.LOGGER.error("Failed to read config registry from JSON", e);
        }
    }

    private static void applyAllConfigs(List<RegistryConfig> configs) {
        if (configs == null) {
            return;
        }
        for (RegistryConfig config : configs) {
            applyRegistryConfig(config);
        }
    }

    private static void applyRegistryConfig(RegistryConfig registryConfig){
        if (registryConfig == null || registryConfig.groups == null) {
            return;
        }
        for(Map.Entry<String, List<String>> entry : registryConfig.groups.entrySet()){
            String group = entry.getKey();
            String subGroup = null;

            List<String> types = entry.getValue();
            if (group == null || types == null) continue;

            if (group.contains("-")) {
                String[] parts = group.split("-", 2);
                group = parts[0];
                subGroup = parts[1];
            }

            if(!Registry.hasGroup(group)) Registry.registerGroup(group);
            for(String type : types){
                if(type == null || !type.contains(":")) continue;
                ResourceLocation beTypeResourceLocation = ResourceLocation.tryParse(type);
                if (beTypeResourceLocation == null) continue;
                BlockEntityType<?> beType = BlockEntityTypeUtil.getBlockEntityType(beTypeResourceLocation);
                if(beType == null) continue;
                if(Registry.getGroup(beType) != null) continue;
                RegistryApi.registerBlockEntityType(group, beType);

                if(subGroup != null) ModCompat.registerSubGroupModelKey(group, subGroup, beType);
            }
        }
    }

    private static class RegistryConfig {
        Map<String, List<String>> groups;
    }
}

