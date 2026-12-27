package fr.madu59.obe.client.mixin.model;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

import org.spongepowered.asm.mixin.Mixin;

import fr.madu59.obe.client.model.bakery.RecordingConsumer;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

@Mixin(TextureAtlasSprite.class)
public class TextureAtlasSpriteMixin {
    @WrapMethod(method = "wrap")
    public VertexConsumer pbe$wrap(VertexConsumer vertexConsumer, Operation<VertexConsumer> original) {
        if(vertexConsumer instanceof RecordingConsumer recordingConsumer) {
            recordingConsumer.setMaterial((TextureAtlasSprite) (Object) this);
            return recordingConsumer;
        }
        else return original.call(vertexConsumer);
    }
}
