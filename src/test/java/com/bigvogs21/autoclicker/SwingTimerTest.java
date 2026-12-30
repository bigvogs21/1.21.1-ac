package com.bigvogs21.autoclicker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class SwingTimerTest {
	/** The ticks that swing, for a weapon that takes rechargeTicks to recharge and starts recharged. */
	private static List<Integer> swings(SwingTimer timer, AttackStyle style, int delay, int rechargeTicks, int ticks) {
		List<Integer> swings = new ArrayList<>();
		int sinceSwing = rechargeTicks;
		for (int t = 0; t < ticks; t++) {
			if (timer.tick(style, delay, sinceSwing >= rechargeTicks, true)) {
				swings.add(t);
				sinceSwing = 0;
			}
			sinceSwing++;
		}
		return swings;
	}

	@Test
	void choppyIgnoresRecharge() {
		assertEquals(List.of(0, 5, 10, 15), swings(new SwingTimer(), AttackStyle.CHOPPY, 5, 13, 16));
		assertEquals(List.of(0, 1, 2), swings(new SwingTimer(), AttackStyle.CHOPPY, 1, 13, 3));
		assertEquals(List.of(0, 40, 80), swings(new SwingTimer(), AttackStyle.CHOPPY, 40, 13, 81));
	}

	@Test
	void fullSweepWaitsForRechargePlusExtraDelay() {
		assertEquals(List.of(0, 13, 26), swings(new SwingTimer(), AttackStyle.FULL_SWEEP, 0, 13, 27));
		assertEquals(List.of(4, 21, 38), swings(new SwingTimer(), AttackStyle.FULL_SWEEP, 4, 13, 39));
		assertEquals(List.of(40, 93), swings(new SwingTimer(), AttackStyle.FULL_SWEEP, 40, 13, 94));
	}

	@Test
	void dueSwingWaitsUntilPossible() {
		SwingTimer timer = new SwingTimer();
		for (int t = 0; t < 20; t++) {
			assertFalse(timer.tick(AttackStyle.CHOPPY, 5, true, false));
		}
		assertEquals(List.of(0, 5, 10), swings(timer, AttackStyle.CHOPPY, 5, 13, 11));
	}
}
