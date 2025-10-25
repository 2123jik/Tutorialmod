package net.kaupenjoe.tutorialmod.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.kaupenjoe.tutorialmod.Tutorialmod;
import net.kaupenjoe.tutorialmod.entity.ModEntities;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.DimensionTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterDimensionTransitionScreenEvent;
import net.neoforged.neoforge.client.event.RegisterEntitySpectatorShadersEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import org.jline.utils.Log;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Random;

import java.util.function.BooleanSupplier;

@EventBusSubscriber(Dist.CLIENT)
class onRenderGui {
    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.getDebugOverlay().showFpsCharts()) {
            if (Minecraft.getInstance().level != null) {
                Zombie zombie = new Zombie(Minecraft.getInstance().level);
                renderEntityInGui(event.getGuiGraphics().pose(), event.getGuiGraphics().guiHeight()/4,event.getGuiGraphics().guiWidth()/2,1, (float) event.getGuiGraphics().guiWidth() /4, (float) event.getGuiGraphics().guiHeight() /4,zombie);
            }
        }
    }

    public static void renderEntityInGui(PoseStack poseStack, int x, int y, int scale, float mouseX, float mouseY, LivingEntity entity) {
        // 获取 Entity 渲染器
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        poseStack.pushPose();
        poseStack.translate(x, y, 50.0F);
        poseStack.scale(-scale, scale, scale);

        // 设置角度
        Quaternionf quatX = new Quaternionf().rotateZ((float) Math.PI);
        Quaternionf quatY = new Quaternionf().rotateX(mouseY * 0.01F);
        poseStack.mulPose(quatX);
        poseStack.mulPose(quatY);

        // 保存原摄像机方向
        Quaternionf oldOrientation = dispatcher.cameraOrientation();
        dispatcher.overrideCameraOrientation(new Quaternionf());
        dispatcher.setRenderShadow(false);

        // 真正绘制实体
        RenderSystem.runAsFancy(() -> {
            dispatcher.render(entity, 0.0, 0.0, 0.0, 0.0F, 1.0F, poseStack, Minecraft.getInstance().renderBuffers().bufferSource(), 15728880);
        });

        dispatcher.setRenderShadow(true);
        dispatcher.overrideCameraOrientation(oldOrientation);
        poseStack.popPose();
    }
    @SubscribeEvent
    public static void onRegisterTransitionScreens(RegisterDimensionTransitionScreenEvent event) {
        // event.registerIncomingEffect(Level.NETHER,(supplier, reason) -> new PortalTransitionScreen(supplier, reason));
    }
    public static class PortalTransitionScreen extends ReceivingLevelScreen {
        private final long startTime = System.currentTimeMillis();
        private final Random random = new Random();

        public PortalTransitionScreen(BooleanSupplier levelReceived, Reason reason) {
            super(levelReceived, reason);
        }

        @Override
        public void render(GuiGraphics gfx, int mouseX, int mouseY, float partialTick) {
            long elapsed = System.currentTimeMillis() - startTime;
            float progress = Mth.clamp(elapsed / 3000f, 0f, 1f); // 3秒内动画

            // 背景颜色渐变（紫色 -> 黑色）
            int color1 = fadeColor(0x9933FF, 0x000000, progress * 0.8f);
            int color2 = fadeColor(0x330066, 0x000000, progress);
            gfx.fillGradient(0, 0, this.width, this.height, color1 | 0xFF000000, color2 | 0xFF000000);

            // 中心能量亮点（白光扩散）
            float radius = 30f + progress * 600f;
            float alpha = 1.0f - progress * 0.9f;
            renderGlow(gfx, this.width / 2f, this.height / 2f, radius, alpha);

            // 随机粒子闪光
            renderParticles(gfx, progress);

            // 提示文字
            if (elapsed > 1000) {
                gfx.drawCenteredString(this.font, "Downloading terrain...", this.width / 2, this.height / 2 + 70, 0xFFFFFF);
            }
        }

        private void renderGlow(GuiGraphics gfx, float x, float y, float radius, float alpha) {
            RenderSystem.enableBlend();
            Matrix4f pose = gfx.pose().last().pose();
            int segments = 60;
            for (int i = 0; i < segments; i++) {
                float angle = (float) (2 * Math.PI * i / segments);
                float x1 = x + Mth.cos(angle) * radius;
                float y1 = y + Mth.sin(angle) * radius;
                float fade = (float) Math.abs(Math.sin(angle * 5 + (System.currentTimeMillis() % 1000) / 200f));
                int color = ((int)(alpha * 255) << 24) | ((int)(fade * 255) << 16) | 0x66;
                gfx.fill((int)x1 - 2, (int)y1 - 2, (int)x1 + 2, (int)y1 + 2, color);
            }
            RenderSystem.disableBlend();
        }

        private void renderParticles(GuiGraphics gfx, float progress) {
            int count = (int)(50 * (1 - progress));
            for (int i = 0; i < count; i++) {
                int x = random.nextInt(this.width);
                int y = random.nextInt(this.height);
                int alpha = (int)(100 + 155 * Math.sin((System.currentTimeMillis() / 100.0 + i) % Math.PI));
                gfx.fill(x, y, x + 1, y + 1, (alpha << 24) | 0xFFFFFF);
            }
        }

        private int fadeColor(int from, int to, float t) {
            int r1 = (from >> 16) & 0xFF;
            int g1 = (from >> 8) & 0xFF;
            int b1 = from & 0xFF;
            int r2 = (to >> 16) & 0xFF;
            int g2 = (to >> 8) & 0xFF;
            int b2 = to & 0xFF;
            int r = (int) Mth.lerp(t, r1, r2);
            int g = (int) Mth.lerp(t, g1, g2);
            int b = (int) Mth.lerp(t, b1, b2);
            return (r << 16) | (g << 8) | b;
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }}


}