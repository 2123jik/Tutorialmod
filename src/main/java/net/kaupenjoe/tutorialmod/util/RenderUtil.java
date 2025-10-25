package net.kaupenjoe.tutorialmod.util;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

public final class RenderUtil {
	// <-- Textures

	public static void renderTexture(PoseStack matrix, float x, float y, float u, float v, float width, float height) {
		renderCustomSizedTexture(matrix, x, y, u, v, width, height, width, height);
	}

	public static void renderSprite(PoseStack poseStack, ResourceLocation sprite, int x, int y, float renderWidth, float renderHeight) {
		final TextureAtlasSprite atlasSprite = getSprite(sprite);
		final float uWidth = atlasSprite.getU1() - atlasSprite.getU0();
		final float vHeight = atlasSprite.getV1() - atlasSprite.getV0();

		prepRenderTexture(atlasSprite.atlasLocation());
		renderScaledCustomSizedTexture(poseStack, x, y, atlasSprite.getU0(), atlasSprite.getV0(), uWidth, vHeight, renderWidth, renderHeight, 1f, 1f);
	}

	public static void renderCustomSizedTexture(PoseStack matrix, float x, float y, float u, float v, float uWidth, float vHeight, float textureWidth, float textureHeight) {
		renderScaledCustomSizedTexture(matrix, x, y, u, v, uWidth, vHeight, uWidth, vHeight, textureWidth, textureHeight);
	}

	public static void renderCustomSizedSprite(PoseStack poseStack, ResourceLocation sprite, int x, int y, float renderWidth, float renderHeight) {
		final TextureAtlasSprite atlasSprite = getSprite(sprite);
		final float uWidth = atlasSprite.getU1() - atlasSprite.getU0();
		final float vHeight = atlasSprite.getV1() - atlasSprite.getV0();

		prepRenderTexture(atlasSprite.atlasLocation());
		renderScaledCustomSizedTexture(poseStack, x, y, atlasSprite.getU0(), atlasSprite.getV0(), uWidth, vHeight, renderWidth, renderHeight, 1, 1);
	}

	public static void renderScaledCustomSizedTexture(PoseStack matrixStack, float x, float y, float u, float v, float uWidth, float vHeight, float renderWidth, float renderHeight, float textureWidth, float textureHeight) {
		final BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
		final Matrix4f pose = matrixStack.last().pose();
		final float widthRatio = 1 / textureWidth;
		final float heightRatio = 1 / textureHeight;

		RenderSystem.setShader(GameRenderer::getPositionTexShader);
		buffer.addVertex(pose, x, y + renderHeight, 0f).setUv(u * widthRatio, (v + vHeight) * heightRatio);
		buffer.addVertex(pose, x + renderWidth, y + renderHeight, 0f).setUv((u + uWidth) * widthRatio, (v + vHeight) * heightRatio);
		buffer.addVertex(pose, x + renderWidth, y, 0f).setUv((u + uWidth) * widthRatio, v * heightRatio);
		buffer.addVertex(pose, x, y, 0f).setUv(u * widthRatio, v * heightRatio);
		BufferUploader.drawWithShader(buffer.buildOrThrow());
	}

	public static void renderFullscreenTexture(GuiGraphics guiGraphics, ResourceLocation texture) {
		RenderSystem.disableDepthTest();
		RenderSystem.depthMask(false);
		resetShaderColour();
		guiGraphics.blit(texture, 0, 0, -90, 0, 0, guiGraphics.guiWidth(), guiGraphics.guiHeight(), guiGraphics.guiWidth(), guiGraphics.guiHeight());
		RenderSystem.depthMask(true);
		resetShaderColour();
	}

	public static void renderVerticalGradient(PoseStack poseStack, float x, float y, float width, float height, int topColour, int bottomColour) {
		MultiBufferSource.BufferSource bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();

		renderVerticalGradient(poseStack, bufferSource.getBuffer(RenderType.gui()), x, y, width, height, topColour, bottomColour);
		bufferSource.endBatch(RenderType.gui());
	}

