package com.nscarab.more_enchants.accessor;

/**
 * 玩家Mixin访问器接口
 * 用于跨Mixin通信，提供黄血状态和受伤冷却的访问方法
 */
public interface PlayerMixinAccessor {
    /**
     * 检查玩家是否处于黄血状态
     */
    boolean refuseToDie$isInYellowHealth();

    /**
     * 设置玩家黄血状态
     */
    void refuseToDie$setInYellowHealth(boolean value);

    /**
     * 获取受伤冷却剩余tick数
     */
    int refuseToDie$getDamageCooldown();

    /**
     * 设置受伤冷却tick数
     */
    void refuseToDie$setDamageCooldown(int value);
}