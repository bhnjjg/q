package com.example;

import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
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

    // 完整的方法在这里，包含在大括号里
    public static void infectPortal(World world, BlockPos startPos, long hash) {
        if (world.getBlockState(startPos).getBlock() != Blocks.PORTAL) return;

        Queue<BlockPos> queue = new LinkedList<>();
        Set<String> visited = new HashSet<>();

        queue.add(startPos);
        visited.add(startPos.toString());
        setHash(startPos, hash);
        setState(startPos, "yes");

        while (!queue.isEmpty()) {
            BlockPos current = queue.poll();
            boolean foundNewTarget = false;

            for (EnumFacing facing : EnumFacing.VALUES) {
                BlockPos neighbor = current.offset(facing);
                if (world.getBlockState(neighbor).getBlock() == Blocks.PORTAL) {
                    Long neighborHash = getHash(neighbor);
                    
                    if (neighborHash == null || neighborHash != hash) {
                        setHash(neighbor, hash);
                        setState(neighbor, "yes");
                        
                        if (!visited.contains(neighbor.toString())) {
                            queue.add(neighbor);
                            visited.add(neighbor.toString());
                        }
                        foundNewTarget = true; 
                    }
                }
            }

            if (!foundNewTarget) {
                setState(current, "no");
            }
        }
    }
}