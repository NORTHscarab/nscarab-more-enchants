package com.nscarab.more_enchants.mutual_destruction;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * 天地同寿召唤的苦力怕使用的爆炸伤害来源。
 * 伤害本身保持原版爆炸类型和原版苦力怕作为来源实体，额外记住原穿戴者，
 * 让死亡消息与后续联动可以识别这是由天地同寿产生的爆炸。
 */
public final class MutualDestructionDamageSource extends DamageSource {

    private final LivingEntity triggerer;

    public MutualDestructionDamageSource(Holder<DamageType> type, Entity directEntity, LivingEntity triggerer) {
        super(type, directEntity, directEntity);
        this.triggerer = triggerer;
    }

    /**
     * 原穿戴者，也就是死亡时触发这只苦力怕的“天地同寿”持有者。
     */
    public LivingEntity getTriggerer() {
        return triggerer;
    }

    @Override
    public Component getLocalizedDeathMessage(LivingEntity victim) {
        return Component.translatable(
                "death.attack.nscarab-more-enchants.mutual_destruction",
                victim.getDisplayName(),
                triggerer.getDisplayName()
        );
    }
}
