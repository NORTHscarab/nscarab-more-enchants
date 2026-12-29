package com.nscarab.more_enchants.mutual_destruction;

import com.nscarab.more_enchants.NscarabMoreEnchants;
import com.nscarab.more_enchants.mutual_destruction.config.MutualDestructionConfig;
import com.nscarab.more_enchants.playing_possum.PlayingPossumEnchantment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * 天地同寿附魔核心逻辑。
 * 穿戴者因另一个生物死亡时，在攻击者周围 3 格内按等级权重选择位置召唤并点燃苦力怕。
 */
public final class MutualDestructionManager {

    private static final int MAX_LEVEL = 3;
    private static final double SPAWN_RADIUS = 3.0D;
    private static final double SPAWN_RADIUS_SQUARED = SPAWN_RADIUS * SPAWN_RADIUS;

    /**
     * 已召唤、但尚未爆炸的苦力怕，值为对应天地同寿的原穿戴者。
     * 使用弱引用键，避免苦力怕在引信结束前被其他原因移除时留下永久记录。
     */
    private static final Map<Creeper, LivingEntity> SUMMONED_CREEPERS = new WeakHashMap<>();

    private MutualDestructionManager() {
    }

    /**
     * 生物或玩家死亡时调用。
     * 只有头盔上仍有天地同寿附魔（睡着了时附魔组件会被暂存并移除）且伤害来源是
     * 另一个 LivingEntity 时才触发，不检查穿戴者与攻击者之间的距离，也不使用冷却。
     *
     * @param victim       死亡实体
     * @param damageSource 致死伤害来源
     */
    public static void onDeath(LivingEntity victim, DamageSource damageSource) {
        if (!(victim.level() instanceof ServerLevel)) {
            return;
        }
        // 天地同寿自己的爆炸不再触发新的天地同寿，避免多名穿戴者引发异常连锁。
        if (damageSource instanceof MutualDestructionDamageSource) {
            return;
        }
        // 通过物品组件等方式绕过 exclusive_set 强制共存时，【诈尸】优先。
        // 诈尸复活会消耗自身的附魔，之后再次死亡时天地同寿仍可正常生效。
        if (victim instanceof Player player && PlayingPossumEnchantment.isEligible(player)) {
            return;
        }

        int enchantmentLevel = getEnchantmentLevel(victim);
        if (enchantmentLevel <= 0) {
            return;
        }

        if (!(damageSource.getEntity() instanceof LivingEntity attacker)) {
            return;
        }
        if (attacker == victim) {
            return;
        }
        if (!(attacker.level() instanceof ServerLevel attackerLevel)) {
            return;
        }

        int effectiveLevel = Math.min(enchantmentLevel, MAX_LEVEL);
        summonCreeper(attackerLevel, attacker, effectiveLevel, victim);
    }

    /**
     * 触发者死亡时读取其头盔上的天地同寿等级。
     * “睡着了”会在睡眠期间移除 ENCHANTMENTS 组件，因此这里自然返回 0，不会触发。
     */
    private static int getEnchantmentLevel(LivingEntity wearer) {
        ItemStack helmet = wearer.getItemBySlot(EquipmentSlot.HEAD);
        if (helmet.isEmpty()) {
            return 0;
        }

        Holder<Enchantment> holder = wearer.level().registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .get(NscarabMoreEnchants.MUTUAL_DESTRUCTION_ENCHANTMENT_KEY)
                .orElse(null);
        return holder == null ? 0 : EnchantmentHelper.getItemEnchantmentLevel(holder, helmet);
    }

    private static void summonCreeper(ServerLevel level, LivingEntity attacker, int enchantmentLevel,
                                      LivingEntity triggerer) {
        // 目标位置在攻击者周围，而不是受害者周围，也没有受害者与攻击者的距离判定。
        Vec3 spawnPosition = chooseSpawnPosition(level, attacker, enchantmentLevel);
        Creeper creeper = EntityType.CREEPER.create(level, EntitySpawnReason.TRIGGERED);
        if (creeper == null) {
            NscarabMoreEnchants.LOGGER.error("Failed to summon a creeper for Mutual Destruction");
            return;
        }

        creeper.snapTo(spawnPosition.x, spawnPosition.y, spawnPosition.z, 0.0F, 0.0F);

        // 等级三的苦力怕在爆炸时会自行把半径乘二，所以这里传入 2，让其最终半径为 4。
        int explosionRadius = switch (enchantmentLevel) {
            case 1 -> 2;
            case 2 -> 3;
            default -> 2;
        };
        int fuseTicks = switch (enchantmentLevel) {
            case 1 -> 15;
            case 2 -> 8;
            default -> 5;
        };
        boolean powered = enchantmentLevel >= 3;
        ((MutualDestructionCreeper) creeper)
                .nscarab$configureMutualDestruction(fuseTicks, explosionRadius, powered);

        SUMMONED_CREEPERS.put(creeper, triggerer);
        if (level.addFreshEntity(creeper)) {
            creeper.ignite();
        } else {
            SUMMONED_CREEPERS.remove(creeper);
            NscarabMoreEnchants.LOGGER.warn("Failed to add the Mutual Destruction creeper to the level");
        }
    }

