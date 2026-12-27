package fr.madu59.obe.client.model.bakery;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.RenderType;

public final class RecordingConsumer implements VertexConsumer {
    public final RenderType renderType;

    public RecordingConsumer(RenderType renderType) {
        this.renderType = renderType;
    }

    @Override
    public VertexConsumer addVertex(float f, float g, float h) {
        return this;
    }

    @Override
    public VertexConsumer setColor(int i, int j, int k, int l) {
        return this;
    }

    @Override
    public VertexConsumer setUv(float f, float g) {
        return this;
    }

    @Override
    public VertexConsumer setUv1(int i, int j) {
        return this;
    }

    @Override
    public VertexConsumer setUv2(int i, int j) {
        return this;
    }

    @Override
    public VertexConsumer setNormal(float f, float g, float h) {
        return this;
    }

    public RenderType getRenderType() {
        return renderType;
    }
}
