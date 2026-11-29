package com.example;

import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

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

    // 修复点：加上 Set 防止 A 传 B，B 又传回 A
    public static void startCooldown(World world, BlockPos startPos) {
        startCooldown(world, startPos, new HashSet<>());
    }

    private static void startCooldown(World world, BlockPos startPos, Set<BlockPos> checked) {
        if (checked.contains(startPos)) return; // 如果这个方块已经查过了，直接撤
        if (world.getBlockState(startPos).getBlock() != Blocks.PORTAL) return;
        
        checked.add(startPos);
        portalCooldowns.put(startPos.toString(), System.currentTimeMillis());
        
        for (EnumFacing facing : EnumFacing.VALUES) {
            BlockPos neighbor = startPos.offset(facing);
            if (world.getBlockState(neighbor).getBlock() == Blocks.PORTAL) {
                startCooldown(world, neighbor, checked); 
            }
        }
    }
    
    public static void clearPortal(World world, BlockPos startPos) {
        clearPortal(world, startPos, new HashSet<>());
    }

    private static void clearPortal(World world, BlockPos startPos, Set<BlockPos> checked) {
        if (checked.contains(startPos)) return;
        if (world.getBlockState(startPos).getBlock() != Blocks.PORTAL) return;
        
        checked.add(startPos);
        portalHashes.remove(startPos.toString());
        portalStates.put(startPos.toString(), "no");
        
        for (EnumFacing facing : EnumFacing.VALUES) {
            BlockPos neighbor = startPos.offset(facing);
            if (world.getBlockState(neighbor).getBlock() == Blocks.PORTAL) {
                clearPortal(world, neighbor, checked); 
            }
        }
    }

    // 感染逻辑本身也有互相循环的风险，也加上防重入
    public static void infectPortal(World world, BlockPos startPos, long hash) {
        infectPortal(world, startPos, hash, new HashSet<>());
    }

    private static void infectPortal(World world, BlockPos startPos, long hash, Set<BlockPos> checked) {
        if (checked.contains(startPos)) return;
        if (world.getBlockState(startPos).getBlock() != Blocks.PORTAL) return;
        
        checked.add(startPos);
        setHash(startPos, hash);
        setState(startPos, "yes");

        boolean foundNewTarget = false;

        for (EnumFacing facing : EnumFacing.VALUES) {
            BlockPos neighbor = startPos.offset(facing);
            if (world.getBlockState(neighbor).getBlock() == Blocks.PORTAL && getHash(neighbor) == null) {
                foundNewTarget = true;
                infectPortal(world, neighbor, hash, checked);
            }
        }

        if (foundNewTarget) {
            setState(startPos, "yes");
        } else {
            setState(startPos, "no");
        }
    }
}