package com.solar.vacumpunk.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.CommandDispatcher;
import com.solar.vacumpunk.content.ConnectorBlockEntity;
import com.solar.vacumpunk.client.ConnectorRenderer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;

public class DebugCommands {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("vacumpunk")
            .then(Commands.literal("setcable")
                .then(Commands.argument("pos1", BlockPosArgument.blockPos())
                    .then(Commands.argument("pos2", BlockPosArgument.blockPos())
                        .executes(context -> {
                            BlockPos pos1 = BlockPosArgument.getLoadedBlockPos(context, "pos1");
                            BlockPos pos2 = BlockPosArgument.getLoadedBlockPos(context, "pos2");
                            
                            return setCable(context.getSource(), pos1, pos2);
                        }))))
            .then(Commands.literal("clearcables")
                .executes(context -> {
                    return clearCables(context.getSource());
                }))
            .then(Commands.literal("listcables")
                .executes(context -> {
                    return listCables(context.getSource());
                })));
    }
    
    private static int setCable(CommandSourceStack source, BlockPos pos1, BlockPos pos2) {
        // 添加临时调试线缆
        ConnectorRenderer.addTempWire(pos1, pos2);
        
        source.sendSuccess(() -> Component.literal("已添加临时线缆从 " + pos1.toShortString() + " 到 " + pos2.toShortString()), true);
        return 1;
    }
    
    private static int clearCables(CommandSourceStack source) {
        // 清除临时调试线缆
        ConnectorRenderer.clearTempWires();
        source.sendSuccess(() -> Component.literal("已清除所有临时线缆"), true);
        return 1;
    }
    
    private static int listCables(CommandSourceStack source) {
        source.sendSuccess(() -> Component.literal("线缆列表功能待实现"), true);
        return 1;
    }
}