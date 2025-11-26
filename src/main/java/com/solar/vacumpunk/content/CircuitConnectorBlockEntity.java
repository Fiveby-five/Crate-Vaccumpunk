package com.solar.vacumpunk.content;

import com.solar.vacumpunk.BlockEntityReg;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.HolderLookup;

import java.util.*;

public class CircuitConnectorBlockEntity extends BlockEntity {
    private int tickCounter = 0;
    
    // 存储连接信息：目标位置 -> 连接类型
    private final Map<BlockPos, ConnectionType> connections = new HashMap<>();

    public CircuitConnectorBlockEntity(BlockPos pos, BlockState state) {
        super(BlockEntityReg.CIRCUIT_CONNECTOR_BLOCK_ENTITY.get(), pos, state);
    }

    /**
     * 清理所有连接（在方块被破坏时调用）
     */
    public void clearAllConnections() {
        // 通知所有连接的连接器断开连接
        for (BlockPos connectedPos : connections.keySet()) {
            BlockEntity connectedEntity = level.getBlockEntity(connectedPos);
            if (connectedEntity instanceof CircuitConnectorBlockEntity connectedConnector) {
                connectedConnector.removeConnection(this.worldPosition);
                connectedConnector.setChanged();
                
                // 如果在服务端，标记区块已更改
                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.getChunkSource().blockChanged(connectedPos);
                }
            }
        }
        
        // 清空本地连接
        connections.clear();
        setChanged();
        syncToClient();
    }
    
    /**
     * 添加连接
     * @param targetPos 目标方块位置
     */
    public void addConnection(BlockPos targetPos) {
        connections.put(targetPos, ConnectionType.NETWORK_CONNECTION);
        setChanged();
        syncToClient();
    }
    
    /**
     * 移除连接
     * @param targetPos 目标方块位置
     */
    public void removeConnection(BlockPos targetPos) {
        connections.remove(targetPos);
        setChanged();
        syncToClient();
    }
    
    /**
     * 同步数据到客户端
     */
    private void syncToClient() {
        if (level instanceof ServerLevel serverLevel) {
            // 发送更新数据包到客户端
            serverLevel.getChunkSource().blockChanged(worldPosition);
        }
    }
    
    public void tick() {
        tickCounter++;
        if (tickCounter % 100 == 0) { // 每100 tick打印一次
            if (!connections.isEmpty()) {
                System.out.println("Circuit Connector at " + worldPosition + " has " + connections.size() + " connections");
            }
        }
    }
    
    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        
        // 保存连接信息
        CompoundTag connectionsTag = new CompoundTag();
        for (Map.Entry<BlockPos, ConnectionType> entry : connections.entrySet()) {
            connectionsTag.putString(entry.getKey().toString(), entry.getValue().name());
        }
        tag.put("connections", connectionsTag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        
        // 加载连接信息
        connections.clear();
        if (tag.contains("connections")) {
            CompoundTag connectionsTag = tag.getCompound("connections");
            for (String key : connectionsTag.getAllKeys()) {
                BlockPos pos = BlockPos.parseString(key).orElse(BlockPos.ZERO);
                ConnectionType type = ConnectionType.valueOf(connectionsTag.getString(key));
                connections.put(pos, type);
            }
        }
    }
    
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }
}