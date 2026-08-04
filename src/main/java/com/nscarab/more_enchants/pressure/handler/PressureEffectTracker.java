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

public class PressureEffectTracker {
    private static final Map<UUID, FleeInfo> fleeingEntities = new HashMap<>();
    private static final Map<UUID, Long> playerDebuffs = new HashMap<>();
    private static final Map<UUID, java.util.List<DamageRecord>> damageHistory = new HashMap<>();
    private static final Map<UUID, Long> immuneEntities = new HashMap<>();

    private static final Identifier MOVEMENT_SPEED_MODIFIER_ID = Identifier.fromNamespaceAndPath("nscarab-more-enchants", "movement_speed_debuff");
    private static final Identifier ATTACK_SPEED_MODIFIER_ID = Identifier.fromNamespaceAndPath("nscarab-more-enchants", "attack_speed_debuff");

    private static final AttributeModifier MOVEMENT_SPEED_MODIFIER = new AttributeModifier(
            MOVEMENT_SPEED_MODIFIER_ID,
            -0.2,
            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
    );

    private static final AttributeModifier ATTACK_SPEED_MODIFIER = new AttributeModifier(
            ATTACK_SPEED_MODIFIER_ID,
            -0.2,
            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
    );

    public static void setFleeing(LivingEntity victim, UUID attackerUuid, long durationMs) {
        long endTime = System.currentTimeMillis() + durationMs;
        fleeingEntities.put(victim.getUUID(), new FleeInfo(attackerUuid, endTime));
    }

    public static boolean isFleeingFrom(UUID victimUuid, UUID attackerUuid) {
        FleeInfo info = fleeingEntities.get(victimUuid);
        if (info == null) return false;
        if (System.currentTimeMillis() >= info.endTime) {
            fleeingEntities.remove(victimUuid);
            return false;
        }
        return info.attackerUuid.equals(attackerUuid);
    }

    public static boolean isFleeing(UUID victimUuid) {
        FleeInfo info = fleeingEntities.get(victimUuid);
        if (info == null) return false;
        if (System.currentTimeMillis() >= info.endTime) {
            fleeingEntities.remove(victimUuid);
            return false;
        }
        return true;
    }

    public static UUID getFleeingAttacker(UUID victimUuid) {
        FleeInfo info = fleeingEntities.get(victimUuid);
        if (info == null) return null;
        if (System.currentTimeMillis() >= info.endTime) {
            fleeingEntities.remove(victimUuid);
            return null;
        }
        return info.attackerUuid;
    }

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

    public static void checkPlayerDebuffExpiry(LivingEntity player) {
        Long endTime = playerDebuffs.get(player.getUUID());
        if (endTime == null) return;
        if (System.currentTimeMillis() >= endTime) {
            playerDebuffs.remove(player.getUUID());
            removeDebuffModifiers(player);
        }
    }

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

    private static class FleeInfo {
        final UUID attackerUuid;
        final long endTime;

        FleeInfo(UUID attackerUuid, long endTime) {
            this.attackerUuid = attackerUuid;
            this.endTime = endTime;
        }
    }

    private static class DamageRecord {
        final long timestamp;
        final float damage;

        DamageRecord(long timestamp, float damage) {
            this.timestamp = timestamp;
            this.damage = damage;
        }
    }
}