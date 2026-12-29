package com.nscarab.more_enchants.mutual_destruction;

/**
 * 由 Mixin 实现，用来在苦力怕被召唤后设置其引信与爆炸参数。
 */
public interface MutualDestructionCreeper {

    void nscarab$configureMutualDestruction(int fuseTicks, int explosionRadius, boolean powered);
}
