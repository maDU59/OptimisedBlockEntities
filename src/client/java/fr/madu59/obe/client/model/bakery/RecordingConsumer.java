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
    public VertexConsumer vertex(double f, double g, double h) {
        return this;
    }

    @Override
    public VertexConsumer color(int i, int j, int k, int l) {
        return this;
    }

    @Override
    public VertexConsumer uv(float f, float g) {
        return this;
    }

    @Override
    public VertexConsumer overlayCoords(int i, int j) {
        return this;
    }

    @Override
    public VertexConsumer uv2(int i, int j) {
        return this;
    }

    @Override
    public VertexConsumer normal(float f, float g, float h) {
        return this;
    }

    @Override
    public void endVertex() {

    }

    @Override
    public void defaultColor(int i, int j, int k, int l) {

    }

    @Override
    public void unsetDefaultColor() {

    }

    @Override
    public void putBulkData(PoseStack.Pose pose, BakedQuad quad, float[] brightness, float r, float g, float b, int[] lightmapCoord, int overlay, boolean reuse) {
        if(r != 1.0f || g != 1.0f || b != 1.0f) throw new IllegalStateException("RecordingConsumer does not support colored quads");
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
}
