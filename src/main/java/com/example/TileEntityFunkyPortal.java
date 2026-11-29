package com.example;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

public class TileEntityFunkyPortal extends TileEntity {
    private long portalHash = 0;

    public long getPortalHash() {
        return portalHash;
    }

    public void setPortalHash(long hash) {
        this.portalHash = hash;
        this.markDirty(); // 告诉游戏数据变了，需要保存
    }

    // 保存数据到存档
    @Override
    public void writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        compound.setLong("Hash", portalHash);
    }

    // 从存档读取数据
    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        portalHash = compound.getLong("Hash");
    }
}