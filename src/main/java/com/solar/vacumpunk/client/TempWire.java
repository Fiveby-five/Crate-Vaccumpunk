package com.solar.vacumpunk.client;

import net.minecraft.core.BlockPos;

public class TempWire {
    public final BlockPos pos1;
    public final BlockPos pos2;
    
    public TempWire(BlockPos pos1, BlockPos pos2) {
        this.pos1 = pos1;
        this.pos2 = pos2;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof TempWire)) return false;
        TempWire other = (TempWire) obj;
        return pos1.equals(other.pos1) && pos2.equals(other.pos2);
    }
    
    @Override
    public int hashCode() {
        return pos1.hashCode() * 31 + pos2.hashCode();
    }
}