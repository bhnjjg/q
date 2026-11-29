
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
        
        // 加锁这里，如果已经是 yes 或者 cooldown 加过了，就不再往下找
        portalCooldowns.put(startPos.toString(), System.currentTimeMillis());
        
        for (EnumFacing facing : EnumFacing.VALUES) {
            BlockPos neighbor = startPos.offset(facing);
            // 这里必须防止互相死循环，看邻居有没有加锁，没加才去加
            if (world.getBlockState(neighbor).getBlock() == Blocks.PORTAL && !portalCooldowns.containsKey(neighbor.toString())) {
                startCooldown(world, neighbor); 
            }
        }
    }
    
    public static void clearPortal(World world, BlockPos startPos) {
        if (world.getBlockState(startPos).getBlock() != Blocks.PORTAL) return;
        
        portalHashes.remove(startPos.toString());
        setState(startPos, "no");
        
        for (EnumFacing facing : EnumFacing.VALUES) {
            BlockPos neighbor = startPos.offset(facing);
            if (world.getBlockState(neighbor).getBlock() == Blocks.PORTAL && getHash(neighbor) != null) {
                clearPortal(world, neighbor); 
            }
        }
    }

    public static void infectPortal(World world, BlockPos startPos, long hash) {
        if (world.getBlockState(startPos).getBlock() != Blocks.PORTAL) return;
        
        // 这一行是核心！如果这个方块已经被感染完了（状态是 no），直接踢出去，防止死循环！
        if ("no".equals(getState(startPos)) && getHash(startPos) != null) {
            return; 
        }

        setHash(startPos, hash);
        setState(startPos, "yes"); 

        boolean foundNewTarget = false;

        for (EnumFacing facing : EnumFacing.VALUES) {
            BlockPos neighbor = startPos.offset(facing);
            // 找邻居：必须是传送门，且没有被感染过（哈希为空）
            if (world.getBlockState(neighbor).getBlock() == Blocks.PORTAL && getHash(neighbor) == null) {
                foundNewTarget = true; 
                infectPortal(world, neighbor, hash);
            }
        }

        // 你的精髓逻辑：如果周围全是同类，自己就干完活了，变 no 退休
        if (!foundNewTarget) {
            setState(startPos, "no");
        }
    }
}