package com.nscarab.more_enchants.pressure.handler;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * 压力附魔效果追踪器
 * 负责管理逃跑生物、玩家负面效果、伤害历史和免疫状态等核心数据
 */
public class PressureEffectTracker {
    /**
     * 生物逃跑速度默认值
     */
    public static final double DEFAULT_FLEE_SPEED = 1.1;
    /**
     * 正在逃跑的生物映射表，键为生物UUID，值为逃跑信息
     */
    private static final Map<UUID, FleeInfo> fleeingEntities = new HashMap<>();
    /**
     * 受到负面效果的玩家映射表，键为玩家UUID，值为效果结束时间
     */
    private static final Map<UUID, Long> playerDebuffs = new HashMap<>();
    /**
     * 伤害历史记录映射表，键为目标UUID，值为伤害记录列表
     */
    private static final Map<UUID, java.util.List<DamageRecord>> damageHistory = new HashMap<>();
    /**
     * 免疫状态映射表，键为目标UUID，值为免疫结束时间
     */
    private static final Map<UUID, Long> immuneEntities = new HashMap<>();
    /**
     * 移动速度减益修饰符ID
     */
    private static final Identifier MOVEMENT_SPEED_MODIFIER_ID = Identifier.fromNamespaceAndPath("nscarab-more-enchants", "movement_speed_debuff");
    /**
     * 攻击速度减益修饰符ID
     */
    private static final Identifier ATTACK_SPEED_MODIFIER_ID = Identifier.fromNamespaceAndPath("nscarab-more-enchants", "attack_speed_debuff");
    /**
     * 移动速度减益修饰符，降低20%移动速度
     */
    private static final AttributeModifier MOVEMENT_SPEED_MODIFIER = new AttributeModifier(
            MOVEMENT_SPEED_MODIFIER_ID,
            -0.2,
            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
    );
    /**
     * 攻击速度减益修饰符，降低20%攻击速度
     */
    private static final AttributeModifier ATTACK_SPEED_MODIFIER = new AttributeModifier(
            ATTACK_SPEED_MODIFIER_ID,
            -0.2,
            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
    );
    /**
     * 生物逃跑速度，默认为1.1，可通过/pressure fleespeed指令调整
     */
    private static double fleeSpeed = DEFAULT_FLEE_SPEED;

    /**
     * 设置生物进入逃跑状态
     *
     * @param victim       逃跑的生物
     * @param attackerUuid 攻击者的UUID
     * @param durationMs   逃跑持续时间（毫秒）
     */
    public static void setFleeing(LivingEntity victim, UUID attackerUuid, long durationMs) {
        long endTime = System.currentTimeMillis() + durationMs;
        fleeingEntities.put(victim.getUUID(), new FleeInfo(attackerUuid, endTime));
    }

    /**
     * 检查生物是否正在逃离指定攻击者
     *
     * @param victimUuid   逃跑生物的UUID
     * @param attackerUuid 攻击者的UUID
     * @return 是否正在逃离该攻击者
     */
    public static boolean isFleeingFrom(UUID victimUuid, UUID attackerUuid) {
        FleeInfo info = fleeingEntities.get(victimUuid);
        if (info == null) return false;
        if (System.currentTimeMillis() >= info.endTime) {
            fleeingEntities.remove(victimUuid);
            return false;
        }
        return info.attackerUuid.equals(attackerUuid);
    }

    /**
     * 检查生物是否正在逃跑
     *
     * @param victimUuid 生物的UUID
     * @return 是否正在逃跑
     */
    public static boolean isFleeing(UUID victimUuid) {
        FleeInfo info = fleeingEntities.get(victimUuid);
        if (info == null) return false;
        if (System.currentTimeMillis() >= info.endTime) {
            fleeingEntities.remove(victimUuid);
            return false;
        }
        return true;
    }

    /**
     * 获取正在逃跑生物的攻击者UUID
     *
     * @param victimUuid 逃跑生物的UUID
     * @return 攻击者UUID，如果不存在或已过期则返回null
     */
    public static UUID getFleeingAttacker(UUID victimUuid) {
        FleeInfo info = fleeingEntities.get(victimUuid);
        if (info == null) return null;
        if (System.currentTimeMillis() >= info.endTime) {
            fleeingEntities.remove(victimUuid);
            return null;
        }
        return info.attackerUuid;
    }

