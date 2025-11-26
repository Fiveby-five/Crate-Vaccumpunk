package com.solar.vacumpunk.content;

import com.solar.vacumpunk.BlockEntityReg;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.HolderLookup;

import java.util.*;

/**
 * 连接器方块实体，处理连接逻辑
 * 在电网设计中，连接只是用来连接两个子网，组网后的模型将在程序内部计算递归后给每个节点赋值
 */
public class ConnectorBlockEntity extends BlockEntity {
    private int tickCounter = 0;
    // 存储连接信息：目标位置 -> 连接类型（这里只有一种类型）
    private final Map<BlockPos, ConnectionType> connections = new HashMap<>();
    
    // 存储连接点信息：连接点 -> 目标连接点
    private final Map<ConnectionPoint, ConnectionPoint> connectionPoints = new HashMap<>();
    
    // 存储绑定信息，用于电线连接
    private BlockPos boundPos = null;

    public ConnectorBlockEntity(BlockPos pos, BlockState state) {
        super(BlockEntityReg.CONNECTOR_BLOCK_ENTITY.get(), pos, state);
    }

    /**
     * 处理方块被使用时的逻辑
     * @param player 玩家
     * @param hand 手
     */
    public void onUse(Player player, InteractionHand hand) {
        // 不再在这里处理连接逻辑，完全交给WireItem处理
        player.displayClientMessage(net.minecraft.network.chat.Component.literal("只能连接到另一个连接器"), true);
    }
    
    /**
     * 获取绑定位置
     * @return 绑定的位置
     */
    public BlockPos getBoundPos() {
        return boundPos;
    }
    
    /**
     * 清除绑定位置
     */
    public void clearBoundPos() {
        this.boundPos = null;
    }
    
    /**
     * 添加连接
     * 在电网设计中，连接只是用来连接两个子网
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
    
    /**
     * 清理所有连接（在方块被破坏时调用）
     */
    public void clearAllConnections() {
        // 通知所有连接的连接器断开连接
        for (BlockPos connectedPos : connections.keySet()) {
            BlockEntity connectedEntity = level.getBlockEntity(connectedPos);
            if (connectedEntity instanceof ConnectorBlockEntity connectedConnector) {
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
     * 检查是否已连接到指定位置
     * @param targetPos 目标方块位置
     * @return 是否已连接
     */
    public boolean isConnectedTo(BlockPos targetPos) {
        return connections.containsKey(targetPos);
    }
    
    /**
     * 获取所有连接
     * @return 连接映射
     */
    public Map<BlockPos, ConnectionType> getConnections() {
        return Collections.unmodifiableMap(connections);
    }
    
    /**
     * 添加连接点连接
     * @param point1 连接点1
     * @param point2 连接点2
     */
    public void addConnectionPoint(ConnectionPoint point1, ConnectionPoint point2) {
        connectionPoints.put(point1, point2);
        connectionPoints.put(point2, point1);
        setChanged();
        syncToClient();
    }
    
    /**
     * 移除连接点连接
     * @param point 连接点
     */
    public void removeConnectionPoint(ConnectionPoint point) {
        ConnectionPoint otherPoint = connectionPoints.remove(point);
        if (otherPoint != null) {
            connectionPoints.remove(otherPoint);
        }
        setChanged();
        syncToClient();
    }
    
    /**
     * 获取连接点的配对点
     * @param point 连接点
     * @return 配对的连接点
     */
    public ConnectionPoint getConnectedPoint(ConnectionPoint point) {
        return connectionPoints.get(point);
    }
    
    public void tick() {
        tickCounter++;
        if (tickCounter % 100 == 0) { // 每100 tick打印一次
            if (!connections.isEmpty()) {
                System.out.println("Connector at " + worldPosition + " has " + connections.size() + " connections");
            }
        }
    }
    
    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        
        // 保存连接信息
        ListTag connectionsList = new ListTag();
        for (Map.Entry<BlockPos, ConnectionType> entry : connections.entrySet()) {
            CompoundTag connectionTag = new CompoundTag();
            connectionTag.put("pos", NbtUtils.writeBlockPos(entry.getKey()));
            connectionTag.putString("type", entry.getValue().name());
            connectionsList.add(connectionTag);
        }
        tag.put("connections", connectionsList);
        
        // 保存连接点信息
        ListTag connectionPointsList = new ListTag();
        for (Map.Entry<ConnectionPoint, ConnectionPoint> entry : connectionPoints.entrySet()) {
            // 注意：由于ConnectionPoint不是标准的NBT类型，这里简化处理
            // 实际实现中需要序列化ConnectionPoint的详细信息
        }
        tag.put("connectionPoints", connectionPointsList);
        
        // 保存绑定位置
        if (boundPos != null) {
            tag.putLong("boundPos", boundPos.asLong());
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        
        // 加载连接信息
        connections.clear();
        if (tag.contains("connections")) {
            ListTag connectionsList = tag.getList("connections", CompoundTag.TAG_COMPOUND);
            for (int i = 0; i < connectionsList.size(); i++) {
                CompoundTag connectionTag = connectionsList.getCompound(i);
                BlockPos pos = NbtUtils.readBlockPos(connectionTag, "pos").orElse(null);
                if (pos != null) {
                    ConnectionType type = ConnectionType.valueOf(connectionTag.getString("type"));
                    connections.put(pos, type);
                }
            }
        }
        
        // 加载连接点信息
        connectionPoints.clear();
        // 简化处理，实际实现中需要反序列化ConnectionPoint
        
        // 加载绑定位置
        if (tag.contains("boundPos")) {
            boundPos = BlockPos.of(tag.getLong("boundPos"));
        } else {
            boundPos = null;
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