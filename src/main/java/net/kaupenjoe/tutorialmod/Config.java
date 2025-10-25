package net.kaupenjoe.tutorialmod;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

import static com.mojang.text2speech.Narrator.LOGGER;

@EventBusSubscriber(modid = Tutorialmod.MOD_ID)
public class Config {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    // ===========================
    // 常规配置
    // ===========================
    private static final ModConfigSpec.BooleanValue LOG_DIRT_BLOCK = BUILDER
            .comment("Whether to log the dirt block on common setup")
            .define("logDirtBlock", true);

    private static final ModConfigSpec.IntValue MAGIC_NUMBER = BUILDER
            .comment("A magic number")
            .defineInRange("magicNumber", 42, Integer.MIN_VALUE, Integer.MAX_VALUE);

    public static final ModConfigSpec.ConfigValue<String> MAGIC_NUMBER_INTRODUCTION = BUILDER
            .comment("What you want the introduction message to be for the magic number")
            .define("magicNumberIntroduction", "The magic number is... ");

    // ===========================
    // 物品列表配置
    // ===========================
    private static final ModConfigSpec.ConfigValue<List<? extends String>> ITEM_STRINGS = BUILDER
            .comment("A list of items to log on common setup.")
            .defineListAllowEmpty("items", List.of("minecraft:iron_ingot"), Config::validateItemName);

    // ===========================
    // 工具提示颜色配置
    // ===========================
    private static final ModConfigSpec.IntValue TOOLTIP_BORDER_START = BUILDER
            .defineInRange("tooltipBorderStart", 42, Integer.MIN_VALUE, Integer.MAX_VALUE);

    private static final ModConfigSpec.IntValue TOOLTIP_BORDER_END = BUILDER
            .defineInRange("tooltipBorderEnd", 42, Integer.MIN_VALUE, Integer.MAX_VALUE);

    private static final ModConfigSpec.IntValue TOOLTIP_BACKGROUND_START = BUILDER
            .comment("ARGB十进制整数")
            .defineInRange("tooltipBackgroundStart", 42, Integer.MIN_VALUE, Integer.MAX_VALUE);

    private static final ModConfigSpec.IntValue TOOLTIP_BACKGROUND_END = BUILDER
            .defineInRange("tooltipBackgroundEnd", 42, Integer.MIN_VALUE, Integer.MAX_VALUE);
    private static final ModConfigSpec.IntValue  LINE_COLOR= BUILDER
            .defineInRange("lineCOLOR", 42, Integer.MIN_VALUE, Integer.MAX_VALUE);
    private static final ModConfigSpec.IntValue LINE_COLOR_TOP = BUILDER
            .defineInRange("linecolortop", 42, Integer.MIN_VALUE, Integer.MAX_VALUE);

    // ===========================
    // 堆叠配置
    // ===========================
    private static final ModConfigSpec.IntValue DEFAULT_STACK_SIZE = BUILDER
            .comment("The new default stack size for items. Vanilla default stack size is 64. Default is 1000.")
            .defineInRange("defaultStackSize", 1000, 1, Tutorialmod.ABSOLUTE_MAXIMUM_STACK_SIZE);

    private static final ModConfigSpec.BooleanValue RESPECT_SMALL_STACK_SIZES = BUILDER
            .comment("Whether items with small stack sizes (ex: ender pearls) have a new stack size proportional to the new default stack size value. Setting this value to false will cause all items to have the same stack size. Default is true.")
            .define("respectSmallStackSizes", true);

    private static final ModConfigSpec.IntValue MINIMUM_DEFAULT_STACK_SIZE_THRESHOLD = BUILDER
            .comment("The minimum default stack size for any stack size adjustment to occur (ex: if this is set to 17 then ender pearls will keep their usual maximum stack size of 16).")
            .defineInRange("minimumDefaultStackSizeThreshold", 1, 0, Integer.MAX_VALUE);


    // ===========================
    // 配置规范
    // ===========================
    static final ModConfigSpec SPEC = BUILDER.build();

    // ===========================
    // 静态字段
    // ===========================
    public static boolean logDirtBlock;
    public static int magicNumber;
    public static String magicNumberIntroduction;
    public static Set<Item> items;

    public static int tooltipBorderStart;
    public static int tooltipBorderEnd;
    public static int tooltipBackgroundStart;
    public static int tooltipBackgroundEnd;

    public static int defaultStackSize;
    public static boolean respectSmallStackSizes;
    public static int minimumDefaultStackSizeThreshold;
    public static int linecolor;
    public static int linecolortop;

    // ===========================
    // 验证物品名
    // ===========================
    private static boolean validateItemName(final Object obj) {
        return obj instanceof String itemName && BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(itemName));
    }

    // ===========================
    // 事件监听：加载配置
    // ===========================
    @SubscribeEvent
    static void onLoad(final ModConfigEvent event) {
        // 堆叠相关
        defaultStackSize = DEFAULT_STACK_SIZE.get();
        respectSmallStackSizes = RESPECT_SMALL_STACK_SIZES.get();
        minimumDefaultStackSizeThreshold = MINIMUM_DEFAULT_STACK_SIZE_THRESHOLD.get();

        // 常规配置
        logDirtBlock = LOG_DIRT_BLOCK.get();
        magicNumber = MAGIC_NUMBER.get();
        magicNumberIntroduction = MAGIC_NUMBER_INTRODUCTION.get();

        // 物品列表
        items = ITEM_STRINGS.get().stream()
                .map(itemName -> BuiltInRegistries.ITEM.get(ResourceLocation.parse(itemName)))
                .collect(Collectors.toSet());

        // 工具提示颜色
        tooltipBorderStart = parseColorFromConfig(String.valueOf(TOOLTIP_BORDER_START.get()), 0);
        tooltipBorderEnd = parseColorFromConfig(String.valueOf(TOOLTIP_BORDER_END.get()), 0);
        tooltipBackgroundStart = parseColorFromConfig(String.valueOf(TOOLTIP_BACKGROUND_START.get()), 0);
        tooltipBackgroundEnd = parseColorFromConfig(String.valueOf(TOOLTIP_BACKGROUND_END.get()), 0);
        linecolor=parseColorFromConfig(String.valueOf(LINE_COLOR.get()), 0);
        linecolortop=parseColorFromConfig(String.valueOf(LINE_COLOR_TOP.get()), 0);
        ConfigDebugger.log(event, LOGGER);

    }


    // ===========================
    // 解析颜色
    // ===========================
    public static int parseColorFromConfig(String configValue, int defaultValue) {
        if (configValue == null || configValue.trim().isEmpty()) {
            return defaultValue;
        }
        String value = configValue.trim();
        try {
            if (value.startsWith("0x") || value.startsWith("0X")) {
                return (int) Long.parseLong(value.substring(2), 16);
            } else if (value.startsWith("#")) {
                return (int) Long.parseLong(value.substring(1), 16);
            } else {
                return Integer.parseInt(value);
            }
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
