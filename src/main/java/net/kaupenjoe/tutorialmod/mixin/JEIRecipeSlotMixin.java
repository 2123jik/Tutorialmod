package net.kaupenjoe.tutorialmod.mixin;

import mezz.jei.library.gui.ingredients.RecipeSlot;
import net.kaupenjoe.tutorialmod.Config;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(RecipeSlot.class)
public class JEIRecipeSlotMixin {
    /**
     * @author
     * @reason
     */
    @Overwrite
    public void drawHighlight(GuiGraphics guiGraphics, int color) {
        int x = ((RecipeSlot) (Object) this).getRect().getX();
        int y = ((RecipeSlot) (Object) this).getRect().getY();
        int width = ((RecipeSlot) (Object) this).getRect().getWidth();
        int height = ((RecipeSlot) (Object) this).getRect().getHeight();
        int a = 1;
        renderCustomSlotHighlight(guiGraphics, x, y, width, height, a);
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
