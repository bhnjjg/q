package com.example;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

@Mod.EventBusSubscriber(modid = InfiniteDimMod.MODID)
public class BookPortalHandler {

    @SubscribeEvent
    public static void onItemUpdate(TickEvent.WorldTickEvent event) {
        // 只在服务端、且世界时间（每 tick）执行
        if (event.phase != TickEvent.Phase.START || event.world.isRemote) {
            return;
        }

        // 遍历世界里所有的掉落物实体
        for (Object obj : event.world.loadedEntityList) {
            if (obj instanceof EntityItem) {
                EntityItem itemEntity = (EntityItem) obj;
                ItemStack stack = itemEntity.getItem();

                // 判断是不是书与笔 或 成书
                if (stack.getItem() == Items.WRITABLE_BOOK || stack.getItem() == Items.WRITTEN_BOOK) {
                    
                    // 检查实体当前所在的方块是不是下界传送门方块
                    BlockPos pos = new BlockPos(itemEntity.posX, itemEntity.posY, itemEntity.posZ);
                    
                    if (event.world.getBlockState(pos).getBlock() == Blocks.PORTAL) {
                        
                        // 1. 提取书里的文字
                        String bookText = getBookText(stack);
                        
                        // 2. 算出哈希值
                        long seed = DimensionHasher.generateSeed(bookText);
                        
                        // 3. 把哈希值绑定在这个具体的方块坐标上
                        PortalData.setHash(pos, seed);
                        
                        // 4. 彻底销毁这本书（不掉落，直接死掉）
                        itemEntity.setDead();
                        
                        // 测试打印，看后台是否触发
                        System.out.println("=========================================");
                        System.out.println("书被传送门吞噬！");
                        System.out.println("坐标: " + pos);
                        System.out.println("算出的维度种子: " + seed);
                        System.out.println("=========================================");
                    }
                }
            }
        }
    }

    // 提取书里文字的辅助方法
    private static String getBookText(ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) return "空书";

        StringBuilder text = new StringBuilder();
        if (tag.hasKey("author", 8)) text.append(tag.getString("author")).append("\n");
        if (tag.hasKey("title", 8)) text.append(tag.getString("title")).append("\n");

        if (tag.hasKey("pages", 9)) {
            NBTTagList pages = tag.getTagList("pages", 8);
            for (int i = 0; i < pages.tagCount(); i++) {
                text.append(pages.getStringTagAt(i)).append("\n");
            }
        }
        return text.toString();
    }
}