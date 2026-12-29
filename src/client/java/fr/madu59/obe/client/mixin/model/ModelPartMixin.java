package fr.madu59.obe.client.mixin.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.FastColor;

import org.spongepowered.asm.mixin.Mixin;

import fr.madu59.obe.client.model.bakery.ModelBaker;
import fr.madu59.obe.client.model.bakery.RecordingConsumer;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

@Mixin(ModelPart.class)
public class ModelPartMixin {
    @WrapMethod(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;IIFFFF)V")
    private void obe$wrapRender(PoseStack poseStack, VertexConsumer vertexConsumer, int i, int j, float red, float green, float blue, float alpha, Operation<Void> original){
        if(vertexConsumer instanceof RecordingConsumer recordingConsumer) {
            int color = FastColor.ARGB32.color(
                    Math.round(alpha * 255.0F),
                    Math.round(red * 255.0F),
                    Math.round(green * 255.0F),
                    Math.round(blue * 255.0F)
            );
            ModelBaker.getCollector().submitModelPart((ModelPart) (Object) this, poseStack, recordingConsumer.getRenderType(), recordingConsumer.getMaterial(), color);
        }
        else original.call(poseStack, vertexConsumer, i, j, red, green, blue, alpha);
    }
}
