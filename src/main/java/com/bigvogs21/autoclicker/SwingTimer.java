package com.bigvogs21.autoclicker;

/** Counts game ticks and says when the next swing is due. */
public final class SwingTimer {
	public static final int MIN_INTERVAL = 1;
	public static final int MAX_INTERVAL = 200;

	private int interval;
	private int ticksUntilSwing;

	public SwingTimer(int interval) {
		setInterval(interval);
	}

	public int interval() {
		return interval;
	}

	/** Sets the ticks from one swing to the next. A shorter interval also shortens the current wait. */
	public void setInterval(int ticks) {
		interval = Math.clamp(ticks, MIN_INTERVAL, MAX_INTERVAL);
		ticksUntilSwing = Math.min(ticksUntilSwing, interval);
	}

	/** Makes the next tick swing immediately. */
	public void reset() {
		ticksUntilSwing = 0;
	}

	/**
	 * Call once per game tick.
	 *
	 * @param canSwing whether a swing is possible now; a due swing waits until it is
	 * @return true if the player should swing on this tick
	 */
	public boolean tick(boolean canSwing) {
		if (ticksUntilSwing > 0) {
			ticksUntilSwing--;
		}
		if (ticksUntilSwing > 0 || !canSwing) {
			return false;
		}
		ticksUntilSwing = interval;
		return true;
	}
}
