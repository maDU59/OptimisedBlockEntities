package fr.madu59.obe.client.config;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import net.minecraft.client.Minecraft;

import fr.madu59.obe.OBE;
import fr.madu59.obe.client.compat.ModCompat;
import fr.madu59.obe.client.platform.PlatformHelper;
import fr.madu59.obe.client.resources.ResourceUtil;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

public class SettingsManager {

    public static Map<String, Option<?>> ALL_OPTIONS = new HashMap<>();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = PlatformHelper.getConfigDir().resolve(OBE.MOD_ID + ".json");
    private static Map<String, String> loadedSettings = loadSettings();

    private static final Runnable EMPTY_ACTION = () -> {};
    private static final Runnable RELOAD_RESOURCES_ACTION = () -> {
        ModCompat.preventConflictsWithVanillin();
        ResourceUtil.clearCache();
        Minecraft.getInstance().levelExtractor.allChanged();
    };
    private static final Runnable RELOAD_CHUNKS_ACTION = () -> {
        ModCompat.preventConflictsWithVanillin();
        Minecraft.getInstance().levelExtractor.allChanged();
    };

    private static final boolean isIncompatible = ModCompat.isIncompatibilityDetected();

    public static Option<Boolean> MOD_TOGGLE = loadOptionWithDefaults("mod_toggle",
        "obe.config.option.mod_toggle",
        true,
        RELOAD_RESOURCES_ACTION
    );

    public static Option<Boolean> DEBUG = loadOptionWithDefaults("debug",
            "obe.config.option.debug",
            false,
            EMPTY_ACTION
    );
    
    public static Option<Boolean> EMF_COMPAT = loadOptionWithDefaults("emf_compat",
        "obe.config.option.emf_compat",
        true,
        RELOAD_RESOURCES_ACTION
    );

    public static Option<Boolean> MODEL_OPTIMIZATION = loadOptionWithDefaults("optimized_models",
        "obe.config.option.optimised_models",
        true,
        RELOAD_RESOURCES_ACTION
    );

    public static Option<Boolean> GENERATE_CULLFACES = loadOptionWithDefaults("generate_cullfaces",
            "obe.config.option.generate_cullfaces",
            true,
            RELOAD_RESOURCES_ACTION
    );

    public static Option<Integer> BLOCK_ENTITY_RENDER_DISTANCE = loadOptionWithDefaults("block_entity_render_distance",
        "obe.config.option.block_entity_render_distance",
        64,
        EMPTY_ACTION
    );

    public static Option<Boolean> OPTIMISED_CHESTS = loadOptionWithDefaults("optimized_chest",
        "obe.config.option.optimised_chests",
        !isIncompatible,
        RELOAD_CHUNKS_ACTION
    );

    public static Option<Boolean> CHEST_AMBIENT_OCCLUSION = loadOptionWithDefaults("chest_ambient_occlusion",
        "obe.config.option.chest_ao",
        false,
        RELOAD_RESOURCES_ACTION
    );

    public static Option<Boolean> OPTIMISED_BANNERS = loadOptionWithDefaults("optimized_banner",
        "obe.config.option.optimised_banners",
        true,
        RELOAD_CHUNKS_ACTION
    );

    public static Option<Boolean> BANNER_AMBIENT_OCCLUSION = loadOptionWithDefaults("banner_ambient_occlusion",
        "obe.config.option.banner_ao",
        true,
        RELOAD_RESOURCES_ACTION
    );

    public static Option<Boolean> OPTIMISED_SIGNS = loadOptionWithDefaults("optimized_sign",
        "obe.config.option.optimised_signs",
        true,
        RELOAD_CHUNKS_ACTION
    );

    public static Option<Boolean> SIGN_AMBIENT_OCCLUSION = loadOptionWithDefaults("sign_ambient_occlusion",
        "obe.config.option.sign_ao",
        true,
        RELOAD_RESOURCES_ACTION
    );

    public static Option<Boolean> SIGN_TEXT_CULLING = loadOptionWithDefaults("sign_text_culling",
        "obe.config.option.sign_text_culling",
        true,
        EMPTY_ACTION
    );

    public static Option<Boolean> OPTIMISED_SHULKER_BOXES = loadOptionWithDefaults("optimized_shulker_box",
        "obe.config.option.optimised_shulker_boxes",
        !isIncompatible,
        RELOAD_CHUNKS_ACTION
    );

    public static Option<Boolean> SHULKER_BOX_AMBIENT_OCCLUSION = loadOptionWithDefaults("shulker_box_ambient_occlusion",
        "obe.config.option.shulker_box_ao",
        false,
        RELOAD_RESOURCES_ACTION
    );

    public static Option<Boolean> SHULKER_BOX_BLOCK_STATE_CULLING = loadOptionWithDefaults("shulker_box_block_state_culling",
        "obe.config.option.shulker_box_block_state_culling",
        true,
        RELOAD_RESOURCES_ACTION
    );

