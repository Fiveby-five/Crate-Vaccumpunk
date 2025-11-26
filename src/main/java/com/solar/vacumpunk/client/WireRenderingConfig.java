package com.solar.vacumpunk.client;

/**
 * 线缆渲染配置类
 * 用于控制连接器之间线缆的渲染效果
 */
public class WireRenderingConfig {
    /**
     * 线缆下垂程度，值越大下垂越明显
     * 默认值: 0.1f
     */
    public static float SAG_FACTOR = 0.05f;
    
    /**
     * 线缆粗细
     * 默认值: 0.03125f (1/32)
     */
    public static float WIRE_THICKNESS = 0.05f;
    
    /**
     * 每米的分段数，影响线缆的平滑度
     * 默认值: 8
     */
    public static int SECTIONS_PER_METER = 8;
}