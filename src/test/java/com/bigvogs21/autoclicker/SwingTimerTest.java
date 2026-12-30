package com.bigvogs21.autoclicker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class SwingTimerTest {
	private static List<Integer> swingTicks(SwingTimer timer, int ticks) {
		List<Integer> swings = new ArrayList<>();
		for (int t = 0; t < ticks; t++) {
			if (timer.tick(true)) {
				swings.add(t);
			}
		}
		return swings;
	}

	@Test
	void swingsExactlyEveryIntervalTicks() {
		assertEquals(List.of(0, 13, 26, 39), swingTicks(new SwingTimer(13), 40));
		assertEquals(List.of(0, 1, 2, 3), swingTicks(new SwingTimer(1), 4));
	}

	@Test
	void dueSwingWaitsUntilPossibleThenKeepsFullInterval() {
		SwingTimer timer = new SwingTimer(5);
		for (int t = 0; t < 20; t++) {
			assertFalse(timer.tick(false));
		}
		assertEquals(List.of(0, 5, 10), swingTicks(timer, 11));
	}

	@Test
	void intervalStaysInRange() {
		SwingTimer timer = new SwingTimer(0);
		assertEquals(SwingTimer.MIN_INTERVAL, timer.interval());
		timer.setInterval(100_000);
		assertEquals(SwingTimer.MAX_INTERVAL, timer.interval());
	}

	@Test
	void shorterIntervalAppliesToCurrentWait() {
		SwingTimer timer = new SwingTimer(100);
		assertTrue(timer.tick(true));
		timer.setInterval(3);
		assertEquals(List.of(2, 5), swingTicks(timer, 6));
	}
}
