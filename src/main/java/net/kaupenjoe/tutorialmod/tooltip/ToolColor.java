package net.kaupenjoe.tutorialmod.tooltip;

import com.mojang.blaze3d.platform.Lighting;
import net.kaupenjoe.tutorialmod.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import org.joml.Matrix4f;

@EventBusSubscriber
public class ToolColor {
    @SubscribeEvent
    public static void onTooltipColor(RenderTooltipEvent.Color event) {
var a=event.getItemStack();
        event.setBorderEnd(Config.tooltipBorderEnd);
        event.setBorderStart(Config.tooltipBorderStart);
        event.setBackgroundEnd(Config.tooltipBackgroundEnd);
        event.setBackgroundStart(Config.tooltipBackgroundStart);
        renderItem(event.getItemStack(), event.getGraphics());


    }
    private static void renderItem(ItemStack itemStack, GuiGraphics guiGraphicsContext) {
        Minecraft minecraft = Minecraft.getInstance();
        BakedModel bakedmodel = minecraft.getItemRenderer().getModel(itemStack, minecraft.level, null, 0);
        int screenWidth = minecraft.getWindow().getGuiScaledWidth();  // 获取缩放后的GUI宽度
        int screenHeight = minecraft.getWindow().getGuiScaledHeight();
        //调整大小
        guiGraphicsContext.pose().pushPose();
        guiGraphicsContext.pose().translate((float) (screenWidth / 4), (float) (screenHeight / 2), 400f);
        guiGraphicsContext.pose().mulPose((new Matrix4f()).scaling(1.0F, -1.0F, 1.0F));
        guiGraphicsContext.pose().scale(64.0f, 64.0f, 1.0f);
        Lighting.setupForFlatItems();
        minecraft.getItemRenderer().render(
                itemStack,
                ItemDisplayContext.GUI,
                false, guiGraphicsContext.pose(),
                guiGraphicsContext.bufferSource(),
                15728880,
                OverlayTexture.NO_OVERLAY,
                bakedmodel);
        guiGraphicsContext.flush();

        guiGraphicsContext.pose().popPose();
    }

}
