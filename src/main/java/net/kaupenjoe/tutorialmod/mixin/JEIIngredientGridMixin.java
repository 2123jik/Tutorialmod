package net.kaupenjoe.tutorialmod.mixin;

import mezz.jei.common.util.ImmutableRect2i;
import mezz.jei.gui.overlay.IngredientGrid;
import net.kaupenjoe.tutorialmod.Config;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(IngredientGrid.class)
public class JEIIngredientGridMixin {

    /**
     * 完全重写高亮绘制方法
     */
    @Overwrite
    public static void drawHighlight(GuiGraphics guiGraphics, ImmutableRect2i area) {
        int x = area.x();
        int y = area.y();
        int width = area.getWidth();
        int height = area.getHeight();
        int a = 1;
        renderCustomSlotHighlight(guiGraphics, x, y, width, height,a);
    }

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