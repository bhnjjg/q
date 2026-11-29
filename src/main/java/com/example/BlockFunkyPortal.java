package com.example;

import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;

public class BlockFunkyPortal extends Block implements ITileEntityProvider {

    public BlockFunkyPortal() {
        super(Material.PORTAL); // 使用传送门的材质（不可破坏等）
        setRegistryName("funky_portal");
        setTranslationKey("funky_portal");
    }

    // 方块模型是扁平的（根据朝向不同，比如沿着 X 轴或者 Z 轴）
    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        return new AxisAlignedBB(0.0D, 0.0D, 0.375D, 1.0D, 1.0D, 0.625D); 
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false; // 不是不透明方块
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false; // 不是完整方块
    }

    // 渲染层设为半透明（像玻璃/水一样）
    @SideOnly(Side.CLIENT)
    @Override
    public BlockRenderLayer getRenderLayer() {
        return BlockRenderLayer.TRANSLUCENT;
    }

    @Nullable
    @Override
    public TileEntity createNewTileEntity(World worldIn, int meta) {
        return new TileEntityFunkyPortal();
    }
}