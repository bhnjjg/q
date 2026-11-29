package com.example;

import net.minecraft.util.math.BlockPos;
import java.util.HashMap;
import java.util.Map;

public class PortalData {
    // 用方块坐标(转成字符串)作为钥匙，哈希值作为内容
    public static final Map<String, Long> portalHashes = new HashMap<>();

    public static void setHash(BlockPos pos, long hash) {
        portalHashes.put(pos.toString(), hash);
    }

    public static Long getHash(BlockPos pos) {
        return portalHashes.get(pos.toString());
    }
}