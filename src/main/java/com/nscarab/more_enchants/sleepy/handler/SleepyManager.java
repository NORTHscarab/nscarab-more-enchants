package com.nscarab.more_enchants.sleepy.handler;

import com.nscarab.more_enchants.NscarabMoreEnchants;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 睡着了附魔核心逻辑
 * 负责追踪玩家的未受伤时间，在盔甲入睡时暂存附魔与属性修饰符，
 * 以及处理受击唤醒。
 */
public final class SleepyManager {

    /**
     * 会被检查的四件盔甲槽位
     */
    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD,
            EquipmentSlot.CHEST,
            EquipmentSlot.LEGS,
            EquipmentSlot.FEET
    };

    /**
     * 存放在物品自定义数据中的键
     */
    private static final String CUSTOM_DATA_KEY = NscarabMoreEnchants.MOD_ID + ":sleepy";
    private static final String TAG_LEVEL = "Level";
    private static final String TAG_LAST_HIT_TIME = "LastHitTime";
    private static final String TAG_ENCHANTMENTS = "Enchantments";
    private static final String TAG_ATTRIBUTE_MODIFIERS = "AttributeModifiers";

    /**
     * 入睡前需要保持无伤的tick数
     */
    private static final int TICKS_UNTIL_SLEEP_LEVEL_1 = 120 * 20;
    private static final int TICKS_UNTIL_SLEEP_LEVEL_2 = 60 * 20;
    /**
     * 入睡后两次受击之间的唤醒窗口tick数
     */
    private static final int WAKE_WINDOW_LEVEL_1 = 30 * 20;
    private static final int WAKE_WINDOW_LEVEL_2 = 15 * 20;

    /**
     * 每名玩家每个盔甲槽位在未受伤状态下累计的tick数
     */
    private static final Map<UUID, int[]> AWAKE_TICKS = new HashMap<>();

    private SleepyManager() {
    }

    /**
     * 每服务器tick处理所有在线玩家的盔甲睡眠状态
     *
     * @param server 服务器实例
     */
    public static void tick(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            tickPlayer(player);
        }
    }

    /**
     * 处理单个玩家的盔甲：
     * 统计每件盔甲的无伤时间并使其入睡
     *
     * @param player 玩家
     */
    private static void tickPlayer(ServerPlayer player) {
        if (!player.isAlive()) {
            return;
        }

        ServerLevel level = player.level();
        Holder<Enchantment> sleepyEnchantment = getSleepyEnchantment(level);
        int[] awakeTicks = AWAKE_TICKS.computeIfAbsent(player.getUUID(), uuid -> new int[ARMOR_SLOTS.length]);
        boolean fellAsleep = false;

        for (int i = 0; i < ARMOR_SLOTS.length; i++) {
            ItemStack stack = player.getItemBySlot(ARMOR_SLOTS[i]);
            if (stack.isEmpty()) {
                awakeTicks[i] = 0;
                continue;
            }

            CompoundTag sleepData = getSleepData(stack);
            if (sleepData != null) {
                awakeTicks[i] = 0;
                continue;
            }

            if (sleepyEnchantment == null) {
                awakeTicks[i] = 0;
                continue;
            }

            int enchantLevel = EnchantmentHelper.getItemEnchantmentLevel(sleepyEnchantment, stack);
            if (enchantLevel <= 0) {
                awakeTicks[i] = 0;
                continue;
            }

            awakeTicks[i]++;
            if (awakeTicks[i] >= getTicksUntilSleep(enchantLevel)) {
                if (fallAsleep(stack, enchantLevel, level)) {
                    awakeTicks[i] = 0;
                    fellAsleep = true;
                }
            }
        }

        if (fellAsleep) {
            player.displayClientMessage(
                    Component.translatable("message.nscarab-more-enchants.sleepy.sleep"), true);
        }
    }

    /**
     * 玩家成功受到伤害后调用：
     * 未入睡的盔甲重置无伤计时；已入睡的盔甲在唤醒窗口内第二次受击时醒来，
     * 超过窗口则把这次受击当成新的第一次受击
     *
     * @param player 受伤的玩家
     * @param level  玩家所在服务器世界
     */
    public static void onPlayerHurt(Player player, ServerLevel level) {
        int[] awakeTicks = AWAKE_TICKS.computeIfAbsent(player.getUUID(), uuid -> new int[ARMOR_SLOTS.length]);
        boolean wokeUp = false;
        boolean stirred = false;
        long gameTime = level.getGameTime();

        for (int i = 0; i < ARMOR_SLOTS.length; i++) {
            ItemStack stack = player.getItemBySlot(ARMOR_SLOTS[i]);
            if (stack.isEmpty()) {
                awakeTicks[i] = 0;
                continue;
            }

            CompoundTag sleepData = getSleepData(stack);
            if (sleepData == null) {
                // 醒着的盔甲只要穿戴者受伤，就重新计算无伤时间
                awakeTicks[i] = 0;
                continue;
            }

            int enchantLevel = sleepData.getIntOr(TAG_LEVEL, 1);
            long lastHitTime = sleepData.getLongOr(TAG_LAST_HIT_TIME, Long.MIN_VALUE);
            boolean withinWakeWindow = sleepData.contains(TAG_LAST_HIT_TIME)
                    && gameTime >= lastHitTime
                    && gameTime - lastHitTime <= getWakeWindow(enchantLevel);

            if (withinWakeWindow) {
                wakeUp(stack, level);
                awakeTicks[i] = 0;
                wokeUp = true;
            } else {
                sleepData.putLong(TAG_LAST_HIT_TIME, gameTime);
                setSleepData(stack, sleepData);
                stirred = true;
            }
        }

        if (wokeUp) {
            player.displayClientMessage(
                    Component.translatable("message.nscarab-more-enchants.sleepy.wake"), true);
        } else if (stirred) {
            player.displayClientMessage(
                    Component.translatable("message.nscarab-more-enchants.sleepy.hit"), true);
        }
    }

    /**
     * 让一件盔甲睡着：
     * 把附魔与属性修饰符（护甲值、韧性等）编码后暂存到自定义数据，
     * 然后从物品上移除，使其在睡眠期间不产生任何效果
     *
     * @param stack        盔甲物品
     * @param enchantLevel 睡着了附魔等级
     * @param level        服务器世界
     * @return 是否成功入睡
     */
    private static boolean fallAsleep(ItemStack stack, int enchantLevel, ServerLevel level) {
        ItemEnchantments enchantments = stack.getEnchantments();
        ItemAttributeModifiers attributeModifiers = stack.get(DataComponents.ATTRIBUTE_MODIFIERS);

        RegistryOps<Tag> ops = RegistryOps.create(NbtOps.INSTANCE, level.registryAccess());
        var enchantmentsResult = ItemEnchantments.CODEC.encodeStart(ops, enchantments).result();
        if (enchantmentsResult.isEmpty()) {
            NscarabMoreEnchants.LOGGER.error("Failed to save enchantments for a sleeping armor");
            return false;
        }

        CompoundTag sleepData = new CompoundTag();
        sleepData.putInt(TAG_LEVEL, enchantLevel);
        sleepData.put(TAG_ENCHANTMENTS, enchantmentsResult.get());

        if (attributeModifiers != null) {
            var attributeResult = ItemAttributeModifiers.CODEC.encodeStart(ops, attributeModifiers).result();
            if (attributeResult.isEmpty()) {
                NscarabMoreEnchants.LOGGER.error("Failed to save attribute modifiers for a sleeping armor");
                return false;
            }
            sleepData.put(TAG_ATTRIBUTE_MODIFIERS, attributeResult.get());
        }

        setSleepData(stack, sleepData);
        stack.remove(DataComponents.ENCHANTMENTS);
        if (attributeModifiers != null) {
            stack.remove(DataComponents.ATTRIBUTE_MODIFIERS);
        }
        return true;
    }

    /**
     * 唤醒一件睡着的盔甲，恢复附魔与属性修饰符
     *
     * @param stack 盔甲物品
     * @param level 服务器世界
     */
    private static void wakeUp(ItemStack stack, ServerLevel level) {
        CompoundTag sleepData = getSleepData(stack);
        if (sleepData == null) {
            return;
        }

        RegistryOps<Tag> ops = RegistryOps.create(NbtOps.INSTANCE, level.registryAccess());

        ItemEnchantments restoredEnchantments = null;
        Tag enchantmentsTag = sleepData.get(TAG_ENCHANTMENTS);
        if (enchantmentsTag != null) {
            var result = ItemEnchantments.CODEC.parse(ops, enchantmentsTag).result();
            if (result.isEmpty()) {
                NscarabMoreEnchants.LOGGER.error("Failed to restore enchantments for a sleeping armor");
                return;
            }
            restoredEnchantments = result.get();
        }

        ItemAttributeModifiers restoredAttributes = null;
        Tag attributesTag = sleepData.get(TAG_ATTRIBUTE_MODIFIERS);
        if (attributesTag != null) {
            var result = ItemAttributeModifiers.CODEC.parse(ops, attributesTag).result();
            if (result.isEmpty()) {
                NscarabMoreEnchants.LOGGER.error("Failed to restore attribute modifiers for a sleeping armor");
                return;
            }
            restoredAttributes = result.get();
        }

        if (restoredEnchantments != null && !restoredEnchantments.isEmpty()) {
            stack.set(DataComponents.ENCHANTMENTS, restoredEnchantments);
        }
        if (restoredAttributes != null) {
            stack.set(DataComponents.ATTRIBUTE_MODIFIERS, restoredAttributes);
        }
        clearSleepData(stack);
    }

    /**
     * 根据附魔等级获取入睡前需要的无伤tick数
     */
    private static int getTicksUntilSleep(int enchantLevel) {
        return enchantLevel >= 2 ? TICKS_UNTIL_SLEEP_LEVEL_2 : TICKS_UNTIL_SLEEP_LEVEL_1;
    }

    /**
     * 根据附魔等级获取两次受击之间的唤醒窗口tick数
     */
    private static int getWakeWindow(int enchantLevel) {
        return enchantLevel >= 2 ? WAKE_WINDOW_LEVEL_2 : WAKE_WINDOW_LEVEL_1;
    }

    /**
     * 获取当前世界注册表中的睡着了附魔
     */
    private static Holder<Enchantment> getSleepyEnchantment(ServerLevel level) {
        Registry<Enchantment> registry = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        return registry.get(NscarabMoreEnchants.SLEEPY_ENCHANTMENT_KEY).orElse(null);
    }

    /**
     * 读取物品上的睡眠数据，未睡着时返回null
     */
    private static CompoundTag getSleepData(ItemStack stack) {
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData == null) {
            return null;
        }
        CompoundTag root = customData.copyTag();
        return root.getCompound(CUSTOM_DATA_KEY).map(CompoundTag::copy).orElse(null);
    }

    /**
     * 写入物品上的睡眠数据，保留原有的其他自定义数据
     */
    private static void setSleepData(ItemStack stack, CompoundTag sleepData) {
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        CompoundTag root = customData != null ? customData.copyTag() : new CompoundTag();
        root.put(CUSTOM_DATA_KEY, sleepData.copy());
        CustomData.set(DataComponents.CUSTOM_DATA, stack, root);
    }

    /**
     * 清除物品上的睡眠数据
     */
    private static void clearSleepData(ItemStack stack) {
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData == null) {
            return;
        }
        CompoundTag root = customData.copyTag();
        root.remove(CUSTOM_DATA_KEY);
        if (root.isEmpty()) {
            stack.remove(DataComponents.CUSTOM_DATA);
        } else {
            CustomData.set(DataComponents.CUSTOM_DATA, stack, root);
        }
    }
}
