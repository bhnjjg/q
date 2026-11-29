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
        this.setRegistryKey("test_stick"); // 如果这里报错，改成 setTranslationKey
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World worldIn, BlockPos pos, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (!worldIn.isRemote) {
            Long hash = PortalData.getHash(pos);
            String state = PortalData.getState(pos);

            if (hash != null) {
                player.sendMessage(new TextComponentString("§a[测试] 哈希值: §e" + hash + " §b状态: " + state));
            } else {
                player.sendMessage(new TextComponentString("§c[测试] 该方块没有哈希值 (状态: " + state + ")"));
            }
        }
        return EnumActionResult.SUCCESS;
    }
}