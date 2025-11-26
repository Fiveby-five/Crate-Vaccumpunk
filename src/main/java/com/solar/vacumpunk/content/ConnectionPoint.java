package com.solar.vacumpunk.content;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/**
 * 连接点类，用于表示方块上的连接位置
 */
public class ConnectionPoint {
    private final BlockPos blockPos; // 方块位置
    private final Direction face; // 连接面
    private final double offsetX; // X轴偏移
    private final double offsetY; // Y轴偏移
    private final double offsetZ; // Z轴偏移
    
    public ConnectionPoint(BlockPos blockPos, Direction face, double offsetX, double offsetY, double offsetZ) {
        this.blockPos = blockPos;
        this.face = face;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.offsetZ = offsetZ;
    }
    
    public BlockPos getBlockPos() {
        return blockPos;
    }
    
    public Direction getFace() {
        return face;
    }
    
    public double getOffsetX() {
        return offsetX;
    }
    
    public double getOffsetY() {
        return offsetY;
    }
    
    public double getOffsetZ() {
        return offsetZ;
    }
    
    /**
     * 获取连接点的世界坐标
     * @return 连接点的精确位置
     */
    public double[] getWorldPosition() {
        return new double[] {
            blockPos.getX() + 0.5 + offsetX,
            blockPos.getY() + 0.5 + offsetY,
            blockPos.getZ() + 0.5 + offsetZ
        };
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof ConnectionPoint)) return false;
        
        ConnectionPoint that = (ConnectionPoint) obj;
        return this.blockPos.equals(that.blockPos) && 
               this.face == that.face &&
               Double.compare(this.offsetX, that.offsetX) == 0 &&
               Double.compare(this.offsetY, that.offsetY) == 0 &&
               Double.compare(this.offsetZ, that.offsetZ) == 0;
    }
    
    @Override
    public int hashCode() {
        int result = blockPos.hashCode();
        result = 31 * result + face.hashCode();
        result = 31 * result + Double.hashCode(offsetX);
        result = 31 * result + Double.hashCode(offsetY);
        result = 31 * result + Double.hashCode(offsetZ);
        return result;
    }
}