    /**
     * 按附魔等级为候选位置加权并抽取一个位置。
     * 优先使用脚下有可站立方块且身上没有碰撞的候选；找不到时退回到只检查不卡墙，
     * 仍找不到时在攻击者原地召唤，保证必然触发。
     */
    private static Vec3 chooseSpawnPosition(ServerLevel level, LivingEntity attacker, int enchantmentLevel) {
        List<SpawnCandidate> candidates = collectCandidates(level, attacker, enchantmentLevel, true);
        if (candidates.isEmpty()) {
            candidates = collectCandidates(level, attacker, enchantmentLevel, false);
        }
        if (candidates.isEmpty()) {
            return attacker.position();
        }

        double totalWeight = 0.0D;
        for (SpawnCandidate candidate : candidates) {
            totalWeight += candidate.weight();
        }

        double roll = level.getRandom().nextDouble() * totalWeight;
        for (SpawnCandidate candidate : candidates) {
            roll -= candidate.weight();
            if (roll <= 0.0D) {
                return candidate.position();
            }
        }
        return candidates.getLast().position();
    }

    private static List<SpawnCandidate> collectCandidates(ServerLevel level, LivingEntity attacker,
                                                          int enchantmentLevel, boolean requireSupport) {
        BlockPos center = attacker.blockPosition();
        Vec3 origin = attacker.position();
        List<SpawnCandidate> candidates = new ArrayList<>();

        for (BlockPos pos : BlockPos.betweenClosed(
                center.offset(-3, -3, -3),
                center.offset(3, 3, 3)
        )) {
            // 苦力怕高 1.7 格，至少脚下和头顶一格都要处于世界高度内。
            if (!level.isInWorldBounds(pos) || !level.isInWorldBounds(pos.above())) {
                continue;
            }

            Vec3 position = Vec3.atBottomCenterOf(pos);
            double distanceSquared = position.distanceToSqr(origin);
            if (distanceSquared > SPAWN_RADIUS_SQUARED) {
                continue;
            }

            if (requireSupport) {
                BlockPos supportPos = pos.below();
                if (!level.getBlockState(supportPos).isFaceSturdy(level, supportPos, Direction.UP)) {
                    continue;
                }
            }

            AABB boundingBox = EntityType.CREEPER.getDimensions().makeBoundingBox(position);
            if (!level.noCollision(boundingBox)) {
                continue;
            }

            double distance = Math.sqrt(distanceSquared);
            candidates.add(new SpawnCandidate(position, getDistanceWeight(enchantmentLevel, distance)));
        }

        return candidates;
    }

    /**
     * 等级 I 对每个候选位置等权；等级 II、III 分别按 1/(d+0.5) 和 1/(d+0.5)^2 加权，
     * 使等级越高越倾向于紧贴攻击者生成。
     */
    private static double getDistanceWeight(int enchantmentLevel, double distance) {
        return switch (enchantmentLevel) {
            case 1 -> 1.0D;
            case 2 -> 1.0D / (distance + 0.5D);
            default -> {
                double adjustedDistance = distance + 0.5D;
                yield 1.0D / (adjustedDistance * adjustedDistance);
            }
        };
    }

    /**
     * 在天地同寿苦力怕真正爆炸前，用自定义伤害来源替换原版爆炸调用。
     *
     * @return true 表示这是天地同寿召唤的苦力怕，且已经按当前配置完成爆炸
     */
    public static boolean explodeSummonedCreeper(ServerLevel level, Creeper creeper, double x, double y, double z,
                                                 float radius) {
        LivingEntity triggerer = SUMMONED_CREEPERS.remove(creeper);
        if (triggerer == null) {
            return false;
        }

        Level.ExplosionInteraction interaction = MutualDestructionConfig.isGriefingEnabled()
                ? Level.ExplosionInteraction.MOB
                : Level.ExplosionInteraction.NONE;

        Holder<DamageType> explosionType = level.damageSources().explosion(creeper, creeper).typeHolder();
        DamageSource damageSource = new MutualDestructionDamageSource(explosionType, creeper, triggerer);
        level.explode(creeper, damageSource, null, x, y, z, radius, false, interaction);
        return true;
    }

    /**
     * 苦力怕炸死非玩家生物时，向全服广播带原穿戴者信息的自定义死亡消息。
     * 玩家死亡由 ServerPlayer.die 使用同一个 DamageSource 的原版广播路径处理，避免重复。
     */
    public static void broadcastNonPlayerDeathMessage(LivingEntity victim, DamageSource damageSource) {
        if (victim instanceof ServerPlayer
                || !(damageSource instanceof MutualDestructionDamageSource source)
                || !(victim.level() instanceof ServerLevel level)
                || !level.getGameRules().get(GameRules.SHOW_DEATH_MESSAGES)) {
            return;
        }

        Component message = source.getLocalizedDeathMessage(victim);
        level.getServer().getPlayerList().broadcastSystemMessage(message, false);
    }

    private record SpawnCandidate(Vec3 position, double weight) {
    }
}
