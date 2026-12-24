package fr.madu59.obe.client.util.blockentity;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import com.mojang.authlib.properties.Property;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SkullBlockEntity;

import fr.madu59.obe.client.config.SettingsManager;
import fr.madu59.obe.client.renderer.blockentity.ext.BlockEntityExt;

public class SkullBlockUtil {

    public static Map<String, Identifier> BUILT_IN_TEXTURES = new HashMap<>();

    public static boolean hasBuiltInTexture(BlockEntity be) {
        if(!SettingsManager.CUSTOM_SKULLS.getValue()) return false;
        String textureValue = getBuiltInTextureValue(be);
        if(textureValue == null) {
            ((BlockEntityExt) be).obe$hasSpecialRenderer(false);
            return false;
        }
        return SkullBlockUtil.BUILT_IN_TEXTURES.containsKey(textureValue);
    }

    public static Identifier getBuiltInTexture(BlockEntity be) {
        return SkullBlockUtil.BUILT_IN_TEXTURES.get(getBuiltInTextureValue(be));
    }

    public static String getBuiltInTextureValue(BlockEntity be) {
        if(be instanceof SkullBlockEntity skullBe) {
            if(skullBe.getOwnerProfile() == null || !SettingsManager.CUSTOM_SKULLS.getValue()) return null;
            Collection<Property> properties = skullBe.getOwnerProfile().partialProfile().properties().get("textures");
            String textureValue = properties.stream()
            .map(Property::value)
            .findFirst()
            .orElse(null);
            return textureValue;
        }
        else return null;
    }
}
