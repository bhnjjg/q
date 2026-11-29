package com.example;

public class PortalColorUtil {
    // 根据哈希值生成一个 RGB 颜色
    public static float[] getColorFromHash(long hash) {
        // 用哈希值算出 R, G, B (0.0f - 1.0f 之间的浮点数)
        // 使用不同的质数进行位运算，防止颜色太单调
        int r = (int) Math.abs((hash >> 16) & 0xFF);
        int g = (int) Math.abs((hash >> 8) & 0xFF);
        int b = (int) Math.abs(hash & 0xFF);

        // 稍微提亮一点，免得在游戏里黑乎乎的看不清
        return new float[]{ r / 255.0f, g / 255.0f, b / 255.0f, 1.0f };
    }
}