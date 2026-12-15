package com.nscarab.more_enchants.mixin;

import com.nscarab.more_enchants.NscarabMoreEnchants;
import com.nscarab.more_enchants.playing_possum.PlayingPossumManager;
import com.nscarab.more_enchants.pressure.handler.PressureEffectTracker;
import com.nscarab.more_enchants.sleepy.handler.SleepyManager;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 生物受伤注入
 * 在压力附魔武器攻击时注入额外伤害，并对不同目标类型施加特殊效果
 */
@Mixin(LivingEntity.class)
public class LivingEntityHurtMixin {

    /**
     * 本次攻击的压力附魔额外伤害值
     */
    @Unique
    private float pressureExtraDamage = 0.0F;

    /**
     * 在伤害计算前注入
     * 检测攻击者是否持有压力附魔武器，根据目标类型施加不同效果：
     * - 玩家：减速和减攻速
     * - 普通生物：触发逃跑
     * - Boss生物：仅额外伤害
     */
    @Inject(method = "hurtServer", at = @At("HEAD"))
    private void onHurtServer(ServerLevel level, DamageSource damageSource, float damage, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity target = (LivingEntity) (Object) this;

        if (!(damageSource.getEntity() instanceof Player attacker)) return;

        var weapon = attacker.getMainHandItem();
        var enchantmentRegistry = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var enchantmentHolder = enchantmentRegistry.get(NscarabMoreEnchants.PRESSURE_ENCHANTMENT_KEY);
        if (enchantmentHolder.isEmpty()) return;

        int enchantLevel = EnchantmentHelper.getItemEnchantmentLevel(enchantmentHolder.get(), weapon);
        if (enchantLevel <= 0) return;

        if (!PressureEffectTracker.tryApplyExtraDamage(target, enchantLevel)) {
            return;
        }

        this.pressureExtraDamage = enchantLevel;

        if (target instanceof Player) {
            long durationMs = enchantLevel * 1000L;
            PressureEffectTracker.applyPlayerDebuff(target, durationMs);
        } else if (!(target instanceof EnderDragon) && !(target instanceof WitherBoss) && !(target instanceof Warden)) {
            long durationMs = enchantLevel * 1000L;
            PressureEffectTracker.setFleeing(target, attacker.getUUID(), durationMs);
        }
    }

    /**
     * 修改伤害值，将压力附魔的额外伤害加入最终伤害计算
     */
    @ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true, index = 3)
    private float modifyDamage(float damage, ServerLevel level, DamageSource damageSource, float originalDamage) {
        if (this.pressureExtraDamage > 0.0F) {
            float modifiedDamage = damage + this.pressureExtraDamage;
            this.pressureExtraDamage = 0.0F;
            return modifiedDamage;
        }
        return damage;
    }

    /**
     * 在伤害计算结束后重置额外伤害标记
     */
    @Inject(method = "hurtServer", at = @At("RETURN"))
    private void onHurtServerReturn(ServerLevel level, DamageSource damageSource, float damage, CallbackInfoReturnable<Boolean> cir) {
        this.pressureExtraDamage = 0.0F;
    }

    /**
     * 玩家成功受伤后处理睡着了附魔：
     * 睡着的盔甲累计受击次数，未睡的盔甲重置无伤计时
     */
    @Inject(method = "hurtServer", at = @At("RETURN"))
    private void onHurtServerSleepy(ServerLevel level, DamageSource damageSource, float damage, CallbackInfoReturnable<Boolean> cir) {
        if (damage > 0 && Boolean.TRUE.equals(cir.getReturnValue()) && (Object) this instanceof Player player) {
            SleepyManager.onPlayerHurt(player, level);
        }
    }

    /**
     * 穿戴诈尸头盔的玩家死亡时暂缓掉落，
     * 等待死亡界面上的选择；如果玩家没有选择诈尸，会在重生或退出时补做掉落
     */
    @Inject(method = "dropAllDeathLoot", at = @At("HEAD"), cancellable = true)
    private void onDropAllDeathLoot(ServerLevel level, DamageSource damageSource, CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer player
                && PlayingPossumManager.interceptDeathDrops(player, level, damageSource)) {
            ci.cancel();
        }
    }

    /**
     * 可诈尸的死亡玩家保留实体直到做出选择，
     * 避免玩家等待一段时间后实体被原版 tickDeath 移除而无法原地复活
     */
    @Inject(method = "tickDeath", at = @At("HEAD"), cancellable = true)
    private void onTickDeath(CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer player
                && PlayingPossumManager.shouldKeepDeadEntity(player)) {
            ci.cancel();
        }
    }
}
