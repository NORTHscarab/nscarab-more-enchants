package com.nscarab.more_enchants.accessor;

public interface PlayerMixinAccessor {
	boolean refuseToDie$isInYellowHealth();
	void refuseToDie$setInYellowHealth(boolean value);
	int refuseToDie$getDamageCooldown();
	void refuseToDie$setDamageCooldown(int value);
}