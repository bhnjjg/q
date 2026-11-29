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
        if (portalCooldowns.containsKey(startPos.toString())) return;
        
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
        if (getHash(startPos) == null) return;
        
        portalHashes.remove(startPos.toString());
        setState(startPos, "no");
        
        for (EnumFacing facing : EnumFacing.VALUES) {
            BlockPos neighbor = startPos.offset(facing);
            if (world.getBlockState(neighbor).getBlock() == Blocks.PORTAL) {
                clearPortal(world, neighbor); 
            }
        }
    }

    public static void infectPortal(World world, BlockPos startPos, long hash) {
        if (world.getBlockState(startPos).getBlock() != Blocks.PORTAL) return;
        
        // 核心：如果对方的哈希已经和我一样了，直接滚，斩断死循环！
        Long currentHash = getHash(startPos);
        if (currentHash != null && currentHash == hash) {
            return;
        }

        setHash(startPos, hash);
        setState(startPos, "yes"); 

        boolean foundNewTarget = false;

        for (EnumFacing facing : EnumFacing.VALUES) {
            BlockPos neighbor = startPos.offset(facing);
            if (world.getBlockState(neighbor).getBlock() == Blocks.PORTAL) {
                Long neighborHash = getHash(neighbor);
                if (neighborHash == null || neighborHash != hash) {
                    foundNewTarget = true; 
                    infectPortal(world, neighbor, hash);
                }
            }
        }

        if (!foundNewTarget) {
            setState(startPos, "no");
        }
    }
}