package com.example.mixin;

import com.example.PortalData;
import net.minecraft.block.BlockPortal;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.color.BlockColors;
import net.minecraft.client.renderer.color.IBlockColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockColors.class)
public class BlockPortalMixin {

    // 拦截原版渲染引擎获取方块颜色的核心方法
    @Inject(method = "getColor", at = @At("HEAD"), cancellable = true)
    public void onGetColor(IBlockState state, IBlockAccess worldIn, BlockPos pos, int tintIndex, CallbackInfoReturnable<Integer> cir) {
        if (state.getBlock() instanceof BlockPortal) {
            Long hash = PortalData.getHash(pos);
            if (hash != null) {
                // 算出颜色
                int r = (int) Math.abs((hash >> 16) & 0xFF);
                int g = (int) Math.abs((hash >> 8) & 0xFF);
                int b = (int) Math.abs(hash & 0xFF);
                
                // 把颜色组合成 Minecraft 需要的 16 进制格式
                int color = (r << 16) | (g << 8) | b;
                
                // 强制把原版颜色替换成咱们算出来的颜色
                cir.setReturnValue(color);
            }
        }
    }
}