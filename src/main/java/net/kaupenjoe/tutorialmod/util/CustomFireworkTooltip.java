package net.kaupenjoe.tutorialmod.util;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;

import java.util.List;
import java.util.function.Consumer;

public class CustomFireworkTooltip
{
 
 // 方法1：直接在物品类中重写 appendHoverText 方法
 public static class CustomFireworkRocketItem
         extends Item
 {
  public CustomFireworkRocketItem(Properties properties)
  {
   super(properties);
  }
  
  @Override
  public void appendHoverText(
          ItemStack stack,
          TooltipContext context,
          List<Component> tooltip,
          TooltipFlag flag
                             )
  {
   super.appendHoverText(
           stack,
           context,
           tooltip,
           flag
                        );
   
   // 获取 Fireworks 组件
   Fireworks fireworks = stack.get(DataComponents.FIREWORKS);
   if (fireworks != null)
   {
    addCustomFireworkTooltip(
            fireworks,
            tooltip::add
                            );
   }
  }
 }
 
 // 方法2：独立的工具提示添加方法
 public static void addCustomFireworkTooltip(
         Fireworks fireworks,
         Consumer<Component> tooltipAdder
                                            )
 {
  // 自定义标题
  tooltipAdder.accept(Component
                              .literal("=== 烟花配置 ===")
                              .withStyle(ChatFormatting.GOLD));
  
  // 飞行时间显示（自定义格式）
  if (fireworks.flightDuration() > 0)
  {
   String durationText = "✦".repeat(fireworks.flightDuration());
   tooltipAdder.accept(
           Component
                   .literal("飞行高度: ")
                   .append(Component
                                   .literal(durationText)
                                   .withStyle(ChatFormatting.YELLOW))
                   .append(" (" + fireworks.flightDuration() + "级)")
                   .withStyle(ChatFormatting.GRAY)
                      );
  }
  
  // 爆炸效果计数
  int explosionCount = fireworks
          .explosions()
          .size();
  tooltipAdder.accept(
          Component
                  .literal("爆炸效果: " + explosionCount + " 个")
                  .withStyle(ChatFormatting.DARK_GRAY)
                     );
  
  // 详细爆炸效果
  if (explosionCount > 0)
  {
   tooltipAdder.accept(Component
                               .literal("详细效果:")
                               .withStyle(ChatFormatting.DARK_GRAY));
   
   int index = 1;
   for (FireworkExplosion explosion : fireworks.explosions())
   {
    // 序号
    tooltipAdder.accept(
            Component
                    .literal("  " + index + ". ")
                    .append(explosion
                                    .shape()
                                    .getName())
                    .withStyle(ChatFormatting.WHITE)
                       );
    
    if (!explosion
            .colors()
            .isEmpty())
    {
     tooltipAdder.accept(
             Component
                     .literal("     颜色: ")
                     .withStyle(ChatFormatting.DARK_GRAY)
                        );
     explosion.addAdditionalTooltip(component ->
                                            tooltipAdder.accept(Component
                                                                        .literal("        ")
                                                                        .append(component))
                                   );
    }
    
    if (explosion.hasTrail() || explosion.hasTwinkle())
    {
     StringBuilder effects = new StringBuilder("     特效: ");
     if (explosion.hasTrail()) effects.append("拖尾 ");
     if (explosion.hasTwinkle()) effects.append("闪烁");
     tooltipAdder.accept(
             Component
                     .literal(effects.toString())
                     .withStyle(ChatFormatting.DARK_AQUA)
                        );
    }
    
    index++;
   }
  }
  
  // 底部说明
  tooltipAdder.accept(Component
                              .literal("右键发射")
                              .withStyle(
                                      ChatFormatting.ITALIC,
                                      ChatFormatting.DARK_GRAY
                                        ));
 }
 
}