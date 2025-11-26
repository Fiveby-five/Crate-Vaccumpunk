package com.solar.vacumpunk.content;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;

/**
 * 电线物品，用于连接两个连接器
 * 在电网设计中，连接只是用来连接两个子网，不需要输入输出的概念
 */
public class WireItem extends Item {
    public WireItem(Properties properties) {
        super(properties);
    }
    
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        InteractionHand hand = context.getHand();
        
        if (level.isClientSide || player == null) {
            return InteractionResult.SUCCESS;
        }
        
        // 检查点击的是否是连接器方块
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof ConnectorBlockEntity connector) {
            ItemStack stack = player.getItemInHand(hand);
            
            // 获取物品上存储的绑定信息
            BlockPos boundPos = getBoundPos(stack);
            
            if (boundPos == null) {
                // 第一次使用，绑定起始点
                setBoundPos(stack, pos);
                player.displayClientMessage(Component.translatable("message.vacumpunk.wire_bound", pos.getX(), pos.getY(), pos.getZ()), true);
                return InteractionResult.SUCCESS;
            } else {
                // 第二次使用，尝试连接
                if (boundPos.equals(pos)) {
                    // 不能连接到自己
                    player.displayClientMessage(Component.translatable("message.vacumpunk.wire_self_connect"), true);
                    clearBoundPos(stack);
                    return InteractionResult.SUCCESS;
                }
                
                // 检查目标是否也是连接器
                BlockEntity targetEntity = level.getBlockEntity(boundPos);
                if (targetEntity instanceof ConnectorBlockEntity targetConnector) {
                    // 执行连接
                    connectConnectors(targetConnector, connector, (ServerLevel) level);
                    player.displayClientMessage(Component.translatable("message.vacumpunk.wire_connected"), true);
                    
                    // 消耗物品
                    if (!player.isCreative()) {
                        stack.shrink(1);
                    }
                    
                    // 清除绑定信息
                    clearBoundPos(stack);
                    return InteractionResult.SUCCESS;
                } else {
                    player.displayClientMessage(Component.translatable("message.vacumpunk.wire_invalid_target"), true);
                    clearBoundPos(stack); // 清除无效的绑定信息
                    return InteractionResult.SUCCESS;
                }
            }
        }
        
        return InteractionResult.PASS;
    }
    
    /**
     * 连接两个连接器
     * 在电网设计中，连接只是用来连接两个子网
     * @param connector1 第一个连接器
     * @param connector2 第二个连接器
     * @param serverLevel 服务器世界
     */
    private void connectConnectors(ConnectorBlockEntity connector1, ConnectorBlockEntity connector2, ServerLevel serverLevel) {
        BlockPos pos1 = connector1.getBlockPos();
        BlockPos pos2 = connector2.getBlockPos();
        
        // 添加连接（只有一种连接类型）
        connector1.addConnection(pos2);
        connector2.addConnection(pos1);
        
        // 强制同步到客户端
        serverLevel.getChunkSource().blockChanged(pos1);
        serverLevel.getChunkSource().blockChanged(pos2);
    }
    
    /**
     * 获取绑定位置
     * @param stack 物品堆
     * @return 绑定的位置，如果没有则返回null
     */
    private BlockPos getBoundPos(ItemStack stack) {
        // 使用现代方法检查和获取数据组件
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData != null && customData.contains("BoundPos")) {
            return BlockPos.of(customData.getUnsafe().getLong("BoundPos"));
        }
        return null;
    }
    
    /**
     * 设置绑定位置
     * @param stack 物品堆
     * @param pos 位置
     */
    private void setBoundPos(ItemStack stack, BlockPos pos) {
        // 使用现代方法设置数据组件
        CompoundTag tag = new CompoundTag();
        tag.putLong("BoundPos", pos.asLong());
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }
    
    /**
     * 清除绑定位置
     * @param stack 物品堆
     */
    private void clearBoundPos(ItemStack stack) {
        // 使用现代方法清除数据组件
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData != null) {
            CompoundTag tag = customData.getUnsafe();
            if (tag.contains("BoundPos")) {
                tag.remove("BoundPos");
                stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            }
        }
    }
}