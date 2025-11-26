package com.solar.vacumpunk.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.solar.vacumpunk.content.ConnectorBlockEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import static com.solar.vacumpunk.client.WireRenderingConfig.*;
import static com.solar.vacumpunk.client.TempWire.*;

public class ConnectorRenderer implements BlockEntityRenderer<ConnectorBlockEntity> {
    public static final int[] WIRE_COLOR1 = { 0, 0, 0, 255 }; // 黑色
    public static final int[] WIRE_COLOR2 = { 32, 32, 32, 255 }; // 深灰色
    
    // 用于调试的临时连接存储
    private static final Set<TempWire> tempWires = new HashSet<>();
    
    public static void addTempWire(BlockPos pos1, BlockPos pos2) {
        tempWires.add(new TempWire(pos1, pos2));
        tempWires.add(new TempWire(pos2, pos1)); // 添加反向连接避免重复渲染问题
    }
    
    public static void clearTempWires() {
        tempWires.clear();
    }

    public ConnectorRenderer(BlockEntityRendererProvider.Context context) {
        super();
    }

    @Override
    public void render(ConnectorBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        BlockPos pos = blockEntity.getBlockPos();
        
        // 渲染临时调试线缆
        for (TempWire tempWire : tempWires) {
            if (tempWire.pos1.equals(pos)) {
                poseStack.pushPose();
                renderConnection(pos, tempWire.pos2, poseStack, buffer, blockEntity.getLevel());
                poseStack.popPose();
            }
        }
        
        // 渲染连接线
        for (Map.Entry<BlockPos, com.solar.vacumpunk.content.ConnectionType> entry : blockEntity.getConnections().entrySet()) {
            BlockPos targetPos = entry.getKey();
            
            // 为了避免重复渲染，只渲染一次每对连接
            if (!shouldRenderConnection(pos, targetPos))
                continue;

            poseStack.pushPose();
            renderConnection(pos, targetPos, poseStack, buffer, blockEntity.getLevel());
            poseStack.popPose();
        }
    }

    public boolean shouldRenderConnection(BlockPos pos, BlockPos endPos){
        // 为了避免重复渲染，只渲染一次每对连接
        // 使用统一的比较方法确保连接的两端总有一端会渲染
        return pos.compareTo(endPos) < 0;
    }

    public void renderConnection(BlockPos pos, BlockPos endPos, PoseStack poseStack, MultiBufferSource buffer, net.minecraft.world.level.Level level){
        if(!shouldRenderConnection(pos, endPos)){
            return;
        }

        // 使用黑色纹理
        ResourceLocation texture = ResourceLocation.fromNamespaceAndPath("createvacumpunk", "textures/wire/black.png");

        double distance = pos.getCenter().distanceTo(endPos.getCenter());
        int sections = (int) Math.ceil(distance * SECTIONS_PER_METER);
        Vector3f direction = endPos.getCenter().subtract(pos.getCenter()).normalize().toVector3f();

        Wire wire = new Wire(direction, (float) distance, sections, WIRE_COLOR1, WIRE_COLOR2);
        VertexConsumer consumer = buffer.getBuffer(ModRenderTypes.wire(texture));

        poseStack.pushPose();
        poseStack.translate(0.5f, 0.5f, 0.5f);
        poseStack.mulPose(new Matrix4f().rotateTowards(wire.getDirection(), wire.getUp()));

        for (int i = 0; i < wire.getSections().size(); i++) {
            Pair<WireSection, Float> pair = wire.getSections().get(i);

            float sectionOffset = wire.getSectionLength() * i;
            Vector3f lightPos = pos.getCenter().toVector3f()
                    .add(wire.getDirection().mul(sectionOffset))
                    .add(wire.getUp().mul(pair.getSecond()));
            BlockPos lightBlockPos = BlockPos.containing(new Vec3(lightPos));
            int block = level.getBrightness(LightLayer.BLOCK, lightBlockPos);
            int sky = level.getBrightness(LightLayer.SKY, lightBlockPos);

            pair.getFirst().render(consumer, poseStack, LightTexture.pack(block, sky), pair.getSecond());

            poseStack.translate(0.0f, 0.0f, wire.getSectionLength());
        }

        poseStack.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(ConnectorBlockEntity blockEntity) {
        return true;
    }

    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox(ConnectorBlockEntity blockEntity) {
        return net.minecraft.world.phys.AABB.INFINITE;
    }

    private int[] calculateLighting(BlockEntity entity, Vector3f pos1, Vector3f pos2) {
        BlockPos blockPos1 = entity.getBlockPos().offset(
                (int) Math.floor(pos1.x()),
                (int) Math.floor(pos1.y()),
                (int) Math.floor(pos1.z())
        );
        
        BlockPos blockPos2 = entity.getBlockPos().offset(
                (int) Math.floor(pos2.x()),
                (int) Math.floor(pos2.y()),
                (int) Math.floor(pos2.z())
        );

        int sky1 = entity.getLevel().getBrightness(LightLayer.SKY, blockPos1);
        int block1 = entity.getLevel().getBrightness(LightLayer.BLOCK, blockPos1);
        int sky2 = entity.getLevel().getBrightness(LightLayer.SKY, blockPos2);
        int block2 = entity.getLevel().getBrightness(LightLayer.BLOCK, blockPos2);

        return new int[]{Math.max(block1, block2), Math.max(sky1, sky2)};
    }

    private float catenary(double x, double length, int sections) {
        double a = WireRenderingConfig.SAG_FACTOR;
        double t = (x / sections * 2 - 1);
        return (float) ((Math.cosh(t) - Math.cosh(1.0f)) * a);
    }

    private boolean isVertical(Vector3f vec, Vector3f up) {
        return vec.equals(up, 0.001f) || vec.equals(new Vector3f(up).mul(-1.0f), 0.001f);
    }
}