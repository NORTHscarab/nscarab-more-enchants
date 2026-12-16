package com.nscarab.more_enchants.playing_possum;

import com.nscarab.more_enchants.NscarabMoreEnchants;
import com.nscarab.more_enchants.mixin.LivingEntityLootAccessor;
import com.nscarab.more_enchants.mixin.ServerGamePacketListenerAccessor;
import com.nscarab.more_enchants.playing_possum.network.PlayingPossumPayloads;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.gamerules.GameRules;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 诈尸附魔服务端逻辑
 * 死亡时暂缓掉落，等待玩家在死亡界面的选择：
 * 选择【诈尸】则原地以1点生命复活并消耗附魔，否则在重生或退出时补做原版的死亡掉落
 */
public final class PlayingPossumManager {

    /**
     * 已暂缓死亡掉落的玩家，键为玩家UUID
     */
    private static final Map<UUID, DeferredDrop> DEFERRED_DROPS = new HashMap<>();

    /**
     * 正在补做死亡掉落时置为true，防止 dropAllDeathLoot 被再次拦截
     */
    private static boolean applyingDeferredDrops = false;

    private PlayingPossumManager() {
    }

    /**
     * 处于死亡状态且仍可诈尸的玩家应保留实体，
     * 否则原版会在死亡动画结束后移除实体，导致之后无法原地复活。
     * 客户端 LocalPlayer 也要保留，否则客户端实体会在死亡界面上被移除，
     * 诈尸后血量和界面都恢复了，本地玩家却已经不再参与移动等 tick。
     *
     * @param player 玩家
     * @return 是否保留死亡实体
     */
    public static boolean shouldKeepDeadEntity(Player player) {
        return player.isDeadOrDying() && PlayingPossumEnchantment.isEligible(player);
    }

    /**
     * 玩家死亡且满足诈尸条件时，暂缓本次死亡掉落
     *
     * @param player       死亡玩家
     * @param level        玩家所在服务器世界
     * @param damageSource 致命伤害来源
     * @return 是否已经暂缓掉落
     */
    public static boolean interceptDeathDrops(ServerPlayer player, ServerLevel level, DamageSource damageSource) {
        if (applyingDeferredDrops) {
            return false;
        }
        if (level.getGameRules().get(GameRules.KEEP_INVENTORY)) {
            return false;
        }
        if (player.isSpectator() || !PlayingPossumEnchantment.isEligible(player)) {
            return false;
        }
        if (DEFERRED_DROPS.containsKey(player.getUUID())) {
            return false;
        }

        DEFERRED_DROPS.put(player.getUUID(), new DeferredDrop(level, damageSource));
        return true;
    }

    /**
     * 补做被暂缓的死亡掉落。
     * 在正常选择【重生】或退出游戏时调用，保证不选【诈尸】时行为与原版一致
     *
     * @param player 玩家
     */
    public static void applyDeferredDrops(ServerPlayer player) {
        if (applyingDeferredDrops) {
            return;
        }

        DeferredDrop deferredDrop = DEFERRED_DROPS.remove(player.getUUID());
        if (deferredDrop == null) {
            return;
        }
        if (player.getHealth() > 0.0F) {
            return;
        }

        applyingDeferredDrops = true;
        try {
            ((LivingEntityLootAccessor) (Object) player)
                    .nscarab$dropAllDeathLoot(deferredDrop.level(), deferredDrop.damageSource());
        } finally {
            applyingDeferredDrops = false;
        }
    }

    /**
     * 服务器关闭前补做所有暂缓的死亡掉落
     *
     * @param server 服务器实例
     */
    public static void flushDeferredDrops(MinecraftServer server) {
        if (applyingDeferredDrops || DEFERRED_DROPS.isEmpty()) {
            return;
        }

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            applyDeferredDrops(player);
        }
    }

    /**
     * 处理客户端在死亡界面选择【诈尸】的请求
     * 校验通过后移除头盔上的诈尸附魔，原地以1点生命复活并保留物品
     *
     * @param player 请求诈尸的玩家
     */
    public static void tryRevive(ServerPlayer player) {
        if (!player.isDeadOrDying()) {
            return;
        }
        if (!PlayingPossumEnchantment.isEligible(player)) {
            return;
        }

        ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
        ItemEnchantments enchantments = helmet.getEnchantments();
        ItemEnchantments.Mutable mutable = new ItemEnchantments.Mutable(enchantments);
        mutable.removeIf(enchantment -> enchantment.is(NscarabMoreEnchants.PLAYING_POSSUM_ENCHANTMENT_KEY));
        ItemEnchantments updated = mutable.toImmutable();
        // 即使是空附魔，也必须保留 ENCHANTMENTS 组件。原版 EnchantmentHelper.updateEnchantments()
        // 在组件缺失时会直接返回，导致这个物品无法再用 /enchant、附魔台等方式重新附魔。
        helmet.set(DataComponents.ENCHANTMENTS, updated);
        player.inventoryMenu.broadcastChanges();

        DEFERRED_DROPS.remove(player.getUUID());

        player.setHealth(1.0F);
        player.deathTime = 0;
        player.hurtTime = 0;
        player.resetFallDistance();
        // 诈尸后的短暂惩罚：只施加 3 秒缓慢 I，不施加失明
        player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 0, false, true, true));

        // 死亡时服务端会置 waitingForRespawn 并开启 60 tick 的客户端加载计时；
        // 诈尸不是真正的重生，玩家和区块都没换，直接标记客户端已加载，
        // 否则服务端会在这段时间里丢弃所有移动包，玩家会觉得复活后走不动
        ServerGamePacketListenerAccessor connection = (ServerGamePacketListenerAccessor) (Object) player.connection;
        connection.nscarab$restartClientLoadTimerAfterRespawn();
        connection.nscarab$markClientLoaded();
        player.connection.resetPosition();

        ServerPlayNetworking.send(player, PlayingPossumPayloads.REVIVED);
    }

    /**
     * 暂缓的死亡掉落数据
     */
    private record DeferredDrop(ServerLevel level, DamageSource damageSource) {
    }
}
