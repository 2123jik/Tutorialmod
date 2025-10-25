package net.kaupenjoe.tutorialmod.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import javax.annotation.Nullable;

@Mixin(GuiGraphics.class)
public class GuiGraphicsMixin {
    @Shadow
    @Final
    private PoseStack pose;
    /**
     * @author
     * @reason
     */
    @Overwrite
    private void fillGradient(VertexConsumer consumer, int x1, int y1, int x2, int y2, int z, int colorFrom, int colorTo) {
        Matrix4f matrix = pose.last().pose();
        float width = x2 - x1;
        float height = y2 - y1;

        // 计算每个顶点的混合比例
        float topLeftRatio = 0.0f;
        float bottomLeftRatio = height / (width + height);
        float bottomRightRatio = 1.0f;
        float topRightRatio = width / (width + height);

        consumer.addVertex(matrix, x1, y1, z).setColor(blendColors(colorFrom, colorTo, topLeftRatio));
        consumer.addVertex(matrix, x1, y2, z).setColor(blendColors(colorFrom, colorTo, bottomLeftRatio));
        consumer.addVertex(matrix, x2, y2, z).setColor(blendColors(colorFrom, colorTo, bottomRightRatio));
        consumer.addVertex(matrix, x2, y1, z).setColor(blendColors(colorFrom, colorTo, topRightRatio));
    }

    private int blendColors(int color1, int color2, float ratio) {
        ratio = Math.max(0, Math.min(1, ratio));

        int a1 = (color1 >> 24) & 0xFF;
        int r1 = (color1 >> 16) & 0xFF;
        int g1 = (color1 >> 8) & 0xFF;
        int b1 = color1 & 0xFF;

        int a2 = (color2 >> 24) & 0xFF;
        int r2 = (color2 >> 16) & 0xFF;
        int g2 = (color2 >> 8) & 0xFF;
        int b2 = color2 & 0xFF;

        int a = (int)(a1 + (a2 - a1) * ratio);
        int r = (int)(r1 + (r2 - r1) * ratio);
        int g = (int)(g1 + (g2 - g1) * ratio);
        int b = (int)(b1 + (b2 - b1) * ratio);

        return (a << 24) | (r << 16) | (g << 8) | b;
    }
    @ModifyVariable(
            method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V",
            at = @At("STORE"),
            name = {"s"}
    )
    private String injected(String s, Font pFont, ItemStack pStack, int pX, int pY, @Nullable String pText) {
        if (pStack.getCount() < 1000 || pText != null) {
            return s;
        }

        // if we got this far, we need to show a count of 1000 or more
        return (pStack.getCount() / 1000) + "K";
    }
}
