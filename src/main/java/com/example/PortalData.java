package com.example;

import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import java.util.HashMap;
import java.util.Map;

public class PortalData {
    // 记录哈希值
    public static final Map<String, Long> portalHashes = new HashMap<>();
    // 记录感染状态 (yes/no)
    public static final Map<String, String> portalStates = new HashMap<>();

    public static void setHash(BlockPos pos, long hash) {
        portalHashes.put(pos.toString(), hash);
    }

    public static Long getHash(BlockPos pos) {
        return portalHashes.get(pos.toString());
    }
    
    public static void setState(BlockPos pos, String state) {
        portalStates.put(pos.toString(), state);
    }
    
    public static String getState(BlockPos pos) {
        return portalStates.getOrDefault(pos.toString(), "no");
    }

    // 核心感染算法：类似洪水填充
    public static void infectPortal(World world, BlockPos startPos, long hash) {
        // 如果这个方块本身不是传送门，直接跳出
        if (world.getBlockState(startPos).getBlock() != Blocks.PORTAL) return;

        // 先给起始方块绑定哈希值和状态
        setHash(startPos, hash);
        setState(startPos, "yes");

        // 遍历它周围的 6 个面
        for (EnumFacing facing : EnumFacing.VALUES) {
            BlockPos neighbor = startPos.offset(facing);
            
            // 检查邻居是不是传送门，且还没有被感染（没有哈希值）
            if (world.getBlockState(neighbor).getBlock() == Blocks.PORTAL && getHash(neighbor) == null) {
                // 递归感染邻居
                infectPortal(world, neighbor, hash);
            }
        }
    }
}