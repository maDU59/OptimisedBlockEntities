package fr.madu59.obe.client.util;

import org.joml.Vector3f;

import net.minecraft.client.renderer.block.model.BakedQuad;

public class Backports {
    public static Vector3f getPos(BakedQuad quad, int vertexIndex) {
        int[] vertexData = quad.getVertices();
        int offset = vertexIndex * 8;

        float x = Float.intBitsToFloat(vertexData[offset]);
        float y = Float.intBitsToFloat(vertexData[offset + 1]);
        float z = Float.intBitsToFloat(vertexData[offset + 2]);

        return new Vector3f(x, y, z);
    }

    public static float getPos(BakedQuad quad, int vertexIndex, int axis) {
        if(axis == 0) return getPosX(quad, vertexIndex);
        if(axis == 1) return getPosY(quad, vertexIndex);
        if(axis == 2) return getPosZ(quad, vertexIndex);
        return 0.0f;
    }

    public static float getPosX(BakedQuad quad, int vertexIndex) {
        int[] vertexData = quad.getVertices();
        int offset = vertexIndex * 8;

        return Float.intBitsToFloat(vertexData[offset]);
    }

    public static float getPosY(BakedQuad quad, int vertexIndex) {
        int[] vertexData = quad.getVertices();
        int offset = vertexIndex * 8;

        return Float.intBitsToFloat(vertexData[offset + 1]);
    }

    public static float getPosZ(BakedQuad quad, int vertexIndex) {
        int[] vertexData = quad.getVertices();
        int offset = vertexIndex * 8;

        return Float.intBitsToFloat(vertexData[offset + 2]);
    }
}
