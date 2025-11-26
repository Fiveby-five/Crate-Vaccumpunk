package com.solar.vacumpunk;

import com.solar.vacumpunk.content.VacuumTubeBlockEntity;
import com.solar.vacumpunk.content.ElectricalBlockEntity;
import com.solar.vacumpunk.content.ConnectorBlockEntity;
import com.solar.vacumpunk.content.CircuitConnectorBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class BlockEntityReg {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "createvacumpunk");
    
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VacuumTubeBlockEntity>> VACUUM_TUBE_BLOCK_ENTITY = 
        BLOCK_ENTITIES.register("vaccumtube_l", () -> BlockEntityType.Builder.of(VacuumTubeBlockEntity::new, BlockReg.VACUUM_TUBE_BLOCK.get()).build(null));
        
    // 注册电气方块实体
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ElectricalBlockEntity>> ELECTRICAL_BLOCK_ENTITY = 
        BLOCK_ENTITIES.register("electrical_block", () -> BlockEntityType.Builder.of(ElectricalBlockEntity::new, 
            BlockReg.LARGE_RESISTOR_BLOCK.get(),
            BlockReg.LARGE_CAPACITOR_BLOCK.get(),
            BlockReg.LARGE_INDUCTOR_BLOCK.get(),
            BlockReg.LARGE_MAGNET_BLOCK.get()).build(null));
    
    // 单独注册连接器方块实体
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ConnectorBlockEntity>> CONNECTOR_BLOCK_ENTITY = 
        BLOCK_ENTITIES.register("connector_block_entity", () -> BlockEntityType.Builder.of(ConnectorBlockEntity::new, 
            BlockReg.CONNECTOR_BLOCK.get()).build(null));
    
    // 电路连接器方块实体
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CircuitConnectorBlockEntity>> CIRCUIT_CONNECTOR_BLOCK_ENTITY = 
        BLOCK_ENTITIES.register("circuit_connector_block_entity", () -> BlockEntityType.Builder.of(CircuitConnectorBlockEntity::new, 
            BlockReg.CIRCUIT_CONNECTOR_BLOCK.get()).build(null));
}