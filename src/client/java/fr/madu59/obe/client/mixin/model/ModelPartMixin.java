package fr.madu59.obe.client.mixin.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;

import org.spongepowered.asm.mixin.Mixin;

import fr.madu59.obe.client.model.bakery.ModelBaker;
import fr.madu59.obe.client.model.bakery.RecordingConsumer;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

@Mixin(ModelPart.class)
public class ModelPartMixin {
    @WrapMethod(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V")
    private void obe$wrapRender(PoseStack poseStack, VertexConsumer vertexConsumer, int i, int j, int k, Operation<Void> original){
        if(vertexConsumer instanceof RecordingConsumer recordingConsumer) {
            System.out.println("Submitting model part: " + this + " with render type: " + recordingConsumer.getRenderType());
            ModelBaker.getCollector().submitModelPart((ModelPart) (Object) this, poseStack, recordingConsumer.getRenderType(), recordingConsumer.getMaterial(), -1);
        }
        else original.call(poseStack, vertexConsumer, i, j, k);
    }
}
