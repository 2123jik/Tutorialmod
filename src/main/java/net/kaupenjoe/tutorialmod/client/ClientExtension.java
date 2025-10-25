package net.kaupenjoe.tutorialmod.client;

import net.kaupenjoe.tutorialmod.Config;
import net.kaupenjoe.tutorialmod.block.ModBlocks;
import net.kaupenjoe.tutorialmod.particle.ModParticles;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientBlockExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import org.joml.Vector3d;

@EventBusSubscriber()
public class ClientExtension {

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerBlock(new BismuthBlockExtensions(), ModBlocks.BISMUTH_BLOCK.get());
    }

    public static class BismuthBlockExtensions implements IClientBlockExtensions {
        private final RandomSource random = RandomSource.create();

        @Override
        public boolean addHitEffects(BlockState state, Level level, HitResult target, ParticleEngine manager) {
            if (target.getType() == HitResult.Type.BLOCK && level.isClientSide()) {
                BlockHitResult blockHit = (BlockHitResult) target;
                BlockPos pos = blockHit.getBlockPos();
                Direction side = blockHit.getDirection();

                // 获取点击面的中心坐标
                double x = pos.getX() + 0.5 + side.getStepX() * 0.5;
                double y = pos.getY() + 0.5 + side.getStepY() * 0.5;
                double z = pos.getZ() + 0.5 + side.getStepZ() * 0.5;

                // 在点击位置生成彩色粒子
                for (int i = 0; i < 5; i++) {
                    double offsetX = (random.nextDouble() - 0.5) * 0.5;
                    double offsetY = (random.nextDouble() - 0.5) * 0.5;
                    double offsetZ = (random.nextDouble() - 0.5) * 0.5;

                    // 使用不同颜色的粒子来模拟铋晶体的彩虹效果
                    level.addParticle(ModParticles.BISMUTH_PARTICLES.get(),
                            x + offsetX, y + offsetY, z + offsetZ,
                            0, 0, 0);
                }
                return true; // 阻止原版粒子
            }
            return false;
        }

        @Override
        public boolean addDestroyEffects(BlockState state, Level level, BlockPos pos, ParticleEngine manager) {
            if (level.isClientSide()) {
                // 生成更丰富的破坏粒子效果
                for (int i = 0; i < 15; i++) {
                    double x = pos.getX() + 0.1 + random.nextDouble() * 0.8;
                    double y = pos.getY() + 0.1 + random.nextDouble() * 0.8;
                    double z = pos.getZ() + 0.1 + random.nextDouble() * 0.8;

                    double speedX = (random.nextDouble() - 0.5) * 0.2;
                    double speedY = (random.nextDouble() - 0.5) * 0.2;
                    double speedZ = (random.nextDouble() - 0.5) * 0.2;

                    // 使用电火花和效果粒子混合
                    if (i % 3 == 0) {
                        level.addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, Config.tooltipBackgroundStart), x, y, z, speedX, speedY, speedZ);
                    } else {
                        level.addParticle(ParticleTypes.ELECTRIC_SPARK, x, y, z, speedX, speedY, speedZ);
                    }
                }
                return true; // 阻止原版破坏粒子
            }
            return false;
        }

        @Override
        public Vector3d getFogColor(BlockState state, LevelReader level, BlockPos pos, Entity entity, Vector3d originalColor, float partialTick) {
            // 为铋方块设置彩虹色雾效果
            if (state.getBlock() == ModBlocks.BISMUTH_BLOCK.get()) {
                // 基于时间变化的彩虹色
                long time = System.currentTimeMillis() % 5000;
                float hue = (float) time / 5000.0f;

                // HSV 到 RGB 转换（简化版）
                java.awt.Color color = java.awt.Color.getHSBColor(hue, 0.8f, 0.9f);
                return new Vector3d(color.getRed() / 255.0, color.getGreen() / 255.0, color.getBlue() / 255.0);
            }
            return originalColor;
        }

        @Override
        public boolean areBreakingParticlesTinted(BlockState state, net.minecraft.client.multiplayer.ClientLevel level, BlockPos pos) {
            // 为铋方块启用彩色破坏粒子
            return state.getBlock() == ModBlocks.BISMUTH_BLOCK.get();
        }
    }
}