package net.kaupenjoe.tutorialmod.component;


import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.critereon.BlockPredicate;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Unit;
import net.minecraft.world.LockCode;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.PotionContents;

import net.minecraft.world.item.armortrim.*;
import net.minecraft.world.item.component.*;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.*;

import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

import javax.annotation.Nullable;
import java.util.*;

/**
 * 物品组件设置工具类 提供各种用于修改物品堆（ItemStack）组件的方法
 *
 * @author me
 * @version 1.0
 */
@EventBusSubscriber
public class TestArmorStand
{
    public static Entity testarmorstand = null;

    public static void setTestArmorStand(Entity entity) {
        testarmorstand = entity;
    }

    /**
     * 事件监听器：当放置方块时生成带有自定义物品的盔甲架
     *
     * @param event 方块实体放置事件
     */
    @SubscribeEvent
    public static void spawn(BlockEvent.EntityPlaceEvent event)
    {
        if (event.getPlacedBlock()
                .getBlock()
                .equals(Blocks.BEDROCK))
        {
            Level level = (Level) event.getLevel();

            ArmorStand testarmorstand = new ArmorStand(EntityType.ARMOR_STAND,
                    level);
            ItemStack itemStack = new ItemStack(Blocks.CHEST);
            ItemLore lore = new ItemLore(List.of(Component.literal("传说之剑")
                            .withStyle(ChatFormatting.GOLD),
                    Component.literal("攻击力: 100")
                            .withStyle(ChatFormatting.RED),
                    Component.translatable("item.unique.weapon")));
            AdventureModePredicate canBreakMultiple = new AdventureModePredicate(List.of(BlockPredicate.Builder.block()
                            .of(Blocks.STONE,
                                    Blocks.COBBLESTONE)
                            .build(),
                    BlockPredicate.Builder.block()
                            .of(Blocks.DIRT)
                            .build()),
                    true);
            ChargedProjectiles crossbowProjectiles = ChargedProjectiles.of(List.of(new ItemStack(Items.ARROW),
                    new ItemStack(Items.SPECTRAL_ARROW),
                    new ItemStack(Items.TRIDENT)

            ));
            PotionContents strongHealingPotion = new PotionContents(Optional.empty(),
                    Optional.empty(),
                    List.of(new MobEffectInstance(MobEffects.REGENERATION,
                                    3600,
                                    1,
                                    false,
                                    true,
                                    true),
                            new MobEffectInstance(MobEffects.MOVEMENT_SPEED,
                                    1800,
                                    0,
                                    false,
                                    true,
                                    true),

                            new MobEffectInstance(MobEffects.DAMAGE_BOOST,
                                    2400,
                                    2,
                                    false,
                                    true,
                                    true),
                            new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,
                                    1200,
                                    1,
                                    false,
                                    true,
                                    true),
                            new MobEffectInstance(MobEffects.FIRE_RESISTANCE,
                                    6000,
                                    0,
                                    false,
                                    true,
                                    true),

                            new MobEffectInstance(MobEffects.WEAKNESS,
                                    1800,
                                    1,
                                    false,
                                    true,
                                    true),
                            new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,
                                    1200,
                                    0,
                                    false,
                                    true,
                                    true),

                            new MobEffectInstance(MobEffects.DIG_SPEED,
                                    4800,
                                    2,
                                    false,
                                    true,
                                    true),
                            new MobEffectInstance(MobEffects.LUCK,
                                    3600,
                                    1,
                                    false,
                                    true,
                                    true)));