    /**
     * 对玩家施加负面效果（减速和减攻速）
     *
     * @param player     目标玩家
     * @param durationMs 效果持续时间（毫秒）
     */
    public static void applyPlayerDebuff(LivingEntity player, long durationMs) {
        long endTime = System.currentTimeMillis() + durationMs;
        playerDebuffs.put(player.getUUID(), endTime);

        AttributeInstance movementSpeed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        AttributeInstance attackSpeed = player.getAttribute(Attributes.ATTACK_SPEED);

        if (movementSpeed != null) {
            if (!movementSpeed.hasModifier(MOVEMENT_SPEED_MODIFIER_ID)) {
                movementSpeed.addPermanentModifier(MOVEMENT_SPEED_MODIFIER);
            }
        }
        if (attackSpeed != null) {
            if (!attackSpeed.hasModifier(ATTACK_SPEED_MODIFIER_ID)) {
                attackSpeed.addPermanentModifier(ATTACK_SPEED_MODIFIER);
            }
        }
    }

    /**
     * 检查玩家负面效果是否已过期，若过期则移除
     *
     * @param player 目标玩家
     */
    public static void checkPlayerDebuffExpiry(LivingEntity player) {
        Long endTime = playerDebuffs.get(player.getUUID());
        if (endTime == null) return;
        if (System.currentTimeMillis() >= endTime) {
            playerDebuffs.remove(player.getUUID());
            removeDebuffModifiers(player);
        }
    }

    /**
     * 移除玩家身上的负面效果属性修饰符
     *
     * @param player 目标玩家
     */
    private static void removeDebuffModifiers(LivingEntity player) {
        AttributeInstance movementSpeed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        AttributeInstance attackSpeed = player.getAttribute(Attributes.ATTACK_SPEED);

        if (movementSpeed != null) {
            movementSpeed.removeModifier(MOVEMENT_SPEED_MODIFIER_ID);
        }
        if (attackSpeed != null) {
            attackSpeed.removeModifier(ATTACK_SPEED_MODIFIER_ID);
        }
    }

    /**
     * 尝试对目标施加额外伤害，会检查免疫状态和伤害累计
     *
     * @param target 目标实体
     * @param damage 本次要施加的额外伤害值
     * @return 是否允许施加额外伤害
     */
    public static boolean tryApplyExtraDamage(LivingEntity target, float damage) {
        UUID targetUuid = target.getUUID();

        Long immuneUntil = immuneEntities.get(targetUuid);
        if (immuneUntil != null) {
            if (System.currentTimeMillis() < immuneUntil) {
                return false;
            } else {
                immuneEntities.remove(targetUuid);
            }
        }

        java.util.List<DamageRecord> records = damageHistory.computeIfAbsent(targetUuid, k -> new java.util.ArrayList<>());
        long now = System.currentTimeMillis();
        records.add(new DamageRecord(now, damage));

        records.removeIf(r -> (now - r.timestamp) > 5000);

        float totalDamage = 0;
        for (DamageRecord r : records) {
            totalDamage += r.damage;
        }

        if (totalDamage >= 6.0f) {
            immuneEntities.put(targetUuid, now + 10000);
            damageHistory.remove(targetUuid);
            return false;
        }

        return true;
    }

    /**
     * 清理所有过期的数据记录
     * 由服务器tick定期调用
     */
    public static void cleanup() {
        long now = System.currentTimeMillis();

        fleeingEntities.entrySet().removeIf(entry -> now >= entry.getValue().endTime);

        playerDebuffs.entrySet().removeIf(entry -> now >= entry.getValue());

        for (Iterator<Map.Entry<UUID, java.util.List<DamageRecord>>> it = damageHistory.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<UUID, java.util.List<DamageRecord>> entry = it.next();
            entry.getValue().removeIf(r -> (now - r.timestamp) > 5000);
            if (entry.getValue().isEmpty()) {
                it.remove();
            }
        }

        immuneEntities.entrySet().removeIf(entry -> now >= entry.getValue());
    }

    /**
     * 获取当前生物逃跑速度
     *
     * @return 逃跑速度值
     */
    public static double getFleeSpeed() {
        return fleeSpeed;
    }

    /**
     * 设置生物逃跑速度
     *
     * @param speed 逃跑速度值
     */
    public static void setFleeSpeed(double speed) {
        fleeSpeed = speed;
    }

    /**
     * 重置生物逃跑速度为默认值
     */
    public static void resetFleeSpeed() {
        fleeSpeed = DEFAULT_FLEE_SPEED;
    }

    /**
     * 逃跑信息内部类
     * 记录攻击者UUID和逃跑结束时间
     */
    private static class FleeInfo {
        final UUID attackerUuid;
        final long endTime;

        FleeInfo(UUID attackerUuid, long endTime) {
            this.attackerUuid = attackerUuid;
            this.endTime = endTime;
        }
    }

    /**
     * 伤害记录内部类
     * 记录伤害发生的时间戳和伤害值
     */
    private static class DamageRecord {
        final long timestamp;
        final float damage;

        DamageRecord(long timestamp, float damage) {
            this.timestamp = timestamp;
            this.damage = damage;
        }
    }
}