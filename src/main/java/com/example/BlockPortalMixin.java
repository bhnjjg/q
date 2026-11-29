package com.example.mixin;

import com.example.PortalData;
import net.minecraft.block.BlockPortal;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.lwjgl.opengl.GL11;

@Mixin(BlockRendererDispatcher.class)
public class BlockPortalMixin {

    @Inject(method = "renderBlock", at = @At("HEAD"))
    public void onRenderBlock(IBlockState state, BlockPos pos, IBlockAccess blockAccess, BufferBuilder bufferBuilder, CallbackInfoReturnable<Boolean> cir) {
        if (state.getBlock() instanceof BlockPortal) {
            Long hash = PortalData.getHash(pos);
            if (hash != null) {
                int r = (int) Math.abs((hash >> 16) & 0xFF);
                int g = (int) Math.abs((hash >> 8) & 0xFF);
                int b = (int) Math.abs(hash & 0xFF);
                
                GL11.glColor3f(r / 255.0f, g / 255.0f, b / 255.0f);
            }
        }
    }
}