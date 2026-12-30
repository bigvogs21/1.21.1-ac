package com.bigvogs21.autoclicker;

/** Counts game ticks and says when the next swing is due. */
public final class SwingTimer {
	private int ticksSinceSwing;
	private int ticksRecharged;

	public SwingTimer() {
		reset();
	}

	/** Forgets earlier swings, so that a choppy swing is due on the next tick. */
	public void reset() {
		ticksSinceSwing = AttackStyle.CHOPPY.maxDelay;
		ticksRecharged = 0;
	}

	/**
	 * Call once per game tick.
	 *
	 * @param recharged whether the weapon is at full strength
	 * @param canSwing whether a swing is possible now; a due swing waits until it is
	 * @return true if the player should swing on this tick
	 */
	public boolean tick(AttackStyle style, int delay, boolean recharged, boolean canSwing) {
		ticksSinceSwing = Math.min(ticksSinceSwing + 1, AttackStyle.CHOPPY.maxDelay);
		ticksRecharged = recharged ? Math.min(ticksRecharged + 1, AttackStyle.FULL_SWEEP.maxDelay + 1) : 0;

		boolean due = switch (style) {
			case CHOPPY -> ticksSinceSwing >= delay;
			case FULL_SWEEP -> ticksRecharged > delay;
		};
		if (!due || !canSwing) {
			return false;
		}
		ticksSinceSwing = 0;
		ticksRecharged = 0;
		return true;
	}
}
