package com.example;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;

public class ItemTestStick extends Item {
    public ItemTestStick() {
        super();
        this.setRegistryName("test_stick");
        this.setTranslationKey("test_stick"); // 这里改好了
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World worldIn, BlockPos pos, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (!worldIn.isRemote) { // 只在服务端执行
            Long hash = PortalData.getHash(pos);
            if (hash != null) {
                // 如果这个方块绑定了哈希值，就发到聊天框
                player.sendMessage(new TextComponentString("§a[测试] 该传送门绑定的哈希值: §e" + hash));
            } else {
                // 没绑定的话也提示一下
                player.sendMessage(new TextComponentString("§c[测试] 这个方块没有绑定哈希值。"));
            }
        }
        return EnumActionResult.SUCCESS;
    }
}