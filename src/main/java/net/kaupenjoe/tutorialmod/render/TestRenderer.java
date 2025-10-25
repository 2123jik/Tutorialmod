package net.kaupenjoe.tutorialmod.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.kaupenjoe.tutorialmod.entity.custom.GeckoEntity;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.event.PlayLevelSoundEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import software.bernie.geckolib.event.GeoRenderEvent;

import java.util.*;

import static net.minecraft.client.renderer.RenderStateShard.*;
import static net.minecraft.sounds.SoundEvents.*;

@EventBusSubscriber
public class TestRenderer {
    @SubscribeEvent
    public static void onGeoEntityRenderPre(GeoRenderEvent.Entity.Pre event) {
        if (event.getEntity() instanceof GeckoEntity) {

            event.getPoseStack().translate(0, 1+3, 0);
        }
    }
    public static final RenderType CUTOUT_MIPPED = RenderType.create(
            "lines",
            DefaultVertexFormat.POSITION_COLOR_NORMAL,
            VertexFormat.Mode.LINES,
            1536,
            RenderType.CompositeState.builder()
                    .setShaderState(RENDERTYPE_LINES_SHADER)
                    .setLineState(new RenderStateShard.LineStateShard(OptionalDouble.empty()))
                    .setLayeringState(VIEW_OFFSET_Z_LAYERING)
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setOutputState(ITEM_ENTITY_TARGET)
                    .setWriteMaskState(COLOR_DEPTH_WRITE)
                    .setCullState(NO_CULL)
                    .setDepthTestState(NO_DEPTH_TEST)
                    .createCompositeState(false)
    );
    public static Collection<Vec3> Positions = new java.util.concurrent.CopyOnWriteArrayList<>();
    @SubscribeEvent
    public static void onChestOpenSound(PlayLevelSoundEvent.AtPosition event) {
        if (event.getSound() != null && event.getSound().is(CHEST_CLOSE.getLocation())) {
            Positions.add(event.getPosition());
            System.out.println(event.getPosition());
        }
    }

    @SubscribeEvent
    public static void delete(BlockEvent.BreakEvent event) {
        if (event.getState().getBlock() == Blocks.CHEST) {
            Positions.removeIf(vec3 -> vec3.distanceToSqr(event.getPos().getCenter()) < 0.5);
        }
    }

    @SubscribeEvent
    public static void onRenderWorld(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;

        PoseStack poseStack = event.getPoseStack();
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        for (Vec3 blockPos : Positions) {
            render(poseStack, 0.5F, 0.7F, 0.4F, 0.618F, AABB.ofSize(blockPos,0.9,0.9,0.9));
        }
    }
    public static void render(PoseStack poseStack, float r, float g, float b, float a, AABB aabb) {
        Minecraft mc = Minecraft.getInstance();
        Camera camera = mc.gameRenderer.getMainCamera();
        Vec3 camPos = camera.getPosition();
        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();

        poseStack.pushPose();
        poseStack.translate(-camPos.x, -camPos.y, -camPos.z);
        LevelRenderer.renderLineBox(poseStack, bufferSource.getBuffer(CUTOUT_MIPPED), aabb, r, g, b, a);

        poseStack.popPose();
    }
    private static final int BORDER = 4;//边框宽度
    private static final int TEXTURE_SIZE = 16; // 原图尺寸
    public static void render9Slice(GuiGraphics guiGraphics, ResourceLocation texture,
                                    int x, int y, int width, int height) {
        // 绑定纹理
        RenderSystem.setShaderTexture(0, texture);

        // ► 渲染四个角（不缩放）
        // 左上角
        guiGraphics.blit(texture, x, y,
                0, 0, BORDER, BORDER, TEXTURE_SIZE, TEXTURE_SIZE);
        // 右上角
        guiGraphics.blit(texture, x + width - BORDER, y,
                TEXTURE_SIZE - BORDER, 0, BORDER, BORDER, TEXTURE_SIZE, TEXTURE_SIZE);
        // 左下角
        guiGraphics.blit(texture, x, y + height - BORDER,
                0, TEXTURE_SIZE - BORDER, BORDER, BORDER, TEXTURE_SIZE, TEXTURE_SIZE);
        // 右下角
        guiGraphics.blit(texture, x + width - BORDER, y + height - BORDER,
                TEXTURE_SIZE - BORDER, TEXTURE_SIZE - BORDER, BORDER, BORDER, TEXTURE_SIZE, TEXTURE_SIZE);

        // ► 渲染四条边（单向拉伸）
        // 上边（横向拉伸）
        guiGraphics.blit(texture,
                x + BORDER, y, width - 2 * BORDER, BORDER, // 目标尺寸
                BORDER, 0, TEXTURE_SIZE - 2 * BORDER, BORDER, // 源纹理区域
                TEXTURE_SIZE, TEXTURE_SIZE);
        // 下边（横向拉伸）
        guiGraphics.blit(texture,
                x + BORDER, y + height - BORDER, width - 2 * BORDER, BORDER,
                BORDER, TEXTURE_SIZE - BORDER, TEXTURE_SIZE - 2 * BORDER, BORDER,
                TEXTURE_SIZE, TEXTURE_SIZE);
        // 左边（纵向拉伸）
        guiGraphics.blit(texture,
                x, y + BORDER, BORDER, height - 2 * BORDER,
                0, BORDER, BORDER, TEXTURE_SIZE - 2 * BORDER,
                TEXTURE_SIZE, TEXTURE_SIZE);
        // 右边（纵向拉伸）
        guiGraphics.blit(texture,
                x + width - BORDER, y + BORDER, BORDER, height - 2 * BORDER,
                TEXTURE_SIZE - BORDER, BORDER, BORDER, TEXTURE_SIZE - 2 * BORDER,
                TEXTURE_SIZE, TEXTURE_SIZE);

        // ► 渲染中心区域（双向拉伸/平铺）
        guiGraphics.blit(texture,
                x + BORDER, y + BORDER, width - 2 * BORDER, height - 2 * BORDER,
                BORDER, BORDER, TEXTURE_SIZE - 2 * BORDER, TEXTURE_SIZE - 2 * BORDER,
                TEXTURE_SIZE, TEXTURE_SIZE);
    }
}