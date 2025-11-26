package com.solar.vacumpunk.content;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class CircuitConnectorBlockStateUpdater {
    
    /**
     * 更新方块的所有连接状态
     * @param level 世界
     * @param pos 方块位置
     * @return 更新后的方块状态
     */
    public static BlockState updateConnectivity(BlockState state, Level level, BlockPos pos) {
        // 检查所有六个方向的相邻方块
        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = pos.relative(direction);
            BlockState neighborState = level.getBlockState(neighborPos);
            
            // 检查相邻方块是否为同类型的电路连接方块
            boolean connected = neighborState.is(state.getBlock());
            
            // 根据方向更新连接状态
            state = updateConnectionState(state, direction, connected);
        }
        
        return state;
    }
    
    /**
     * 更新特定方向的连接状态
     * @param state 当前方块状态
     * @param direction 方向
     * @param connected 是否连接
     * @return 更新后的方块状态
     */
    public static BlockState updateConnectionState(BlockState state, Direction direction, boolean connected) {
        return switch (direction) {
            case NORTH -> state.setValue(CircuitConnectorBlock.SOUTH, connected);
            case EAST -> state.setValue(CircuitConnectorBlock.WEST, connected);
            case SOUTH -> state.setValue(CircuitConnectorBlock.NORTH, connected);
            case WEST -> state.setValue(CircuitConnectorBlock.EAST, connected);
            case UP -> state.setValue(CircuitConnectorBlock.DOWN, connected);
            case DOWN -> state.setValue(CircuitConnectorBlock.UP, connected);
        };
    }
}