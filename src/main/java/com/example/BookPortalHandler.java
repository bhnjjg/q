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
        if (event.phase != TickEvent.Phase.START || event.world.isRemote) {
            return;
        }

        for (Object obj : event.world.loadedEntityList) {
            if (obj instanceof EntityItem) {
                EntityItem itemEntity = (EntityItem) obj;
                ItemStack stack = itemEntity.getItem();

                if (stack.getItem() == Items.WRITABLE_BOOK || stack.getItem() == Items.WRITTEN_BOOK) {
                    
                    BlockPos pos = new BlockPos(itemEntity.posX, itemEntity.posY, itemEntity.posZ);
                    
                    if (event.world.getBlockState(pos).getBlock() == Blocks.PORTAL) {
                        
                        String bookText = getBookText(stack);
                        
                        // 临时判定空书，后续优化
                        if (bookText.trim().isEmpty() || bookText.trim().equals("空书")) {
                            continue;
                        }
                        
                        long seed = DimensionHasher.generateSeed(bookText);
                        
                        // 核心改动：调用感染算法铺满整个门！
                        PortalData.infectPortal(event.world, pos, seed);
                        
                        // 销毁书
                        itemEntity.setDead();
                        
                        System.out.println("=========================================");
                        System.out.println("书被传送门吞噬！感染已蔓延！");
                        System.out.println("书本内容: " + bookText.trim());
                        System.out.println("算出的维度种子: " + seed);
                        System.out.println("=========================================");
                    }
                }
            }
        }
    }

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