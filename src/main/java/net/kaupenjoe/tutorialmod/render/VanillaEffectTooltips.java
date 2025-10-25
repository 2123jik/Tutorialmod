package net.kaupenjoe.tutorialmod.render;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.GatherEffectScreenTooltipsEvent;

import java.util.List;

@EventBusSubscriber
public class VanillaEffectTooltips {

    @SubscribeEvent
    public static void onGatherEffectTooltips(GatherEffectScreenTooltipsEvent event) {
        MobEffectInstance effect = event.getEffectInstance();
        List<Component> tooltip = event.getTooltip();

        // 为原版速度效果添加详细信息
        if (effect.getEffect() == MobEffects.MOVEMENT_SPEED) {
            addSpeedEffectDetails(tooltip, effect);
        }

        // 为原版力量效果添加详细信息
        else if (effect.getEffect() == MobEffects.DAMAGE_BOOST) {
            addStrengthEffectDetails(tooltip, effect);
        }

        // 为原版生命恢复效果添加详细信息
        else if (effect.getEffect() == MobEffects.REGENERATION) {
            addRegenerationDetails(tooltip, effect);
        }

        // 为原版中毒效果添加详细信息
        else if (effect.getEffect() == MobEffects.POISON) {
            addPoisonDetails(tooltip, effect);
        }

        // 为原版急迫效果添加详细信息
        else if (effect.getEffect() == MobEffects.DIG_SPEED) {
            addHasteDetails(tooltip, effect);
        }

        // 为原版跳跃提升添加详细信息
        else if (effect.getEffect() == MobEffects.JUMP) {
            addJumpBoostDetails(tooltip, effect);
        }

        // 为原版抗性提升添加详细信息
        else if (effect.getEffect() == MobEffects.DAMAGE_RESISTANCE) {
            addResistanceDetails(tooltip, effect);
        }
    }

    private static void addSpeedEffectDetails(List<Component> tooltip, MobEffectInstance effect) {
        tooltip.add(Component.empty()); // 空行分隔

        // 计算移动速度加成
        double speedMultiplier = 0.20 * (effect.getAmplifier() + 1); // 每级+20%
        int percentage = (int)(speedMultiplier * 100);

        tooltip.add(Component.literal("§6移动速度: +" + percentage + "%"));

        // 显示实际速度值
        if (Minecraft.getInstance().player != null) {
            double baseSpeed = 0.1; // 默认行走速度
            double newSpeed = baseSpeed * (1 + speedMultiplier);
            tooltip.add(Component.literal("§7实际速度: " + String.format("%.3f", newSpeed)));
        }

        // 等级信息
        if (effect.getAmplifier() > 0) {
            tooltip.add(Component.literal("§a等级 " + (effect.getAmplifier() + 1)));
        }
    }

    private static void addStrengthEffectDetails(List<Component> tooltip, MobEffectInstance effect) {
        tooltip.add(Component.empty());

        // 计算伤害加成（每级+3点伤害）
        int damageBonus = 3 * (effect.getAmplifier() + 1);

        tooltip.add(Component.literal("§6近战伤害: +" + damageBonus));
        tooltip.add(Component.literal("§7(对剑、斧等近战武器有效)"));

        // 显示对常见生物的影响
        if (effect.getAmplifier() == 0) {
            tooltip.add(Component.literal("§8• 可2击杀死僵尸"));
            tooltip.add(Component.literal("§8• 可3击杀死骷髅"));
        } else if (effect.getAmplifier() == 1) {
            tooltip.add(Component.literal("§8• 可1击杀死僵尸"));
            tooltip.add(Component.literal("§8• 可2击杀死骷髅"));
        }
    }

    private static void addRegenerationDetails(List<Component> tooltip, MobEffectInstance effect) {
        tooltip.add(Component.empty());

        // 恢复间隔和血量计算
        int intervalTicks = 50 >> effect.getAmplifier(); // 间隔刻数
        int healthPerHeal = 1; // 每次恢复的血量

        if (effect.getAmplifier() > 0) {
            healthPerHeal = 1 << effect.getAmplifier(); // 高级恢复更多
        }

        double intervalSeconds = intervalTicks / 20.0;

        tooltip.add(Component.literal("§6恢复效果:"));
        tooltip.add(Component.literal("§7每 " + String.format("%.1f", intervalSeconds) + " 秒恢复 " + healthPerHeal + " 点生命值"));

        // 计算总恢复量（如果效果不是永久的）
        if (!effect.isInfiniteDuration()) {
            int totalHeals = effect.getDuration() / intervalTicks;
            int totalHealth = totalHeals * healthPerHeal;
            tooltip.add(Component.literal("§a总共可恢复: " + totalHealth + " 点生命值"));
        }
    }

