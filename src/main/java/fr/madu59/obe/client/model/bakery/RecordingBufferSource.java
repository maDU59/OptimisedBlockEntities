package fr.madu59.obe.client.model.bakery;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

public final class RecordingBufferSource implements MultiBufferSource {
    public VertexConsumer getBuffer(RenderType type) {
        if(type.name.contains("glint")) ModelBaker.getCollector().throwOrFail("Glint render types are not supported by OBE's model baker");
        return new RecordingConsumer(type);
    }
}