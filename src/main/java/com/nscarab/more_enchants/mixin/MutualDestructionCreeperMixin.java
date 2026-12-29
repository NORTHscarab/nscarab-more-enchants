package com.nscarab.more_enchants.mixin;

import com.nscarab.more_enchants.mutual_destruction.MutualDestructionCreeper;
import com.nscarab.more_enchants.mutual_destruction.MutualDestructionManager;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 天地同寿召唤的苦力怕注入：写入引信/威力，并在爆炸时替换为带原穿戴者关联的伤害来源。
 */
@Mixin(Creeper.class)
public abstract class MutualDestructionCreeperMixin implements MutualDestructionCreeper {

    @Shadow
    private int maxSwell;

    @Shadow
    private int explosionRadius;

    @Shadow
    @Final
    private static EntityDataAccessor<Boolean> DATA_IS_POWERED;

    @Override
    public void nscarab$configureMutualDestruction(int fuseTicks, int explosionRadius, boolean powered) {
        this.maxSwell = fuseTicks;
        this.explosionRadius = explosionRadius;
        Creeper creeper = (Creeper) (Object) this;
        creeper.getEntityData().set(DATA_IS_POWERED, powered);
    }

    @Redirect(
            method = "explodeCreeper",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;explode(Lnet/minecraft/world/entity/Entity;DDDFLnet/minecraft/world/level/Level$ExplosionInteraction;)V"
            )
    )
    private void nscarab$explodeMutualDestruction(ServerLevel level, Entity source, double x, double y, double z,
                                                  float radius, Level.ExplosionInteraction interaction) {
        Creeper creeper = (Creeper) (Object) this;
        if (!MutualDestructionManager.explodeSummonedCreeper(level, creeper, x, y, z, radius)) {
            level.explode(source, x, y, z, radius, interaction);
        }
    }
}
