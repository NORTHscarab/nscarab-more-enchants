package com.nscarab.more_enchants.mutual_destruction.config;

/**
 * 天地同寿附魔的运行时配置。
 * 只影响“天地同寿”召唤的苦力怕爆炸，指令修改后立即生效。
 */
public final class MutualDestructionConfig {

    /**
     * 默认开启破坏方块
     */
    public static final boolean DEFAULT_GRIEFING = true;

    /**
     * 默认不摧毁掉落物
     */
    public static final boolean DEFAULT_DESTROY_ITEMS = false;

    private static boolean griefing = DEFAULT_GRIEFING;
    private static boolean destroyItems = DEFAULT_DESTROY_ITEMS;

    private MutualDestructionConfig() {
    }

    public static boolean isGriefingEnabled() {
        return griefing;
    }

    public static void setGriefingEnabled(boolean enabled) {
        griefing = enabled;
    }

    public static void resetGriefing() {
        griefing = DEFAULT_GRIEFING;
    }

    public static boolean isDestroyItemsEnabled() {
        return destroyItems;
    }

    public static void setDestroyItemsEnabled(boolean enabled) {
        destroyItems = enabled;
    }

    public static void resetDestroyItems() {
        destroyItems = DEFAULT_DESTROY_ITEMS;
    }
}