    public static Option<Boolean> OPTIMISED_SKULLS = loadOptionWithDefaults("optimized_skull",
        "obe.config.option.optimised_skulls",
        true,
        RELOAD_CHUNKS_ACTION
    );

    public static Option<Boolean> SKULL_AMBIENT_OCCLUSION = loadOptionWithDefaults("skull_ambient_occlusion",
        "obe.config.option.skull_ao",
        false,
        RELOAD_RESOURCES_ACTION
    );

    public static Option<Boolean> CUSTOM_SKULLS = loadOptionWithDefaults("built_in_custom_skull",
        "obe.config.option.custom_skulls",
        true,
        RELOAD_RESOURCES_ACTION
    );

    public static Option<Boolean> OPTIMISED_BEDS = loadOptionWithDefaults("optimized_bed",
        "obe.config.option.optimised_beds",
        true,
        RELOAD_CHUNKS_ACTION
    );

    public static Option<Boolean> BED_AMBIENT_OCCLUSION = loadOptionWithDefaults("bed_ambient_occlusion",
        "obe.config.option.bed_ao",
        true,
        RELOAD_RESOURCES_ACTION
    );

    public static Option<Boolean> OPTIMISED_BELLS = loadOptionWithDefaults("optimized_bell",
        "obe.config.option.optimised_bells",
        !isIncompatible,
       RELOAD_CHUNKS_ACTION
    );

    public static Option<Boolean> BELL_AMBIENT_OCCLUSION = loadOptionWithDefaults("bell_ambient_occlusion",
        "obe.config.option.bell_ao",
        true,
        RELOAD_RESOURCES_ACTION
    );

    public static Option<Boolean> OPTIMISED_DECORATED_POTS = loadOptionWithDefaults("optimized_decorated_pot",
        "obe.config.option.optimised_decorated_pots",
        !isIncompatible,
        RELOAD_CHUNKS_ACTION
    );

    public static Option<Boolean> DECORATED_POT_AMBIENT_OCCLUSION = loadOptionWithDefaults("decorated_pot_ambient_occlusion",
        "obe.config.option.decorated_pot_ao",
        false,
        RELOAD_RESOURCES_ACTION
    );

    public static Option<Boolean> OPTIMISED_COPPER_GOLEMS = loadOptionWithDefaults("optimized_copper_golem",
        "obe.config.option.optimised_copper_golems",
        true,
        RELOAD_CHUNKS_ACTION
    );

    public static Option<Boolean> COPPER_GOLEM_AMBIENT_OCCLUSION = loadOptionWithDefaults("copper_golem_ambient_occlusion",
        "obe.config.option.copper_golem_ao",
        true,
        RELOAD_RESOURCES_ACTION
    );

    public static Option<Boolean> OPTIMISED_LECTERNS = loadOptionWithDefaults("optimized_lectern",
            "obe.config.option.optimised_lecterns",
            true,
            RELOAD_CHUNKS_ACTION
    );

    public static Option<Boolean> LECTERN_AMBIENT_OCCLUSION = loadOptionWithDefaults("lectern_ambient_occlusion",
            "obe.config.option.lectern_ao",
            true,
            RELOAD_RESOURCES_ACTION
    );

    public static Option<Boolean> OPTIMISED_SHELVES = loadOptionWithDefaults("optimized_shelf",
        "obe.config.option.optimised_shelves",
        true,
        RELOAD_CHUNKS_ACTION
    );

    public static Option<Boolean> OPTIMISED_CAMPFIRES = loadOptionWithDefaults("optimized_campfire",
        "obe.config.option.optimised_campfires",
        true,
        RELOAD_CHUNKS_ACTION
    );

    public static Option<Boolean> OPTIMISED_BEACONS = loadOptionWithDefaults("optimized_beacon",
        "obe.config.option.optimised_beacons",
        true,
        RELOAD_CHUNKS_ACTION
    );

    public static Option<Boolean> OPTIMISED_SPAWNERS = loadOptionWithDefaults("optimized_spawner",
        "obe.config.option.optimised_spawners",
        true,
        RELOAD_CHUNKS_ACTION
    );

    public static Option<Boolean> OPTIMISED_VAULTS = loadOptionWithDefaults("optimized_vault",
        "obe.config.option.optimised_vaults",
        true,
        RELOAD_CHUNKS_ACTION
    );

    public static Option<Boolean> OPTIMISED_BRUSHABLES = loadOptionWithDefaults("optimized_brushable",
        "obe.config.option.optimised_brushables",
        true,
        RELOAD_CHUNKS_ACTION
    );

