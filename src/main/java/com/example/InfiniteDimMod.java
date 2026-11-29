package com.example;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@Mod(modid = "infinitedim", name = "Infinite Dimensions", version = "1.0.0")
public class InfiniteDimMod {
    public static final String MODID = "infinitedim";

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        String testText = "这是一本神奇的书 abc123 🎈";
        long seed1 = DimensionHasher.generateSeed(testText);
        long seed2 = DimensionHasher.generateSeed(testText);
        
        System.out.println("=========================================");
        System.out.println("无限维度 模组加载成功！");
        System.out.println("计算出的种子 1: " + seed1);
        System.out.println("计算出的种子 2: " + seed2);
        System.out.println("是否一致: " + (seed1 == seed2));
        System.out.println("=========================================");
    }
}