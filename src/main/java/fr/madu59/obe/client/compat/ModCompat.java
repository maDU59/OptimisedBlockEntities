package fr.madu59.obe.client.compat;

import java.util.Arrays;
import java.util.List;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.level.block.entity.BlockEntityType;

import fr.madu59.obe.OBE;
import fr.madu59.obe.client.api.registry.RegistryApi;
import fr.madu59.obe.client.compat.amendments.AmendmentsCompat;
import fr.madu59.obe.client.compat.clayworks.ClayworksCompat;
import fr.madu59.obe.client.compat.emf.EMFCompat;
import fr.madu59.obe.client.compat.entityculling.EntityCullingCompat;
import fr.madu59.obe.client.compat.fancyworldanimations.FancyWorldAnimationsCompat;
import fr.madu59.obe.client.compat.framedblocks.FramedBlocksCompat;
import fr.madu59.obe.client.compat.immediatelyfast.ImmediatelyFastCompat;
import fr.madu59.obe.client.compat.iris.IrisCompat;
import fr.madu59.obe.client.compat.lootr.LootrCompat;
import fr.madu59.obe.client.compat.pipez.PipezCompat;
import fr.madu59.obe.client.compat.sophisticatedstorage.SophisticatedStorageCompat;
import fr.madu59.obe.client.compat.vanillin.VanillinCompat;
import fr.madu59.obe.client.config.SettingsManager;
import fr.madu59.obe.client.model.bakery.Submit;
import fr.madu59.obe.client.platform.PlatformHelper;

public class ModCompat {
    private final static boolean isIrisLoaded = PlatformHelper.isModLoaded("iris") || PlatformHelper.isModLoaded("oculus");
    private final static boolean isSodiumLoaded = PlatformHelper.isModLoaded("sodium") || PlatformHelper.isModLoaded("embeddium");
    private static boolean isEMFLoaded = PlatformHelper.isModLoaded("entity_model_features");
    private final static boolean isAmendmentsLoaded = PlatformHelper.isModLoaded("amendments");
    private final static boolean isVanillinLoaded = PlatformHelper.isModLoaded("vanillin");

    private static final List<String> incompatibleMods = Arrays.asList("optifine","optifabric");

    public static void init(){
        runSafe("lootr", () -> LootrCompat.init());
        runSafe("entityculling", () -> EntityCullingCompat.init());
        runSafe("pipez", () -> PipezCompat.init());
        runSafe("fwa", () -> FancyWorldAnimationsCompat.init());
        runSafe("amendments", () -> AmendmentsCompat.init());
        runSafe("clayworks", () -> ClayworksCompat.init());
        runSafe("framedblocks", () -> FramedBlocksCompat.init());
        runSafe("sophisticatedstorage", () -> SophisticatedStorageCompat.init());
    }

    public static void runSafe(String modId, Runnable runnable){
        if(PlatformHelper.isModLoaded(modId)) {
            try{
                runnable.run();
            }
            catch(Error e){
                OBE.LOGGER.warn("Incompatible version of {} used, if you are using the latest one, please report that to OBE's author.", PlatformHelper.getModName(modId));
            }
        }
    }

    public static void onWorldLoad(){

    }

    public static boolean isIrisLoaded(){
        return isIrisLoaded;
    }

    public static boolean isSodiumLoaded(){
        return isSodiumLoaded;
    }

    public static boolean isEMFLoaded(){
        return isEMFLoaded;
    }

    public static boolean isAmendmentsLoaded(){
        return isAmendmentsLoaded;
    }

    public static boolean isVanillinLoaded(){
        return isVanillinLoaded;
    }

    public static boolean isShadowPass(){
        if(isIrisLoaded()) return IrisCompat.isShadowPass();
        else return false;
    }

    public static void applyEMFRestPose(ModelPart root, Submit submit){
        if(isEMFLoaded() && SettingsManager.EMF_COMPAT.getValue()) {
            try{
                EMFCompat.applyRestPose(root, submit);
            }
            catch(Error e){
                OBE.LOGGER.warn("Incompatible version of EMF used, if you are using the latest one, please report that to OBE's author.");
                isEMFLoaded = false;
            }
        }
    }

    public static boolean isSignTextBufferingEnabled() {
        if(PlatformHelper.isModLoaded("immediatelyfast")) return ImmediatelyFastCompat.isSignTextBufferingEnabled();
        else return false;
    }

    public static void preventConflictsWithVanillin() {
        if(isVanillinLoaded() && SettingsManager.VANILLIN_COMPAT.getValue()) {
            try{
                VanillinCompat.preventConflicts();
            }
            catch(Error e){
                OBE.LOGGER.warn("Incompatible version of vanillin used, if you are using the latest one, please report that to OBE's author.");
            }
        }
    }

    public static boolean isIncompatibilityDetected(){
        for(String mod : incompatibleMods){
            if(PlatformHelper.isModLoaded(mod)) return true;
        }
        return false;
    }

    public static String getIncompatibleMod(){
        for(String mod : incompatibleMods){
            if(PlatformHelper.isModLoaded(mod)) return PlatformHelper.getModName(mod);
        }
        return null;
    }

    public static void registerSubGroupModelKey(String group, String subGroup, BlockEntityType<?> beType){
        if(subGroup == null) return;

        if(subGroup.equals("lootr")){
            if(group.equals("chest")) ModCompat.runSafe("lootr", () -> RegistryApi.registerModelKey(LootrCompat::getChestCacheKey, beType));
            if(group.equals("shulker_box")) ModCompat.runSafe("lootr", () -> RegistryApi.registerModelKey(LootrCompat::getShulkerBoxCacheKey, beType));
        }
    }
}