            setEnchant(itemStack,
                    level,
                    Enchantments.LOOTING,
                    10);
            addAttribute(itemStack,
                    Attributes.ATTACK_DAMAGE,
                    4,
                    EquipmentSlotGroup.MAINHAND,
                    AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
            setUnbreakable(itemStack,
                    true);
            setTrim(itemStack,
                    level,
                    TrimMaterials.DIAMOND,
                    TrimPatterns.BOLT);
            hideAdditionalTooltip(itemStack);
            setRarity(itemStack,
                    Rarity.EPIC);
            setFood(itemStack,
                    1,
                    1.0f,
                    true,
                    1.0f,
                    Optional.empty(),
                    MobEffects.MOVEMENT_SPEED,
                    200,
                    2,
                    false,
                    true,
                    true,
                    null);
            setBannerPatternLayers(itemStack,
                    level,
                    BannerPatterns.BORDER);
            setBaseColor(itemStack,
                    DyeColor.RED);
            setBee(itemStack,
                    new Bee(EntityType.BEE,
                            level));
            setChargedProjectiles(itemStack,
                    crossbowProjectiles);

//            setLore(itemStack,
//                    Collections.singletonList(lore));
            setCanBreak(itemStack,
                    canBreakMultiple);
            setPotionContents(itemStack,
                    strongHealingPotion);
            setBlockState(itemStack,
                    BlockStateProperties.FACING,
                    Direction.EAST);
            setJukeboxPlayable(itemStack,
                    JukeboxSongs.CAT);
            List<FireworkExplosion> explosions = List.of(
                    // 第一个爆炸：红色和绿色的大型球状，渐变为蓝色，有拖尾
                    new FireworkExplosion(FireworkExplosion.Shape.LARGE_BALL,
                            IntList.of(0xFF0000,
                                    0x00FF00),
                            // 红色、绿色
                            IntList.of(0x0000FF),
                            // 渐变为蓝色
                            true,
                            // 有拖尾
                            false
                            // 无闪烁
                    ),
                    // 第二个爆炸：黄色的星形，有闪烁效果
                    new FireworkExplosion(FireworkExplosion.Shape.STAR,
                            IntList.of(0xFFFF00),
                            // 黄色
                            IntList.of(),
                            // 无渐变
                            false,
                            // 无拖尾
                            true
                            // 有闪烁
                    ),
                    // 第三个爆炸：紫色的苦力怕形状
                    new FireworkExplosion(FireworkExplosion.Shape.CREEPER,
                            IntList.of(0xFF00FF),
                            // 紫色
                            IntList.of(0x00FFFF),
                            // 渐变为青色
                            false,
                            // 无拖尾
                            false
                            // 无闪烁
                    ));
            var itemStack1 = new ItemStack(Items.FIREWORK_ROCKET);
            Fireworks fireworks = new Fireworks(3,
                    explosions);


            itemStack1.set(DataComponents.FIREWORKS,
                    fireworks);
            List<ItemStack> a = new ArrayList<>();
            for (int i = 0; i < 63; i++)
            {
                a.add(i,
                        itemStack1);
            }
            setChargedProjectiles(itemStack,
                    ChargedProjectiles.of(a));
//            setFireworkExplosion(itemStack, explosion);


            testarmorstand.setItemSlot(EquipmentSlot.MAINHAND,
                    itemStack1);
            testarmorstand.setItemSlot(EquipmentSlot.HEAD,
                    itemStack.copy());
            testarmorstand.setPos(event.getPos()
                    .getCenter()
                    .add(0,
                            3,
                            0));

            level.addFreshEntity(testarmorstand);
            setTestArmorStand(testarmorstand);
        }
    }
