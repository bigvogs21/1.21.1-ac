package com.bigvogs21.autoclicker;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AutoclickerConfigTest {
	@TempDir
	Path dir;

	@Test
	void savesAndLoadsEverySetting() {
		Path file = dir.resolve("config/autoclicker.json");
		AutoclickerConfig config = AutoclickerConfig.load(file);
		config.setStyle(AttackStyle.CHOPPY);
		config.setDelay(AttackStyle.CHOPPY, 7);
		config.setDelay(AttackStyle.FULL_SWEEP, 3);
		config.save();

		AutoclickerConfig loaded = AutoclickerConfig.load(file);
		assertEquals(AttackStyle.CHOPPY, loaded.style());
		assertEquals(7, loaded.delay(AttackStyle.CHOPPY));
		assertEquals(3, loaded.delay(AttackStyle.FULL_SWEEP));
	}

	@Test
	void brokenOrOutOfRangeFilesStillLoad() throws IOException {
		Path file = dir.resolve("autoclicker.json");
		for (String text : new String[] {"", "{ not json", "{\"style\": \"NOPE\"}"}) {
			Files.writeString(file, text);
			assertEquals(AttackStyle.FULL_SWEEP, AutoclickerConfig.load(file).style());
		}
		Files.writeString(file, "{\"choppyDelay\": 0, \"fullSweepExtraDelay\": 9999}");
		assertEquals(1, AutoclickerConfig.load(file).delay(AttackStyle.CHOPPY));
		assertEquals(40, AutoclickerConfig.load(file).delay(AttackStyle.FULL_SWEEP));
	}
}
