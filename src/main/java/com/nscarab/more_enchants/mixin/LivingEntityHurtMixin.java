package com.nscarab.more_enchants.mixin;

import com.nscarab.more_enchants.NscarabMoreEnchants;
import com.nscarab.more_enchants.pressure.handler.PressureEffectTracker;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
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
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class LivingEntityHurtMixin {

    @Unique
    private float pressureExtraDamage = 0.0F;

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

    @ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true, index = 3)
    private float modifyDamage(float damage, ServerLevel level, DamageSource damageSource, float originalDamage) {
        if (this.pressureExtraDamage > 0.0F) {
            float modifiedDamage = damage + this.pressureExtraDamage;
            this.pressureExtraDamage = 0.0F;
            return modifiedDamage;
        }
        return damage;
    }

    @Inject(method = "hurtServer", at = @At("RETURN"))
    private void onHurtServerReturn(ServerLevel level, DamageSource damageSource, float damage, CallbackInfoReturnable<Boolean> cir) {
        this.pressureExtraDamage = 0.0F;
    }
}