	public static void renderVerticalGradient(PoseStack poseStack, VertexConsumer buffer, float x, float y, float width, float height, int topColour, int bottomColour) {
		final float alphaTop = (float)(topColour >> 24 & 255) / 255f;
		final float redTop = (float)(topColour >> 16 & 255) / 255f;
		final float greenTop = (float)(topColour >> 8 & 255) / 255f;
		final float blueTop = (float)(topColour & 255) / 255f;
		final float alphaBottom = (float)(bottomColour >> 24 & 255) / 255f;
		final float redBottom = (float)(bottomColour >> 16 & 255) / 255f;
		final float greenBottom = (float)(bottomColour >> 8 & 255) / 255f;
		final float blueBottom = (float)(bottomColour & 255) / 255f;
		final Matrix4f pose = poseStack.last().pose();

		buffer.addVertex(pose, x + width, y, 0).setColor(redTop, greenTop, blueTop, alphaTop);
		buffer.addVertex(pose, x, y, 0).setColor(redTop, greenTop, blueTop, alphaTop);
		buffer.addVertex(pose, x, y + height, 0).setColor(redBottom, greenBottom, blueBottom, alphaBottom);
		buffer.addVertex(pose, x + width, y + height, 0).setColor(redBottom, greenBottom, blueBottom, alphaBottom);
	}

	public static void drawRectangle(PoseStack poseStack, float x, float y, float width, float height, int colour) {
		MultiBufferSource.BufferSource bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();

		drawRectangle(poseStack, bufferSource.getBuffer(RenderType.gui()), x, y, width, height, colour);
		bufferSource.endBatch(RenderType.gui());
	}

	public static void drawRectangle(PoseStack poseStack, VertexConsumer buffer, float x, float y, float width, float height, int colour) {
		final float alpha = (float)(colour >> 24 & 255) / 255f;
		final float red = (float)(colour >> 16 & 255) / 255f;
		final float green = (float)(colour >> 8 & 255) / 255f;
		final float blue = (float)(colour & 255) / 255f;
		final Matrix4f pose = poseStack.last().pose();

		buffer.addVertex(pose, x, y + height, 0).setColor(red, green, blue, alpha);
		buffer.addVertex(pose, x + width, y + height, 0).setColor(red, green, blue, alpha);
		buffer.addVertex(pose, x + width, y, 0).setColor(red, green, blue, alpha);
		buffer.addVertex(pose, x, y, 0).setColor(red, green, blue, alpha);
	}



	public static void renderItemInGui(PoseStack matrix, Minecraft mc, ItemStack stack, int x, int y) {
		BakedModel model = mc.getItemRenderer().getModel(stack, null, null, 0);

		matrix.pushPose();
		RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
		RenderSystem.setShaderTexture(0, InventoryMenu.BLOCK_ATLAS);
		mc.getTextureManager().getTexture(InventoryMenu.BLOCK_ATLAS).setFilter(false, false);
		RenderSystem.enableBlend();
		RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
		RenderSystem.setShaderColor(1, 1, 1, 1);
		matrix.translate((float)x, (float)y, 100.0);
		matrix.translate(8, 8, 0);
		matrix.scale(1, -1, 1);
		matrix.scale(16, 16, 16);

		MultiBufferSource.BufferSource renderTypeBuffer = Minecraft.getInstance().renderBuffers().bufferSource();
		boolean useItemLight = !model.usesBlockLight();

		if (useItemLight)
			Lighting.setupForFlatItems();

		mc.getItemRenderer().render(stack, ItemDisplayContext.GUI, false, matrix, renderTypeBuffer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, model);
		renderTypeBuffer.endBatch();
		RenderSystem.enableDepthTest();

		if (useItemLight)
			Lighting.setupFor3DItems();

		matrix.popPose();
	}


	public static void prepSpriteRender(ResourceLocation sprite) {
		prepRenderTexture(getSprite(sprite).atlasLocation());
	}

	public static TextureAtlasSprite getSprite(ResourceLocation path) {
		return Minecraft.getInstance().getGuiSprites().getSprite(path);
	}

	public static void prepRenderTexture(ResourceLocation texture) {
		RenderSystem.setShader(GameRenderer::getPositionTexShader);
		setRenderingTexture(texture);
	}

	public static void setRenderingTexture(ResourceLocation texture) {
		RenderSystem.setShaderTexture(0, texture);
	}

	public static void resetShaderColour() {
		RenderSystem.setShaderColor(1, 1, 1, 1);
	}

	public static void setDefaultAlphaBlend() {
		RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
	}

	public static int selectVForWidgetState(AbstractWidget widget, int disabledV, int activeV, int focussedV) {
		return widget.isActive() ? widget.isHoveredOrFocused() ? focussedV : activeV : disabledV;
	}

}
