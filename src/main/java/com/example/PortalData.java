package com.example;

import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import java.util.HashMap;
import java.util.Map;

public class PortalData {
    public static final Map<String, Long> portalHashes = new HashMap<>();
    public static final Map<String, String> portalStates = new HashMap<>();
    public static final Map<String, Long> portalCooldowns = new HashMap<>();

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

    public static boolean isOnCooldown(BlockPos pos) {
        Long lastTime = portalCooldowns.get(pos.toString());
        if (lastTime == null) return false;
        return (System.currentTimeMillis() - lastTime) < 1000;
    }

    public static void startCooldown(World world, BlockPos startPos) {
        if (world.getBlockState(startPos).getBlock() != Blocks.PORTAL) return;
        portalCooldowns.put(startPos.toString(), System.currentTimeMillis());
        for (EnumFacing facing : EnumFacing.VALUES) {
            BlockPos neighbor = startPos.offset(facing);
            if (world.getBlockState(neighbor).getBlock() == Blocks.PORTAL) {
                startCooldown(world, neighbor); 
            }
        }
    }
    
    public static void clearPortal(World world, BlockPos startPos) {
        if (world.getBlockState(startPos).getBlock() != Blocks.PORTAL) return;
        portalHashes.remove(startPos.toString());
        portalStates.put(startPos.toString(), "no");
        for (EnumFacing facing : EnumFacing.VALUES) {
            BlockPos neighbor = startPos.offset(facing);
            if (world.getBlockState(neighbor).getBlock() == Blocks.PORTAL && getHash(neighbor) != null) {
                clearPortal(world, neighbor); 
            }
        }
    }

    public static void infectPortal(World world, BlockPos startPos, long hash) {
        if (world.getBlockState(startPos).getBlock() != Blocks.PORTAL) return;
        
        // 1. 自己先绑定，并带上 yes 标签（准备干活）
        setHash(startPos, hash);
        setState(startPos, "yes");

        // 2. 看向周围 6 个面，只要发现没感染的传送门，就感染它们（它们会被标记为 yes）
        for (EnumFacing facing : EnumFacing.VALUES) {
            BlockPos neighbor = startPos.offset(facing);
            if (world.getBlockState(neighbor).getBlock() == Blocks.PORTAL && getHash(neighbor) == null) {
                // 注意这里：我去感染邻居，邻居会变成 yes，并继续往下传
                infectPortal(world, neighbor, hash);
            }
        }

        // 3. 核心：不管我刚才有没有感染到别人，我的活儿干完了，我立刻退休变 no！
        setState(startPos, "no");
    }
}