//    @SubscribeEvent
    public static void onRenderWorldLast(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            return;
        }

        if (testarmorstand != null && testarmorstand.isAlive()) {
            PoseStack poseStack = event.getPoseStack();
            MultiBufferSource.BufferSource bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();
            AABB aabb = testarmorstand.getBoundingBox();

            poseStack.pushPose();

            // 可选：调整相机相对位置
            Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
            Vec3 cameraPos = camera.getPosition();
            poseStack.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);

            // 渲染包围盒
            LevelRenderer.renderLineBox(
                    poseStack,
                    bufferSource.getBuffer(RenderType.lines()),
                    aabb,
                    1.0f, 0.0f, 0.0f, 1.0f  // 红色
            );

            poseStack.popPose();
            bufferSource.endBatch();
        }
    }

    /**
     * 为物品添加属性修饰符
     *
     * @param itemStack 要修改的物品堆
     * @param attribute 要添加的属性
     * @param amount    属性值（根据操作类型决定具体含义）
     * @param slot      装备槽位组，决定属性生效的位置
     * @param operation 属性操作类型（ADD_VALUE, ADD_MULTIPLIED_BASE, ADD_MULTIPLIED_TOTAL）
     */
    public static void addAttribute(ItemStack itemStack, Holder<Attribute> attribute, double amount, EquipmentSlotGroup slot, AttributeModifier.Operation operation)
    {
        itemStack.set(DataComponents.ATTRIBUTE_MODIFIERS,
                getOriginalAttribute(itemStack).add(attribute,
                                new AttributeModifier(ResourceLocation.withDefaultNamespace(String.valueOf(UUID.randomUUID())),
                                        amount,
                                        operation),
                                slot)
                        .build());
    }


    public static ItemAttributeModifiers.Builder getOriginalAttribute(ItemStack itemStack)
    {
        ItemAttributeModifiers original = itemStack.get(DataComponents.ATTRIBUTE_MODIFIERS);
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();

        if (original != null)
        {
            for (ItemAttributeModifiers.Entry entry : original.modifiers())
            {
                builder.add(entry.attribute(),
                        entry.modifier(),
                        entry.slot());
            }
        }
        return builder;
    }


    /**
     * 设置物品的不可破坏属性
     *
     * @param itemStack     要修改的物品堆
     * @param showInTooltip 是否在工具提示中显示不可破坏信息
     */
    public static void setUnbreakable(ItemStack itemStack, boolean showInTooltip)
    {
        itemStack.set(DataComponents.UNBREAKABLE,
                new Unbreakable(showInTooltip));
    }


    /**
     * 为物品添加附魔
     *
     * @param itemStack              要附魔的物品堆
     * @param level                  世界级别，用于获取注册表访问权限
     * @param enchantmentResourceKey 附魔的资源键
     * @param tier                   附魔等级
     */
    public static void setEnchant(ItemStack itemStack, Level level, ResourceKey<Enchantment> enchantmentResourceKey, int tier)
    {
        itemStack.enchant(getHolder(enchantmentResourceKey,
                        level),
                tier);
    }


    /**
     * 为盔甲物品添加盔甲装饰
     *
     * @param itemStack               要装饰的盔甲物品堆
     * @param level                   世界级别，用于获取注册表访问权限
     * @param trimMaterialResourceKey 装饰材料的资源键
     * @param trimPatternsResourceKey 装饰图案的资源键
     */
    public static void setTrim(ItemStack itemStack, Level level, ResourceKey<TrimMaterial> trimMaterialResourceKey, ResourceKey<TrimPattern> trimPatternsResourceKey)
    {
        itemStack.set(DataComponents.TRIM,
                new ArmorTrim(getHolder(trimMaterialResourceKey,
                        level),
                        getHolder(trimPatternsResourceKey,
                                level),
                        true));
    }


    /**
     * 隐藏物品的主要工具提示信息
     *
     * @param itemStack 要隐藏工具提示的物品堆
     */
    public static void hideTooltip(ItemStack itemStack)
    {
        itemStack.set(DataComponents.HIDE_TOOLTIP,
                Unit.INSTANCE);
    }


    /**
     * 隐藏物品的额外工具提示信息（如附魔、属性等）
     *
     * @param itemStack 要隐藏额外工具提示的物品堆
     */
    public static void hideAdditionalTooltip(ItemStack itemStack)
    {
        itemStack.set(DataComponents.HIDE_ADDITIONAL_TOOLTIP,
                Unit.INSTANCE);
    }


    /**
     * 设置物品的稀有度
     *
     * @param stack  要设置稀有度的物品堆
     * @param rarity 稀有度等级（COMMON, UNCOMMON, RARE, EPIC）
     */
    public static void setRarity(ItemStack stack, Rarity rarity)
    {
        stack.set(DataComponents.RARITY,
                rarity);
    }


    /**
     * 为物品设置食物属性，包括营养值、饱和度、效果等
     *
     * @param stack              要设置为食物的物品堆
     * @param nutrition          饥饿值恢复量
     * @param saturationModifier 有效饱和度 = min(2*营养值*饱和度修饰符,5,预计饥饿值)
     * @param canAlwaysEat       是否始终可食用（即使饥饿值已满）
     * @param probability        效果触发的概率（0.0 - 1.0）
     * @param usingConvertsTo    食用后转换成的物品（可为null）
     * @param effect             要添加的效果类型
     * @param duration           效果持续时间（刻）
     * @param amplifier          效果等级（0为基础等级）
     * @param ambient            是否为领域效果，如信标
     * @param visible            效果是否显示粒子效果
     * @param showIcon           效果是否在HUD中显示图标
     * @param hiddenEffect       隐藏的次级效果（可为null）
     * @1. 当 exhaustionLevel > 4.0F 时，先减少饱和度
     * @2. 只有饱和度为0时，才会减少饥饿值
     */
    public static void setFood(ItemStack stack, int nutrition, float saturationModifier, boolean canAlwaysEat, float probability, Optional<ItemStack> usingConvertsTo, Holder<MobEffect> effect, int duration, int amplifier, boolean ambient, boolean visible, boolean showIcon, @Nullable MobEffectInstance hiddenEffect)
    {
        FoodProperties.Builder foodBuilder = new FoodProperties.Builder();

        if (canAlwaysEat)
        {
            foodBuilder.alwaysEdible();
        }

        foodBuilder.nutrition(nutrition)
                .saturationModifier(saturationModifier);

        if (usingConvertsTo != null && usingConvertsTo.isPresent())
        {
            foodBuilder.usingConvertsTo(usingConvertsTo.get()
                    .getItem());
        }

        foodBuilder.effect(() -> new MobEffectInstance(effect,
                        duration,
                        amplifier,
                        ambient,
                        visible,
                        showIcon,
                        hiddenEffect),
                probability);

        stack.set(DataComponents.FOOD,
                foodBuilder.build());
    }


    public static void setBannerPatternLayers(ItemStack itemStack, Level level, ResourceKey<BannerPattern> BannerPattern)
    {
        BannerPatternLayers.Builder builder = new BannerPatternLayers.Builder();
        builder.add(new BannerPatternLayers.Layer(getHolder(BannerPattern,
                level),
                DyeColor.ORANGE));
        itemStack.set(DataComponents.BANNER_PATTERNS,
                builder.build());
    }


    public static void setBaseColor(ItemStack itemStack, DyeColor dyeColor)
    {
        itemStack.set(DataComponents.BASE_COLOR,
                dyeColor);
    }


    public static void setBee(ItemStack itemStack, Entity bee)
    {
        List<BeehiveBlockEntity.Occupant> currentBees = itemStack.get(DataComponents.BEES);
        if (currentBees == null)
        {
            currentBees = new ArrayList<>();
        }
        currentBees.add(BeehiveBlockEntity.Occupant.of(bee));
        itemStack.set(DataComponents.BEES,
                currentBees);
    }


    public static void setBlockEntityData(ItemStack itemStack)
    {

    }


    public static void setBlockState(ItemStack itemStack, Object... propertiesAndValues)
    {
        BlockItemStateProperties propsBuilder = BlockItemStateProperties.EMPTY;

        for (int i = 0; i < propertiesAndValues.length; i += 2)
        {
            if (!(propertiesAndValues[i] instanceof Property<?> property))
            {
                LogUtils.getLogger()
                        .error("参数 {} 不是有效的 Property 类型",
                                i);
                continue;
            }

            Object value = propertiesAndValues[i + 1];

            try
            {
                // 使用泛型安全的方式设置属性
                setPropertyValue(propsBuilder,
                        property,
                        value);
            } catch (ClassCastException e)
            {
                LogUtils.getLogger()
                        .error("属性值类型不匹配: 属性 {}, 值 {}, 期望类型 {}",
                                property.getName(),
                                value,
                                property.getValueClass()
                                        .getSimpleName());
                throw e;
            } catch (Exception e)
            {
                LogUtils.getLogger()
                        .error("设置属性失败: 属性 {}, 值 {}",
                                property.getName(),
                                value,
                                e);
                throw new RuntimeException("Failed to set block state property",
                        e);
            }
        }

        itemStack.set(DataComponents.BLOCK_STATE,
                propsBuilder);
    }


    // 泛型安全的属性设置方法
    @SuppressWarnings("unchecked")
    private static <T extends Comparable<T>> void setPropertyValue(BlockItemStateProperties builder, Property<?> property, Object value)
    {
        Property<T> typedProperty = (Property<T>) property;
        T typedValue = (T) value;

        // 验证值是否在属性的有效值范围内
        if (!typedProperty.getPossibleValues()
                .contains(typedValue))
        {
            throw new IllegalArgumentException(String.format("值 %s 不在属性 %s 的有效范围内: %s",
                    value,
                    property.getName(),
                    typedProperty.getPossibleValues()));
        }

        builder.with(typedProperty,
                typedValue);
    }


    // BUCKET_ENTITY_DATA - 桶中实体数据（如鱼桶）
    public static void setBucketEntityData(ItemStack itemStack, CustomData entityData)
    {
        itemStack.set(DataComponents.BUCKET_ENTITY_DATA,
                entityData);
    }


    // BUNDLE_CONTENTS - 收纳袋内容
    public static void setBundleContents(ItemStack itemStack, BundleContents contents)
    {
        itemStack.set(DataComponents.BUNDLE_CONTENTS,
                contents);
    }


    // CAN_BREAK - 设置可破坏的方块
    public static void setCanBreak(ItemStack itemStack, AdventureModePredicate breakableBlocks)
    {
        itemStack.set(DataComponents.CAN_BREAK,
                breakableBlocks);
    }


    // CAN_PLACE_ON - 设置可放置的方块
    public static void setCanPlaceOn(ItemStack itemStack, AdventureModePredicate placeableBlocks)
    {
        itemStack.set(DataComponents.CAN_PLACE_ON,
                placeableBlocks);
    }


    // CHARGED_PROJECTILES - 弩的装填投射物
    public static void setChargedProjectiles(ItemStack itemStack, ChargedProjectiles projectiles)
    {
        itemStack.set(DataComponents.CHARGED_PROJECTILES,
                projectiles);
    }

    // COMMON_ITEM_COMPONENTS - 通用物品组件


    // CONTAINER - 容器物品内容（如潜影盒）
    public static void setContainer(ItemStack itemStack, List<ItemContainerContents> containerItems)
    {
        itemStack.set(DataComponents.CONTAINER,
                containerItems.getFirst());
    }


    // CONTAINER_LOOT - 容器战利品
    public static void setContainerLoot(ItemStack itemStack, SeededContainerLoot lootTable)
    {
        itemStack.set(DataComponents.CONTAINER_LOOT,
                lootTable);
    }


    // CREATIVE_SLOT_LOCK - 创造模式物品栏锁定
    public static void setCreativeSlotLock(ItemStack itemStack, Unit locked)
    {
        itemStack.set(DataComponents.CREATIVE_SLOT_LOCK,
                locked);
    }


    // CUSTOM_DATA - 自定义NBT数据
    public static void setCustomData(ItemStack itemStack, CustomData customData)
    {
        itemStack.set(DataComponents.CUSTOM_DATA,
                customData);
    }


    // CUSTOM_MODEL_DATA - 自定义模型数据
    public static void setCustomModelData(ItemStack itemStack, CustomModelData modelData)
    {
        itemStack.set(DataComponents.CUSTOM_MODEL_DATA,
                modelData);
    }


    // CUSTOM_NAME - 自定义名称
    public static void setCustomName(ItemStack itemStack, Component name)
    {
        itemStack.set(DataComponents.CUSTOM_NAME,
                name);
    }


    // DAMAGE - 设置物品损坏值
    public static void setDamage(ItemStack itemStack, int damage)
    {
        itemStack.set(DataComponents.DAMAGE,
                damage);
    }


    // DEBUG_STICK_STATE - 调试棒状态
    public static void setDebugStickState(ItemStack itemStack, DebugStickState debugState)
    {
        itemStack.set(DataComponents.DEBUG_STICK_STATE,
                debugState);
    }


    // DYED_COLOR - 染色颜色
    public static void setDyedColor(ItemStack itemStack, DyedItemColor color)
    {
        itemStack.set(DataComponents.DYED_COLOR,
                color);
    }


    // ENCHANTMENT_GLINT_OVERRIDE - 附魔光效覆盖
    public static void setEnchantmentGlintOverride(ItemStack itemStack, boolean showGlint)
    {
        itemStack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE,
                showGlint);
    }


    // ENTITY_DATA - 实体数据（如刷怪蛋）
    public static void setEntityData(ItemStack itemStack, CustomData entityData)
    {
        itemStack.set(DataComponents.ENTITY_DATA,
                entityData);
    }


    // FIRE_RESISTANT - 防火属性
    public static void setFireResistant(ItemStack itemStack, Unit fireResistant)
    {
        itemStack.set(DataComponents.FIRE_RESISTANT,
                fireResistant);
    }


    // FIREWORK_EXPLOSION - 烟花爆炸效果
    public static void setFireworkExplosion(ItemStack itemStack, FireworkExplosion explosion)
    {
        itemStack.set(DataComponents.FIREWORK_EXPLOSION,
                explosion);
    }


    // INSTRUMENT - 乐器（如山羊角）
    public static void setInstrument(ItemStack itemStack, Holder<Instrument> instrument)
    {
        itemStack.set(DataComponents.INSTRUMENT,
                instrument);
    }


    // INTANGIBLE_PROJECTILE - 无形投射物（如光灵箭）
    public static void setIntangibleProjectile(ItemStack itemStack, Unit intangible)
    {
        itemStack.set(DataComponents.INTANGIBLE_PROJECTILE,
                intangible);
    }


    // ITEM_NAME - 物品名称
    public static void setItemName(ItemStack itemStack, Component name)
    {
        itemStack.set(DataComponents.ITEM_NAME,
                name);
    }


    // JUKEBOX_PLAYABLE - 唱片机可播放
    public static void setJukeboxPlayable(ItemStack itemStack, ResourceKey song)
    {
        itemStack.set(DataComponents.JUKEBOX_PLAYABLE,
                new JukeboxPlayable(new EitherHolder<>(song),
                        true));
    }


    // LOCK - 物品锁定
    public static void setLock(ItemStack itemStack, LockCode lockKey)
    {
        itemStack.set(DataComponents.LOCK,
                lockKey);
    }


    // LODESTONE_TRACKER - 磁石指针追踪
    public static void setLodestoneTracker(ItemStack itemStack, @Nullable LodestoneTracker trackedPosition)
    {
        itemStack.set(DataComponents.LODESTONE_TRACKER,
                trackedPosition);
    }


    // LORE - 物品描述
    public static void setLore(ItemStack itemStack, ItemLore loreLines)
    {
        itemStack.set(DataComponents.LORE,
                loreLines);
    }


    // MAP_COLOR - 地图颜色
    public static void setMapColor(ItemStack itemStack, MapItemColor color)
    {
        itemStack.set(DataComponents.MAP_COLOR,
                color);
    }


    // MAP_DECORATIONS - 地图标记
    public static void setMapDecorations(ItemStack itemStack, MapDecorations decorations)
    {
        itemStack.set(DataComponents.MAP_DECORATIONS,
                decorations);
    }


    // MAP_ID - 地图ID
    public static void setMapId(ItemStack itemStack, MapId mapId)
    {
        itemStack.set(DataComponents.MAP_ID,
                mapId);
    }


    // MAP_POST_PROCESSING - 地图后处理
    public static void setMapPostProcessing(ItemStack itemStack, MapPostProcessing postProcessed)
    {
        itemStack.set(DataComponents.MAP_POST_PROCESSING,
                postProcessed);
    }


    // MAX_DAMAGE - 最大耐久度
    public static void setMaxDamage(ItemStack itemStack, int maxDamage)
    {
        itemStack.set(DataComponents.MAX_DAMAGE,
                maxDamage);
    }


    // MAX_STACK_SIZE - 最大堆叠数量
    public static void setMaxStackSize(ItemStack itemStack, int maxStackSize)
    {
        itemStack.set(DataComponents.MAX_STACK_SIZE,
                maxStackSize);
    }


    // NOTE_BLOCK_SOUND - 音符方块音效
    public static void setNoteBlockSound(ItemStack itemStack, ResourceLocation instrument)
    {
        itemStack.set(DataComponents.NOTE_BLOCK_SOUND,
                instrument);
    }


    // OMINOUS_BOTTLE_AMPLIFIER - 不详之瓶放大器
    public static void setOminousBottleAmplifier(ItemStack itemStack, int amplifier)
    {
        itemStack.set(DataComponents.OMINOUS_BOTTLE_AMPLIFIER,
                amplifier);
    }


    // POT_DECORATIONS - 陶罐花纹
    public static void setPotDecorations(ItemStack itemStack, List<PotDecorations> decorations)
    {
        itemStack.set(DataComponents.POT_DECORATIONS,
                decorations.getFirst());
    }


    // POTION_CONTENTS - 药水内容
    public static void setPotionContents(ItemStack itemStack, PotionContents contents)
    {
        itemStack.set(DataComponents.POTION_CONTENTS,
                contents);
    }


    // PROFILE - 玩家资料（如玩家头）
    public static void setProfile(ItemStack itemStack, ResolvableProfile profile)
    {
        itemStack.set(DataComponents.PROFILE,
                profile);
    }


    // RECIPES - 已知配方
    public static void setRecipes(ItemStack itemStack, List<ResourceLocation> knownRecipes)
    {
        itemStack.set(DataComponents.RECIPES,
                knownRecipes);
    }


    // REPAIR_COST - 修复成本
    public static void setRepairCost(ItemStack itemStack, int repairCost)
    {
        itemStack.set(DataComponents.REPAIR_COST,
                repairCost);
    }


    // STORED_ENCHANTMENTS - 存储的附魔
    public static void setStoredEnchantments(ItemStack itemStack, ItemEnchantments enchantments)
    {
        itemStack.set(DataComponents.STORED_ENCHANTMENTS,
                enchantments);
    }


    // SUSPICIOUS_STEW_EFFECTS - 迷之炖效果
    public static void setSuspiciousStewEffects(ItemStack itemStack, List<SuspiciousStewEffects> effects)
    {
        itemStack.set(DataComponents.SUSPICIOUS_STEW_EFFECTS,
                effects.getFirst());
    }


    // TOOL - 工具属性
    public static void setTool(ItemStack itemStack, Tool tool)
    {
        itemStack.set(DataComponents.TOOL,
                tool);
    }


    // WRITABLE_BOOK_CONTENT - 书与笔内容
    public static void setWritableBookContent(ItemStack itemStack, List<WritableBookContent> pages)
    {
        itemStack.set(DataComponents.WRITABLE_BOOK_CONTENT,
                pages.getFirst());
    }


    // WRITTEN_BOOK_CONTENT - 成书内容
    public static void setWrittenBookContent(ItemStack itemStack, WrittenBookContent content)
    {
        itemStack.set(DataComponents.WRITTEN_BOOK_CONTENT,
                content);
    }


    /**
     * 通用方法：通过资源键获取对应的 Holder 引用
     *
     * @param <T>         注册表项的类型
     * @param resourceKey 资源键，标识要获取的注册表项
     * @param level       世界级别，用于访问注册表
     * @return 对应资源键的 Holder.Reference 对象
     */
    public static <T> Holder.Reference<T> getHolder(ResourceKey<T> resourceKey, Level level)
    {
        return level.registryAccess()
                .registryOrThrow(resourceKey.registryKey())
                .getHolderOrThrow(resourceKey);
    }
}