package com.example;

import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@Mod(modid = "infinitedim", name = "Infinite Dimensions", version = "1.0.0")
public class InfiniteDimMod {
    public static final String MODID = "infinitedim";
    public static Item testStick;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        System.out.println("=========================================");
        System.out.println("无限维度 模组加载成功！");
        System.out.println("=========================================");
    }

    // 注册物品
    @Mod.EventBusSubscriber(modid = MODID)
    public static class RegistryHandler {
        @SubscribeEvent
        public static void onItemRegister(RegistryEvent.Register<Item> event) {
            testStick = new ItemTestStick();
            event.getRegistry().register(testStick);
        }

        // 给物品加上图标（借用原版木棍的图标，免得咱们还得找图）
        @SubscribeEvent
        @SideOnly(Side.CLIENT)
        public static void onModelRegister(ModelRegistryEvent event) {
            ModelLoader.setCustomModelResourceLocation(testStick, 0, 
                new ModelResourceLocation("minecraft:stick", "inventory"));
        }
    }
}