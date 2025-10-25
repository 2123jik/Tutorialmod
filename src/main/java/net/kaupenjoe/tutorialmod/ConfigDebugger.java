package net.kaupenjoe.tutorialmod;

import com.electronwill.nightconfig.core.CommentedConfig;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import org.slf4j.Logger;

import java.util.*;

/**
 * 通用配置调试工具：
 * - 自动递归打印配置项与注释（如果有）
 * - 检测并输出配置变动（旧值 → 新值）
 * - 无需硬编码任何配置项
 *
 * 使用示例：
 * <pre>
 * @SubscribeEvent
 * static void onLoad(ModConfigEvent event) {
 *     ConfigDebugger.log(event, LOGGER);
 * }
 * </pre>
 */
public class ConfigDebugger {
    // 缓存上一次加载的配置数据，用于变化检测
    private static final Map<String, CommentedConfig> lastSnapshots = new HashMap<>();

    /**
     * 在配置加载/重载事件中调用。
     *
     * @param event  ModConfigEvent
     * @param logger Logger实例（例如你的MOD的LOGGER）
     */
    public static void log(ModConfigEvent event, Logger logger) {
        ModConfig modConfig = event.getConfig();
        String fileName = modConfig.getFileName();
        CommentedConfig newConfig = modConfig.getLoadedConfig().config();

        logger.info("=== 🔄 Reloading config: {} ===", fileName);

        // 打印全部配置项（带注释）
        printConfigRecursive(newConfig, "", logger);

        // 如果有旧配置，打印变化
        CommentedConfig oldSnapshot = lastSnapshots.get(fileName);
        if (oldSnapshot != null) {
            logger.info("=== 🧾 Config changes since last reload ===");
            int diffCount = logConfigChanges(oldSnapshot, newConfig, "", logger);
            if (diffCount == 0) {
                logger.info("  (No changes detected)");
            }
        }

        // 更新快照
        lastSnapshots.put(fileName, CommentedConfig.copy(newConfig));

        logger.info("✅ Config [{}] reloaded successfully.\n", fileName);
    }

    /** 递归打印配置内容与注释 */
    private static void printConfigRecursive(CommentedConfig config, String indent, Logger logger) {
        for (String key : config.valueMap().keySet()) {
            Object value = config.get(key);
            String comment = config.getComment(Collections.singletonList(key));

            if (value instanceof CommentedConfig nested) {
                logger.info("{}[{}]{}", indent, key, comment != null ? "  # " + comment : "");
                printConfigRecursive(nested, indent + "  ", logger);
            } else {
                logger.info("{}{} = {}{}", indent, key, value,
                        comment != null ? "  # " + comment.replace("\n", " ") : "");
            }
        }
    }

    /** 对比两份配置，输出变化（返回变化数） */
    private static int logConfigChanges(CommentedConfig oldCfg, CommentedConfig newCfg, String indent, Logger logger) {
        int diffCount = 0;

        for (String key : newCfg.valueMap().keySet()) {
            Object newVal = newCfg.get(key);
            Object oldVal = oldCfg.get(key);

            if (newVal instanceof CommentedConfig nestedNew && oldVal instanceof CommentedConfig nestedOld) {
                diffCount += logConfigChanges(nestedOld, nestedNew, indent + "  ", logger);
            } else if (!Objects.equals(oldVal, newVal)) {
                logger.info("{}{} changed: {} → {}", indent, key, oldVal, newVal);
                diffCount++;
            }
        }
        return diffCount;
    }
}
