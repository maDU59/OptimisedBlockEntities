package fr.madu59.obe.client.util.blockentity;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import com.mojang.authlib.properties.Property;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SkullBlockEntity;

import fr.madu59.obe.client.config.SettingsManager;
import fr.madu59.obe.client.renderer.blockentity.ext.BlockEntityExt;

public class SkullBlockUtil {

    public static Map<String, ResourceLocation> BUILT_IN_TEXTURES = new HashMap<>();

    public static boolean hasBuiltInTexture(BlockEntity be) {
        if(!SettingsManager.CUSTOM_SKULLS.getValue()) return false;
        String textureValue = getTextureValue(be);
        if(textureValue == null) {
            ((BlockEntityExt) be).obe$hasSpecialRenderer(false);
            return false;
        }
        return SkullBlockUtil.BUILT_IN_TEXTURES.containsKey(textureValue);
    }

    public static ResourceLocation getBuiltInTexture(BlockEntity be) {
        if(!SettingsManager.CUSTOM_SKULLS.getValue()) return null;
        String textureValue = getTextureValue(be);
        if(textureValue == null) {
            ((BlockEntityExt) be).obe$hasSpecialRenderer(false);
            return null;
        }
        return SkullBlockUtil.BUILT_IN_TEXTURES.get(textureValue);
    }

    public static String getTextureValue(BlockEntity be) {
        if(be instanceof SkullBlockEntity skullBe) {
            if(skullBe.getOwnerProfile() == null || !SettingsManager.CUSTOM_SKULLS.getValue()) return null;
            Collection<Property> properties = skullBe.getOwnerProfile().gameProfile().getProperties().get("textures");
            String textureValue = properties.stream()
            .map(Property::value)
            .findFirst()
            .orElse(null);
            return textureValue;
        }
        else return null;
    }

    public static Object getModelKey(BlockEntity be) {
        if(be instanceof SkullBlockEntity skullBe) {
            BlockEntityRenderer<?> renderer = Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(be);
            if(renderer instanceof SkullBlockRenderer skullRenderer) {
                return SkullBlockRenderer.getRenderType(((AbstractSkullBlock)be.getBlockState().getBlock()).getType(), skullBe.getOwnerProfile());
            }
            else return null;
        }
        else return null;
    }
}