    public static Option<Boolean> OPTIMISED_CUSHIONS = loadOptionWithDefaults("optimized_cushion",
        "obe.config.option.optimised_cushions",
        !isIncompatible,
        RELOAD_CHUNKS_ACTION
    );

    public static Option<Boolean> CUSHION_AMBIENT_OCCLUSION = loadOptionWithDefaults("cushion_ambient_occlusion",
        "obe.config.option.cushion_ao",
        false,
        RELOAD_RESOURCES_ACTION
    );

    // MODDED BLOCK ENTITIES

    public static Option<Boolean> OPTIMISED_PIPEZ_PIPES = loadOptionWithDefaults("optimized_pipez_pipes",
            "obe.config.option.optimized_pipez_pipes",
            true,
            RELOAD_CHUNKS_ACTION
    );

    public static Option<Boolean> VANILLIN_COMPAT = loadOptionWithDefaults("vanillin_compat",
            "obe.config.option.vanillin_compat",
            true,
            RELOAD_CHUNKS_ACTION
    );

    public static final Map<String, Option<Boolean>> GROUP_TOGGLE_SETTINGS = Map.ofEntries(
            Map.entry("chest", SettingsManager.OPTIMISED_CHESTS),
            Map.entry("banner", SettingsManager.OPTIMISED_BANNERS),
            Map.entry("shulker_box", SettingsManager.OPTIMISED_SHULKER_BOXES),
            Map.entry("skull", SettingsManager.OPTIMISED_SKULLS),
            Map.entry("bell", SettingsManager.OPTIMISED_BELLS),
            Map.entry("decorated_pot", SettingsManager.OPTIMISED_DECORATED_POTS),
            Map.entry("copper_golem_statue", SettingsManager.OPTIMISED_COPPER_GOLEMS),
            Map.entry("sign", SettingsManager.OPTIMISED_SIGNS),
            Map.entry("hanging_sign", SettingsManager.OPTIMISED_SIGNS),
            Map.entry("bed", SettingsManager.OPTIMISED_BEDS),
            Map.entry("lectern", SettingsManager.OPTIMISED_LECTERNS),
            Map.entry("pipez_pipes", SettingsManager.OPTIMISED_PIPEZ_PIPES)
    );

    public static void saveSettings() {
        Map<String, String> map = toMap(ALL_OPTIONS.values());
        Set<Runnable> actions = new HashSet<Runnable>();

        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(map, writer);
            }
            Set<String> allEntries = new HashSet<>();

            allEntries.addAll(map.keySet());
            allEntries.addAll(loadedSettings.keySet());
            for(String key : allEntries){
                if(!Objects.equals(map.get(key), loadedSettings.get(key))){
                    if(SettingsManager.ALL_OPTIONS.containsKey(key)){
                        Runnable action = SettingsManager.ALL_OPTIONS.get(key).getRunnable();
                        if(actions.add(action)) action.run();
                    }
                }
            }
            if(map != null) loadedSettings = map;
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static Map<String, String> toMap(Collection<Option<?>> options) {
        Map<String, String> map = new LinkedHashMap<>();
        for (Option<?> option : options) {
            if (option.getValue() != option.getDefaultValue()) map.put(option.getId(), option.getValue().toString());
        }
        return map;
    }

    private static Map<String, String> loadSettings() {
        try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
            Type type = new TypeToken<Map<String, String>>() {}.getType();
            Map<String, String> map = GSON.fromJson(reader, type);
            return map;
        } catch (Exception e) {
            OBE.LOGGER.info("[OBE] Config file not found or invalid, using default");
            return new HashMap<>();
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> T getOptionValue(String key, T defaultValue) {
        if(key.equals("sign_text_culling") && ModCompat.isSignTextBufferingEnabled()) return (T) (Boolean) false;
        if (loadedSettings == null || !loadedSettings.containsKey(key)) return null;
        else if (defaultValue instanceof Enum<?> e){
            return (T) Enum.valueOf(e.getDeclaringClass(), loadedSettings.get(key));
        }
        else if (defaultValue instanceof Float){
            return (T) Float.valueOf(loadedSettings.get(key));
        }
        else if (defaultValue instanceof Double){
            return (T) Double.valueOf(loadedSettings.get(key));
        }
        else if (defaultValue instanceof Integer){
            return (T) Integer.valueOf(loadedSettings.get(key));
        }
        else if (defaultValue instanceof Boolean){
            return (T) (Boolean) Boolean.parseBoolean(loadedSettings.get(key));
        }
        else return null;
    }

    private static <T> Option<T> loadOptionWithDefaults(String id, String name, T defaultValue, Runnable action) {
        T optionValue= getOptionValue(id, defaultValue);
        if (optionValue == null) optionValue = defaultValue;
        Option<T> option = new Option<T>(
                id,
                name,
                name + "_desc",
                optionValue,
                defaultValue,
                action
        );
        return option;
    }
}