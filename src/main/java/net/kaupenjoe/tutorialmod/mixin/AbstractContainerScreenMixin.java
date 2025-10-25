package net.kaupenjoe.tutorialmod.mixin;

import net.kaupenjoe.tutorialmod.Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin extends Screen {

    // 必须的构造方法
    protected AbstractContainerScreenMixin(Component title) {
        super(title);
    }
    /**
     * 重写槽位高亮渲染方法，完全自定义逻辑
     */
    @Overwrite
    public static void renderSlotHighlight(GuiGraphics guiGraphics, int x, int y, int blitOffset, int color)  {
        int width=16;
        int height=16;
        int a=1;
            renderCustomSlotHighlight(guiGraphics, x, y, width, height, a);
    }
    /**
     * 自定义槽位高亮渲染
     */
    private static void renderCustomSlotHighlight(GuiGraphics guiGraphics, int x, int y, int width, int height, int a) {

        int[][] gradients = {
                {x - a          , y - a         , x + width + a , y + a         },
                {x + width - a  , y - a         , x + width + a , y + height + a},
                {x + width + a  , y + height + a, x - a         , y + height - a},
                {x + a          , y + height + a, x - a         , y - a         }
        };

        int startColor = Config.tooltipBackgroundStart;
        int endColor =  Config.tooltipBackgroundEnd;

        for (int i = 0; i < gradients.length; i++) {
            int[] coords = gradients[i];
            guiGraphics.fillGradient(coords[0], coords[1], coords[2], coords[3], startColor, endColor);
        }
    }
}
