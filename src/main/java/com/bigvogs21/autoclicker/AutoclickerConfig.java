package com.bigvogs21.autoclicker;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** The player's settings, kept in a small JSON file. */
public final class AutoclickerConfig {
	private static final Logger LOGGER = LoggerFactory.getLogger("autoclicker");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	/** The layout of the file. */
	private static final class Data {
		AttackStyle style = AttackStyle.FULL_SWEEP;
		int choppyDelay = AttackStyle.CHOPPY.defaultDelay;
		int fullSweepExtraDelay = AttackStyle.FULL_SWEEP.defaultDelay;
	}

	private final Path file;
	private final Data data;

	private AutoclickerConfig(Path file, Data data) {
		this.file = file;
		this.data = data;
	}

	/** Reads the settings, using the defaults for anything missing or unreadable. */
	public static AutoclickerConfig load(Path file) {
		Data data = null;
		if (Files.exists(file)) {
			try {
				data = GSON.fromJson(Files.readString(file), Data.class);
			} catch (IOException | JsonParseException e) {
				LOGGER.warn("Could not read {}, using default settings", file, e);
			}
		}
		if (data == null) {
			data = new Data();
		}
		if (data.style == null) {
			data.style = AttackStyle.FULL_SWEEP;
		}
		AutoclickerConfig config = new AutoclickerConfig(file, data);
		for (AttackStyle style : AttackStyle.values()) {
			config.setDelay(style, config.delay(style));
		}
		return config;
	}

	public void save() {
		try {
			Files.createDirectories(file.toAbsolutePath().getParent());
			Files.writeString(file, GSON.toJson(data));
		} catch (IOException e) {
			LOGGER.warn("Could not save {}", file, e);
		}
	}

	public AttackStyle style() {
		return data.style;
	}

	public void setStyle(AttackStyle style) {
		data.style = style;
	}

	public int delay(AttackStyle style) {
		return style == AttackStyle.CHOPPY ? data.choppyDelay : data.fullSweepExtraDelay;
	}

	/** Sets one style's delay in ticks, kept within that style's range. */
	public void setDelay(AttackStyle style, int ticks) {
		int delay = Math.clamp(ticks, style.minDelay, style.maxDelay);
		if (style == AttackStyle.CHOPPY) {
			data.choppyDelay = delay;
		} else {
			data.fullSweepExtraDelay = delay;
		}
	}
}
