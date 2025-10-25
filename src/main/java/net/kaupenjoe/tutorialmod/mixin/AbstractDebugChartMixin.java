package net.kaupenjoe.tutorialmod.mixin;

import net.kaupenjoe.tutorialmod.Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.debugchart.AbstractDebugChart;
import net.minecraft.client.gui.components.debugchart.TpsDebugChart;
import net.minecraft.client.renderer.RenderType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@OnlyIn(Dist.CLIENT)
@Mixin(AbstractDebugChart.class)
public abstract class AbstractDebugChartMixin {
    @Redirect(method = "drawChart",at= @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fill(Lnet/minecraft/client/renderer/RenderType;IIIII)V"))
    private void redirectFill(GuiGraphics instance, RenderType renderType, int minX, int minY, int maxX, int maxY, int color) {
        instance.fillGradient( minX, minY,maxX,maxY,Config.tooltipBackgroundStart, Config.tooltipBackgroundEnd);
    }
    @Redirect(method = "drawMainDimension",at= @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fill(Lnet/minecraft/client/renderer/RenderType;IIIII)V"))
    private void redirectFill2(GuiGraphics instance, RenderType renderType, int minX, int minY, int maxX, int maxY, int color) {
        instance.fill( minX, minY,maxX,maxY,Config.linecolor, Config.linecolortop);
    }
}
@Mixin(TpsDebugChart.class)
class TpsDebugChartMixin{
    @Redirect(method = "drawAdditionalDimensions",at= @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fill(Lnet/minecraft/client/renderer/RenderType;IIIII)V",by = 1))
    private void redirectFill(GuiGraphics instance, RenderType renderType, int minX, int minY, int maxX, int maxY, int color){
        instance.fill( minX, minY,maxX,maxY,Config.tooltipBackgroundStart, Config.tooltipBackgroundEnd);
    }
}