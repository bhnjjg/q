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
        this.markDirty();
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        compound.setLong("Hash", portalHash);
        return compound; // 这里必须返回 compound
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        portalHash = compound.getLong("Hash");
    }
}