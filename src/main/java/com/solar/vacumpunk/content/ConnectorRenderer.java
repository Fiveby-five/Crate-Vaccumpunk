package com.solar.vacumpunk.content;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import org.joml.Matrix4f;

/**
 * 连接器渲染器，用于渲染连接线
 */
public class ConnectorRenderer implements BlockEntityRenderer<ConnectorBlockEntity> {
    
    public ConnectorRenderer(BlockEntityRendererProvider.Context context) {
    }
    
    @Override
    public void render(ConnectorBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        // 渲染连接线
        renderConnections(blockEntity, poseStack, buffer, packedLight);
    }
    
    /**
     * 渲染连接线
     * @param blockEntity 连接器方块实体
     * @param poseStack 姿态栈
     * @param buffer 缓冲源
     * @param packedLight 光照
     */
    private void renderConnections(ConnectorBlockEntity blockEntity, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        BlockPos pos = blockEntity.getBlockPos();
        
        // 遍历所有连接
        for (BlockPos targetPos : blockEntity.getConnections().keySet()) {
            // 渲染从当前连接器到目标连接器的线
            renderConnectionLine(pos, targetPos, poseStack, buffer, packedLight);
        }
    }
    
    /**
     * 渲染连接线段
     * @param startPos 起始位置
     * @param endPos 结束位置
     * @param poseStack 姿态栈
     * @param buffer 缓冲源
     * @param packedLight 光照
     */
    private void renderConnectionLine(BlockPos startPos, BlockPos endPos, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        // 获取顶点消费者
        VertexConsumer consumer = buffer.getBuffer(net.minecraft.client.renderer.RenderType.lines());
        
        // 计算起始和结束点的世界坐标（方块中心）
        double startX = startPos.getX() + 0.5;
        double startY = startPos.getY() + 0.5;
        double startZ = startPos.getZ() + 0.5;
        
        double endX = endPos.getX() + 0.5;
        double endY = endPos.getY() + 0.5;
        double endZ = endPos.getZ() + 0.5;
        
        // 添加线段顶点
        Matrix4f matrix = poseStack.last().pose();
        consumer.addVertex(matrix, (float)startX, (float)startY, (float)startZ)
                .setColor(0, 0, 0, 255) // 黑色线
                .setNormal(1, 0, 0);
        consumer.addVertex(matrix, (float)endX, (float)endY, (float)endZ)
                .setColor(0, 0, 0, 255) // 黑色线
                .setNormal(1, 0, 0);
    }
    
    @Override
    public boolean shouldRenderOffScreen(ConnectorBlockEntity blockEntity) {
        return true; // 允许在屏幕外渲染，以便连接线能正确显示
    }
}