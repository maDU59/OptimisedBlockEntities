package fr.madu59.obe.client.compat.signs;

import java.util.Collection;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.HangingSignRenderer;
import net.minecraft.client.renderer.blockentity.StandingSignRenderer;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntityType;

import fr.madu59.obe.client.api.registry.RegistryApi;
import fr.madu59.obe.client.registry.Registry;
import fr.madu59.obe.client.resources.ResourceUtil;

public class ModdedSignsDetection {
    public static void init() {
        for(Map.Entry<BlockEntityType<?>, BlockEntityRenderer<?, ?>> entry : Minecraft.getInstance().getBlockEntityRenderDispatcher().renderers.entrySet()) {
            BlockEntityRenderer<?, ?> beRenderer = entry.getValue();
            if(beRenderer.getClass() == StandingSignRenderer.class) {
                BlockEntityType<?> beType = entry.getKey();
                if(isValid(beType, "sign")){
                    RegistryApi.registerBlockEntityType("sign", beType);
                }
            }
            else if(beRenderer.getClass() == HangingSignRenderer.class) {
                BlockEntityType<?> beType = entry.getKey();
                if(isValid(beType, "hanging_sign")){
                    RegistryApi.registerBlockEntityType("hanging_sign", beType);
                }
            }
        }
    }

    private static boolean isValid(BlockEntityType<?> beType, String group) {
        if(beType != BlockEntityType.SIGN && beType != BlockEntityType.HANGING_SIGN && !Registry.isSupported(group, beType)) {
            Identifier id = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(beType);
            if(id == null){
                return false;
            }

            String namespace = id.getNamespace();
            Collection<SpriteId> sprites;
            if(group.equals("sign")){
                sprites = Sheets.SIGN_SPRITES.values();
            }
            else if(group.equals("hanging_sign")){
                sprites = Sheets.HANGING_SIGN_SPRITES.values();
            }
            else{
                return false;
            }

            for(SpriteId sprite : sprites){
                if(sprite.texture().getNamespace().equals(namespace) && ResourceUtil.getSprite(sprite.texture()) != ResourceUtil.getSprite(MissingTextureAtlasSprite.getLocation())){
                    return true;
                }
            }
        }
        return false;
    }
}
