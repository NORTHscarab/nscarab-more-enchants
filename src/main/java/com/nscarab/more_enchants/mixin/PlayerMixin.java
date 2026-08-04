package com.nscarab.more_enchants.mixin;

import com.nscarab.more_enchants.NscarabMoreEnchants;
import com.nscarab.more_enchants.accessor.PlayerMixinAccessor;
import com.nscarab.more_enchants.refuse_die.enchantment.RefuseToDieEnchantment;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 玩家Mixin
 * 实现赖着不死附魔的核心逻辑：生命值修改、黄血判定、缓慢再生、受伤冷却
 */
@Mixin(Player.class)
public class PlayerMixin implements PlayerMixinAccessor {

    /**
     * 生命值倍率，附魔后将生命值提升至3倍
     */
    private static final float HEALTH_MULTIPLIER = 3.0F;
    /**
     * 生命值属性修饰符ID
     */
    private static final Identifier HEALTH_MODIFIER_ID = NscarabMoreEnchants.id("health_boost");

    /**
     * 受伤冷却计时器，黄血状态下受伤后需等待100 tick才能开始缓慢再生
     */
    @Unique
    private int refuseToDie$damageCooldown = 0;

    @Override
    public boolean refuseToDie$isInYellowHealth() {
        Player self = (Player) (Object) this;
        if (!RefuseToDieEnchantment.hasEnchantment(self)) {
            return false;
        }
        float baseMax = self.getMaxHealth() / HEALTH_MULTIPLIER;
        float yellowThreshold = baseMax * 2.0F;
        return self.getHealth() < yellowThreshold && self.getHealth() > 0.0F;
    }

    @Override
    public void refuseToDie$setInYellowHealth(boolean value) {
    }

    @Override
    public int refuseToDie$getDamageCooldown() {
        return refuseToDie$damageCooldown;
    }

    @Override
    public void refuseToDie$setDamageCooldown(int value) {
        refuseToDie$damageCooldown = value;
    }

    /**
     * 每个tick执行黄血状态下的缓慢再生逻辑
     * 受伤冷却期间不恢复，冷却结束后以2.5%黄血上限/秒的速度恢复
     */
    @Inject(method = "tick", at = @At("HEAD"))
    private void onTick(CallbackInfo ci) {
        Player self = (Player) (Object) this;

        if (self.level().isClientSide()) {
            return;
        }

        boolean hasEnchantment = RefuseToDieEnchantment.hasEnchantment(self);
        manageHealthModifier(self, hasEnchantment);

        if (!hasEnchantment) {
            return;
        }

        float baseMax = self.getMaxHealth() / HEALTH_MULTIPLIER;
        float yellowThreshold = baseMax * 2.0F;
        float currentHealth = self.getHealth();

        if (currentHealth < yellowThreshold && currentHealth > 0.0F) {
            if (refuseToDie$damageCooldown > 0) {
                refuseToDie$damageCooldown--;
            } else {
                float healAmount = baseMax * 0.05F / 20.0F;
                float newHealth = Math.min(currentHealth + healAmount, yellowThreshold);
                self.setHealth(newHealth);
            }
        }
    }

    /**
     * 在玩家受伤后重置受伤冷却计时器
     * 黄血状态下每次受伤需重新等待100 tick才能开始缓慢再生
     */
    @Inject(method = "hurtServer", at = @At("TAIL"))
    private void onHurtServer(ServerLevel serverLevel, DamageSource damageSource, float damage, CallbackInfoReturnable<Boolean> cir) {
        Player self = (Player) (Object) this;

        if (!RefuseToDieEnchantment.hasEnchantment(self)) {
            return;
        }

        float baseMax = self.getMaxHealth() / HEALTH_MULTIPLIER;
        float yellowThreshold = baseMax * 2.0F;

        if (self.getHealth() < yellowThreshold && cir.getReturnValue()) {
            refuseToDie$damageCooldown = 100;
        }
    }

    /**
     * 管理生命值属性修饰符
     * 穿上附魔装备时添加+200%生命值修饰符，脱下时移除
     * 黄血状态下脱下装备会导致玩家直接死亡
     */
    @Unique
    private void manageHealthModifier(Player player, boolean hasEnchantment) {
        var attribute = player.getAttribute(Attributes.MAX_HEALTH);
        if (attribute == null) {
            return;
        }

        boolean hasModifier = attribute.getModifier(HEALTH_MODIFIER_ID) != null;

        if (hasEnchantment && !hasModifier) {
            AttributeModifier modifier = new AttributeModifier(
                    HEALTH_MODIFIER_ID,
                    HEALTH_MULTIPLIER - 1.0,
                    AttributeModifier.Operation.ADD_MULTIPLIED_BASE
            );
            attribute.addTransientModifier(modifier);
            player.setHealth(player.getMaxHealth());
        } else if (!hasEnchantment && hasModifier) {
            float baseMax = player.getMaxHealth() / HEALTH_MULTIPLIER;
            float yellowThreshold = baseMax * 2.0F;
            boolean wasInYellowHealth = player.getHealth() < yellowThreshold && player.getHealth() > 0.0F;

            attribute.removeModifier(HEALTH_MODIFIER_ID);

            if (wasInYellowHealth) {
                player.kill((ServerLevel) player.level());
            } else {
                float newMax = player.getMaxHealth();
                if (player.getHealth() > newMax) {
                    player.setHealth(newMax);
                }
            }
        }
    }
}