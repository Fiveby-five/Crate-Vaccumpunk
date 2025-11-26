package com.solar.vacumpunk.client;

import org.joml.Vector3f;

import java.util.*;

import static com.solar.vacumpunk.client.WireRenderingConfig.SAG_FACTOR;

public class Wire {
    private static final Vector3f GLOBAL_UP = new Vector3f(0.0f, 1.0f, 0.0f);

    private final List<Pair<WireSection, Float>> sections = new ArrayList<>();

    private final Vector3f direction;
    private final Vector3f up;
    private final float sectionLength;

    public Wire(Vector3f direction, float distance, int sectionsAmount, int[] color1, int[] color2) {
        this.direction = direction;
        up = calculateUp(direction);
        sectionLength = distance / sectionsAmount;

        float catenaryScalar = new Vector3f(up).mul(GLOBAL_UP).length();
        float lastCatenary = 0.0f;
        for (int i = 1; i <= sectionsAmount; i++) {
            float catenary = catenary(i, distance, sectionsAmount) * catenaryScalar;
            int[] color = (i % 2 == 0) ? color1 : color2;
            WireSection section = WireSection.getOrCreate(sectionLength, 0.03125f, catenary - lastCatenary, (i % 2 == 0) ? 0.5f : 0.0f, color);
            lastCatenary = catenary;
            sections.add(Pair.of(section, lastCatenary));
        }
    }

    private Vector3f calculateUp(Vector3f direction) {
        // 确保方向向量是单位向量
        Vector3f normalizedDirection = new Vector3f(direction).normalize();
        
        // 首先尝试使用Z轴(0,0,1)作为参考向量
        Vector3f zAxis = new Vector3f(0.0f, 0.0f, 1.0f);
        Vector3f right = new Vector3f(normalizedDirection).cross(zAxis);
        if (right.length() > 0.001f) {
            Vector3f up = right.normalize().cross(normalizedDirection);
            return up.normalize();
        }
        
        // 如果失败（方向向量与Z轴平行），使用X轴(1,0,0)
        Vector3f xAxis = new Vector3f(1.0f, 0.0f, 0.0f);
        right = new Vector3f(normalizedDirection).cross(xAxis);
        if (right.length() > 0.001f) {
            Vector3f up = right.normalize().cross(normalizedDirection);
            return up.normalize();
        }
        
        // 如果还失败，使用全局上向量(0,1,0)
        right = new Vector3f(normalizedDirection).cross(GLOBAL_UP);
        if (right.length() > 0.001f) {
            Vector3f up = right.normalize().cross(normalizedDirection);
            return up.normalize();
        }
        
        // 如果所有尝试都失败（理论上不应该发生），返回默认上向量
        return new Vector3f(0.0f, 1.0f, 0.0f);
    }

    private float catenary(double x, double length, int sections) {
        double a = SAG_FACTOR;
        double t = (x / sections * 2 - 1);
        return (float) ((Math.cosh(t) - Math.cosh(1.0f)) * a);
    }

    public Vector3f getDirection() {
        return new Vector3f(direction);
    }

    public Vector3f getUp() {
        return new Vector3f(up);
    }

    public float getSectionLength() {
        return sectionLength;
    }

    public List<Pair<WireSection, Float>> getSections() {
        return Collections.unmodifiableList(sections);
    }
}