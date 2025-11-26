package com.solar.vacumpunk.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;
import java.util.HashMap;
import java.util.Map;

public class WireSection {
    private static final Map<String, WireSection> cache = new HashMap<>();
    
    private final float thickness;
    private final float length;
    private final float endYOffset;
    private final float vOffset;
    private final int[] color;

    public WireSection(float length, float thickness, float endYOffset, float vOffset, int[] color) {
        this.thickness = thickness;
        this.length = length;
        this.endYOffset = endYOffset;
        this.vOffset = vOffset;
        this.color = color;
    }

    public void render(VertexConsumer consumer, PoseStack poseStack, int packedLight, float yOffset){
        Matrix4f pose = poseStack.last().pose();
        float ht = thickness / 2;
        float r = color[0] / 255.0f;
        float g = color[1] / 255.0f;
        float b = color[2] / 255.0f;
        float a = color[3] / 255.0f;
        
        // Render two opposite faces for the wire segment
        for (int i = -1; i <= 1; i += 2) {
            addVertex(consumer, pose, ht, ht * i + yOffset, 0.0f, 0.0f, 0.5f + vOffset, r, g, b, a, packedLight);
            addVertex(consumer, pose, -ht, -ht * i + yOffset, 0.0f, 0.0f, 0.0f + vOffset, r, g, b, a, packedLight);
            addVertex(consumer, pose, -ht, -ht * i + endYOffset + yOffset, length * 1.01f, 1.0f, 0.0f + vOffset, r, g, b, a, packedLight);
            addVertex(consumer, pose, ht, ht * i + endYOffset + yOffset, length * 1.01f, 1.0f, 0.5f + vOffset, r, g, b, a, packedLight);
        }
    }

    private void addVertex(VertexConsumer consumer, Matrix4f pose, float x, float y, float z, float u, float v, float r, float g, float b, float a, int packedLight) {
        consumer.addVertex(pose, x, y, z)
                .setColor(r, g, b, a)
                .setUv(u, v)
                .setLight(packedLight)
                .setNormal(0.0f, 1.0f, 0.0f);
    }
    
    public String name() {
        return thickness + "," + length + "," + endYOffset + "," + vOffset;
    }

    public static WireSection getOrCreate(float length, float thickness, float endYOffset, float vOffset, int[] color) {
        String key = thickness + "," + length + "," + endYOffset + "," + vOffset;
        if (!cache.containsKey(key)) {
            cache.put(key, new WireSection(length, thickness, endYOffset, vOffset, color));
        }
        return cache.get(key);
    }
}