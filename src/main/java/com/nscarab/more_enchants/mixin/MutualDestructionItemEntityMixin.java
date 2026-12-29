package com.nscarab.more_enchants.mixin;

import com.nscarab.more_enchants.mutual_destruction.MutualDestructionDamageSource;
import com.nscarab.more_enchants.mutual_destruction.config.MutualDestructionConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 天地同寿爆炸与掉落物开关的注入。
 * 关闭“破坏掉落物”时，该爆炸的伤害无法损伤任何地上的 ItemEntity。
 */
@Mixin(ItemEntity.class)
public class MutualDestructionItemEntityMixin {

    @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
    private void nscarab$protectItemsFromMutualDestruction(ServerLevel level, DamageSource damageSource,
                                                            float damage, CallbackInfoReturnable<Boolean> cir) {
        if (damageSource instanceof MutualDestructionDamageSource
                && !MutualDestructionConfig.isDestroyItemsEnabled()) {
            cir.setReturnValue(false);
        }
    }
}
