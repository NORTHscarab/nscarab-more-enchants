package com.nscarab.more_enchants.scapegoat;

import com.nscarab.more_enchants.NscarabMoreEnchants;
import com.nscarab.more_enchants.mutual_destruction.MutualDestructionDamageSource;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 甩锅附魔核心逻辑
 * 把穿戴者即将受到的一部分伤害转给当前等级生效范围内符合优先级的另一个生物
 */
public final class ScapegoatManager {
    /**
     * 转嫁伤害的递归深度。转嫁伤害期间再次进入 actuallyHurt 时，
     * 会让“甩锅”直接跳过，避免两个穿戴者互相甩锅形成无限递归
     */
    private static final ThreadLocal<Integer> TRANSFER_DEPTH = ThreadLocal.withInitial(() -> 0);

    private ScapegoatManager() {
    }

    /**
     * 在穿戴者结算伤害前拆分一部分伤害，转给当前等级生效范围内符合优先级的目标
     *
     * @param level        服务器世界
     * @param wearer       胸甲穿戴者
     * @param damageSource 原始伤害来源
     * @param damage       即将结算的伤害
     * @return 穿戴者最终需要承受的伤害
     */
    public static float redirectDamage(ServerLevel level, LivingEntity wearer,
                                       DamageSource damageSource, float damage) {
        // 天地同寿的爆炸有单独的归属与死亡消息，不再经过甩锅，避免被转嫁或引发连锁。
        if (damageSource instanceof MutualDestructionDamageSource) {
            return damage;
        }
        if (damage <= 0.0F || TRANSFER_DEPTH.get() > 0
                || damageSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return damage;
        }

        int enchantLevel = getEnchantmentLevel(level, wearer);
        float transferRate = getTransferRate(enchantLevel);
        if (transferRate <= 0.0F) {
            return damage;
        }

        float transferredDamage = damage * transferRate;
        if (transferredDamage <= 0.0F) {
            return damage;
        }

        for (LivingEntity candidate : findCandidates(level, wearer, getTransferRadius(enchantLevel))) {
            int previousDepth = TRANSFER_DEPTH.get();
            TRANSFER_DEPTH.set(previousDepth + 1);
            boolean accepted;
            try {
                accepted = candidate.hurtServer(level, damageSource, transferredDamage);
            } finally {
                TRANSFER_DEPTH.set(previousDepth);
            }

            if (accepted) {
                return damage - transferredDamage;
            }
        }

        // 找不到能承受伤害的目标时，全部自己扛
        return damage;
    }

    private static float getTransferRate(int enchantLevel) {
        if (enchantLevel <= 0) {
            return 0.0F;
        }
        return switch (Math.min(enchantLevel, 3)) {
            case 1 -> 0.20F;
            case 2 -> 0.30F;
            default -> 0.50F;
        };
    }

    private static double getTransferRadius(int enchantLevel) {
        if (enchantLevel <= 0) {
            return 0.0D;
        }
        return switch (Math.min(enchantLevel, 3)) {
            case 1 -> 9.0D;
            case 2 -> 12.0D;
            default -> 18.0D;
        };
    }

    private static int getEnchantmentLevel(ServerLevel level, LivingEntity wearer) {
        ItemStack chestplate = wearer.getItemBySlot(EquipmentSlot.CHEST);
        if (chestplate.isEmpty()) {
            return 0;
        }

        Holder<Enchantment> holder = level.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .get(NscarabMoreEnchants.SCAPEGOAT_ENCHANTMENT_KEY)
                .orElse(null);
        return holder == null ? 0 : EnchantmentHelper.getItemEnchantmentLevel(holder, chestplate);
    }

    /**
     * 选取可接受转嫁的目标。
     * 优先级：敌对生物 > 友好生物与中立生物 > 其他玩家；同一优先级内按距离从近到远。
     * 部分原版敌方类同时实现 NeutralMob（如末影人），这类生物归入中立档
     */
    private static List<LivingEntity> findCandidates(ServerLevel level, LivingEntity wearer, double radius) {
        double radiusSqr = radius * radius;
        AABB area = wearer.getBoundingBox().inflate(radius);
        List<LivingEntity> candidates = new ArrayList<>(level.getEntitiesOfClass(
                LivingEntity.class,
                area,
                candidate -> candidate != wearer
                        && candidate.isAlive()
                        && !candidate.isSpectator()
                        && !candidate.isInvulnerable()
                        && !(candidate instanceof ArmorStand)
                        && candidate.distanceToSqr(wearer) <= radiusSqr
        ));
        candidates.sort(Comparator.comparing(ScapegoatManager::getTargetPriority)
                .thenComparingDouble(candidate -> candidate.distanceToSqr(wearer)));
        return candidates;
    }

    private static TargetPriority getTargetPriority(LivingEntity candidate) {
        if (candidate instanceof Player) {
            return TargetPriority.PLAYER;
        }
        if (candidate instanceof Enemy && !(candidate instanceof NeutralMob)) {
            return TargetPriority.HOSTILE;
        }
        return TargetPriority.FRIENDLY_OR_NEUTRAL;
    }

    /**
     * 目标优先级，按 enum 声明顺序从高到低排列
     */
    private enum TargetPriority {
        HOSTILE,
        FRIENDLY_OR_NEUTRAL,
        PLAYER
    }
}
