package net.kaupenjoe.tutorialmod.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.List;

public class FireworkRocketExample {

    // 创建自定义烟花火箭
    public static ItemStack createCustomFireworkRocket() {
        ItemStack fireworkRocket = new ItemStack(Items.FIREWORK_ROCKET);

        // 创建爆炸效果列表
        List<FireworkExplosion> explosions = List.of(
                // 第一个爆炸：红色和绿色的大型球状，渐变为蓝色，有拖尾
                new FireworkExplosion(
                        FireworkExplosion.Shape.LARGE_BALL,
                        IntList.of(0xFF0000, 0x00FF00),  // 红色、绿色
                        IntList.of(0x0000FF),            // 渐变为蓝色
                        true,                            // 有拖尾
                        false                            // 无闪烁
                ),
                // 第二个爆炸：黄色的星形，有闪烁效果
                new FireworkExplosion(
                        FireworkExplosion.Shape.STAR,
                        IntList.of(0xFFFF00),            // 黄色
                        IntList.of(),                    // 无渐变
                        false,                           // 无拖尾
                        true                             // 有闪烁
                ),
                // 第三个爆炸：紫色的苦力怕形状
                new FireworkExplosion(
                        FireworkExplosion.Shape.CREEPER,
                        IntList.of(0xFF00FF),            // 紫色
                        IntList.of(0x00FFFF),            // 渐变为青色
                        false,                           // 无拖尾
                        false                            // 无闪烁
                )
        );

        // 创建 Fireworks 组件（飞行时间3，爆炸效果列表）
        Fireworks fireworks = new Fireworks(3, explosions);

        // 将组件设置到 ItemStack
        fireworkRocket.set(DataComponents.FIREWORKS, fireworks);

        return fireworkRocket;
    }

    // 创建简单烟花火箭（单爆炸效果）
    public static ItemStack createSimpleFireworkRocket() {
        ItemStack fireworkRocket = new ItemStack(Items.FIREWORK_ROCKET);

        List<FireworkExplosion> explosions = List.of(
                new FireworkExplosion(
                        FireworkExplosion.Shape.SMALL_BALL,
                        IntList.of(0xFF0000),  // 红色
                        IntList.of(),          // 无渐变
                        false,                 // 无拖尾
                        false                  // 无闪烁
                )
        );

        Fireworks fireworks = new Fireworks(1, explosions);
        fireworkRocket.set(DataComponents.FIREWORKS, fireworks);

        return fireworkRocket;
    }

    // 创建只有飞行效果的烟花火箭（没有爆炸）
    public static ItemStack createFlightOnlyFireworkRocket() {
        ItemStack fireworkRocket = new ItemStack(Items.FIREWORK_ROCKET);

        Fireworks fireworks = new Fireworks(2, List.of());  // 空爆炸列表
        fireworkRocket.set(DataComponents.FIREWORKS, fireworks);

        return fireworkRocket;
    }
}