    private static void addPoisonDetails(List<Component> tooltip, MobEffectInstance effect) {
        tooltip.add(Component.empty());

        // 中毒伤害计算
        float damagePerHit = 1.0f;
        if (effect.getAmplifier() > 0) {
            damagePerHit += effect.getAmplifier() * 0.5f;
        }

        int intervalSeconds = 2; // 中毒间隔2秒

        tooltip.add(Component.literal("§4中毒伤害:"));
        tooltip.add(Component.literal("§c每 " + intervalSeconds + " 秒造成 " + String.format("%.1f", damagePerHit) + " 点伤害"));

        // 不会致死的提示
        tooltip.add(Component.literal("§7(不会将生命值降低到 1 点以下)"));

        // 对亡灵生物无效的提示
        tooltip.add(Component.literal("§8对亡灵生物无效"));
    }

    private static void addHasteDetails(List<Component> tooltip, MobEffectInstance effect) {
        tooltip.add(Component.empty());

        // 挖掘速度加成计算
        double hasteMultiplier = 0.20 * (effect.getAmplifier() + 1); // 每级+20%
        int percentage = (int)(hasteMultiplier * 100);

        tooltip.add(Component.literal("§6挖掘速度: +" + percentage + "%"));

        // 实际应用示例
        tooltip.add(Component.literal("§7影响:"));
        tooltip.add(Component.literal("§8• 石头: " + getMiningTime("stone", hasteMultiplier)));
        tooltip.add(Component.literal("§8• 木头: " + getMiningTime("wood", hasteMultiplier)));
        tooltip.add(Component.literal("§8• 矿石: " + getMiningTime("ore", hasteMultiplier)));
    }

    private static void addJumpBoostDetails(List<Component> tooltip, MobEffectInstance effect) {
        tooltip.add(Component.empty());

        // 跳跃高度计算（每级+0.5格）
        float jumpHeight = 1.25f + (0.5f * effect.getAmplifier());

        tooltip.add(Component.literal("§6跳跃高度: " + String.format("%.2f", jumpHeight) + " 格"));
        tooltip.add(Component.literal("§7坠落伤害: -" + (effect.getAmplifier() + 1) + " 点减免"));

        // 特殊提示
        if (effect.getAmplifier() >= 2) {
            tooltip.add(Component.literal("§b可跳过 2 格高的障碍"));
        }
    }

    private static void addResistanceDetails(List<Component> tooltip, MobEffectInstance effect) {
        tooltip.add(Component.empty());

        // 伤害减免计算（每级+20%）
        int resistanceLevel = effect.getAmplifier() + 1;
        float damageReduction = 0.20f * resistanceLevel;
        int percentage = (int)(damageReduction * 100);

        tooltip.add(Component.literal("§6伤害减免: " + percentage + "%"));

        // 伤害计算示例
        tooltip.add(Component.literal("§7示例:"));
        tooltip.add(Component.literal("§8• 僵尸攻击(3❤): → " + calculateReducedDamage(3, damageReduction) + "❤"));
        tooltip.add(Component.literal("§8• 骷髅射击(2❤): → " + calculateReducedDamage(2, damageReduction) + "❤"));

        // 对爆炸伤害也有效
        tooltip.add(Component.literal("§a对爆炸和火焰伤害同样有效"));
    }

    // 辅助方法
    private static String getMiningTime(String blockType, double hasteMultiplier) {
        double baseTime;
        switch (blockType) {
            case "stone": baseTime = 1.5; break;
            case "wood": baseTime = 1.0; break;
            case "ore": baseTime = 3.0; break;
            default: baseTime = 2.0;
        }

        double newTime = baseTime / (1 + hasteMultiplier);
        return String.format("%.1f秒", newTime);
    }

    private static String calculateReducedDamage(float originalDamage, float reduction) {
        float reducedDamage = originalDamage * (1 - reduction);
        return String.format("%.1f", reducedDamage);
    }
}