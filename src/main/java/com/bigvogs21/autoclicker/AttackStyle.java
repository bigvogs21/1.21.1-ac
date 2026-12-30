package com.bigvogs21.autoclicker;

/** How the autoclicker times its swings. Each style has its own delay setting. */
public enum AttackStyle {
	/** Swings every set number of ticks, whether or not the weapon has recharged. */
	CHOPPY(1, 40, 5),
	/** Waits for a full recharge, then the set number of extra ticks. */
	FULL_SWEEP(0, 40, 0);

	public final int minDelay;
	public final int maxDelay;
	public final int defaultDelay;

	AttackStyle(int minDelay, int maxDelay, int defaultDelay) {
		this.minDelay = minDelay;
		this.maxDelay = maxDelay;
		this.defaultDelay = defaultDelay;
	}

	/** The end of this style's translation keys. */
	public String key() {
		return this == CHOPPY ? "choppy" : "full_sweep";
	}
}
