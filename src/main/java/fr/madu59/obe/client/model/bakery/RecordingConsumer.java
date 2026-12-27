package fr.madu59.obe.client.model.bakery;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public final class RecordingConsumer implements VertexConsumer {
    public final RenderType renderType;
    public TextureAtlasSprite material;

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

    @Override
    public void putBulkData(PoseStack.Pose pose, BakedQuad quad, float[] brightness, float r, float g, float b, float a, int[] lightmapCoord, int overlay, boolean reuse) {
        if(r != 1.0f || g != 1.0f || b != 1.0f || a != 1.0f) throw new IllegalStateException("RecordingConsumer does not support colored quads");
        ModelBaker.getCollector().putQuad(new RecordedQuad(quad, pose));
    }

    public RenderType getRenderType() {
        return renderType;
    }

    public TextureAtlasSprite getMaterial() {
        return material;
    }

    public void setMaterial(TextureAtlasSprite material) {
        this.material = material;
    }

    public record RecordedQuad(BakedQuad bakedQuad, PoseStack.Pose pose){};
}
