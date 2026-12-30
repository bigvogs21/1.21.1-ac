package com.bigvogs21.autoclicker.smoke;

import com.bigvogs21.autoclicker.AttackStyle;
import com.bigvogs21.autoclicker.AutoclickerClient;
import com.bigvogs21.autoclicker.AutoclickerScreen;
import com.mojang.blaze3d.platform.InputConstants;
import com.terraformersmc.modmenu.api.ModMenuApi;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Opens the settings menu, then swings at real mobs in a new world and checks the timing of each style. */
public final class SmokeTest implements ClientModInitializer {
	private static final Logger LOGGER = LoggerFactory.getLogger("autoclicker-smoke");
	private static final float HEALTH = 1000;

	private final List<Long> attacks = new ArrayList<>();
	private long tick;
	private int step;
	private long waitUntil;
	private boolean finished;
	private float sideHealth;

	@Override
	public void onInitializeClient() {
		AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
			if (level.isClientSide) {
				attacks.add(tick);
			}
			return InteractionResult.PASS;
		});
		ClientTickEvents.START_CLIENT_TICK.register(client -> {
			tick++;
			if (finished || tick < waitUntil) {
				return;
			}
			try {
				run(client);
			} catch (Throwable t) {
				LOGGER.error("SMOKE FAIL at step {}", step, t);
				finished = true;
				client.stop();
			}
		});
	}

	private void next(int ticks) {
		step++;
		waitUntil = tick + ticks;
	}

	private void run(Minecraft client) {
		switch (step) {
			case 0 -> {
				if (client.getOverlay() != null || client.screen == null) {
					return;
				}
				client.options.pauseOnLostFocus = false;
				Screen screen = FabricLoader.getInstance().getEntrypointContainers("modmenu", ModMenuApi.class).stream()
						.filter(c -> c.getProvider().getMetadata().getId().equals("autoclicker"))
						.findFirst().orElseThrow().getEntrypoint()
						.getModConfigScreenFactory().create(new TitleScreen());
				check(screen instanceof AutoclickerScreen, "Mod Menu opens the settings screen");
				client.setScreen(screen);
				next(20);
			}
			case 1 -> {
				checkLayout(client.screen);
				check(AutoclickerClient.config().style() == AttackStyle.FULL_SWEEP, "full sweep is the default");
				screenshot(client, "settings-full-sweep.png");
				next(5);
			}
			case 2 -> {
				client.screen.children().stream().filter(CycleButton.class::isInstance)
						.map(CycleButton.class::cast).findFirst().orElseThrow().onPress();
				check(AutoclickerClient.config().style() == AttackStyle.CHOPPY, "the style button picks choppy");
				next(20);
			}
			case 3 -> {
				AbstractWidget slider = (AbstractWidget) client.screen.children().get(1);
				slider.mouseClicked(slider.getX() + slider.getWidth() - 1, slider.getY() + 5, 0);
				check(AutoclickerClient.config().delay(AttackStyle.CHOPPY) == 40, "the slider reaches 40 ticks");
				AutoclickerClient.config().setDelay(AttackStyle.CHOPPY, 5);
				screenshot(client, "settings-choppy.png");
				next(5);
			}
			case 4 -> {
				client.screen.onClose();
				client.createWorldOpenFlows().createFreshLevel("smoke-" + System.currentTimeMillis(),
						new LevelSettings("Smoke", GameType.SURVIVAL, false, Difficulty.NORMAL, true,
								new GameRules(), WorldDataConfiguration.DEFAULT),
						new WorldOptions(1, false, false),
						registries -> registries.registryOrThrow(Registries.WORLD_PRESET)
								.getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),
						new TitleScreen());
				next(1);
			}
			case 5 -> {
				if (client.player == null || client.screen != null) {
					return;
				}
				next(60);
			}
			case 6 -> {
				command(client, "gamerule doMobSpawning false");
				command(client, "time set day");
				command(client, "kill @e[type=!player]");
				command(client, "effect give @a resistance infinite 4");
				command(client, "item replace entity @a weapon.mainhand with iron_sword");
				command(client, "execute as @p at @s run tp @s ~ ~ ~ 0 0");
				String mob = "{NoAI:1b,PersistenceRequired:1b,Health:1000f,attributes:[{id:\"minecraft:generic.max_health\",base:1000}],Tags:[\"%s\"]}";
				command(client, "execute at @p run summon husk ~ ~ ~2 " + mob.formatted("front"));
				command(client, "execute at @p run summon husk ~0.9 ~ ~2 " + mob.formatted("side"));
				next(40);
			}
			case 7 -> {
				attacks.clear();
				pressToggle();
				next(4);
			}
			case 8 -> {
				// The weapon starts recharged, so only the first swing may sweep.
				sideHealth = health(client, "side");
				next(80);
			}
			case 9 -> {
				pressToggle();
				checkGaps(5);
				screenshot(client, "choppy.png");
				next(20);
			}
			case 10 -> {
				check(health(client, "front") < HEALTH, "choppy hurts the target");
				check(health(client, "side") == sideHealth, "choppy does not sweep after the first swing");
				AutoclickerClient.config().setStyle(AttackStyle.FULL_SWEEP);
				attacks.clear();
				pressToggle();
				next(80);
			}
			case 11 -> {
				pressToggle();
				checkGaps(13);
				check(health(client, "side") < sideHealth, "full sweep also hurts the mob beside the target");
				attacks.clear();
				next(40);
			}
			case 12 -> {
				check(attacks.isEmpty(), "turning it off stops the swings");
				LOGGER.info("SMOKE PASS");
				finished = true;
				client.stop();
			}
			default -> throw new IllegalStateException("step " + step);
		}
	}

	private static void pressToggle() {
		KeyMapping.click(InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_R));
	}

	private void checkGaps(int expected) {
		check(attacks.size() >= 5, "enough swings: " + attacks);
		for (int i = 1; i < attacks.size(); i++) {
			check(attacks.get(i) - attacks.get(i - 1) == expected, "a swing every " + expected + " ticks: " + attacks);
		}
		LOGGER.info("SMOKE every {} ticks: {} swings", expected, attacks.size());
	}

	private static void checkLayout(Screen screen) {
		List<AbstractWidget> widgets = screen.children().stream().map(AbstractWidget.class::cast).toList();
		check(widgets.size() == 4, "four controls");
		int bottom = 0;
		for (AbstractWidget widget : widgets) {
			check(widget.getY() >= bottom && widget.getX() >= 0 && widget.getX() + widget.getWidth() <= screen.width
					&& widget.getY() + widget.getHeight() <= screen.height, "controls fit without overlapping");
			bottom = widget.getY() + widget.getHeight();
		}
	}

	private static float health(Minecraft client, String tag) {
		for (Entity entity : client.getSingleplayerServer().overworld().getAllEntities()) {
			if (entity.getTags().contains(tag)) {
				return ((LivingEntity) entity).getHealth();
			}
		}
		throw new IllegalStateException("No mob tagged " + tag);
	}

	private static void command(Minecraft client, String command) {
		MinecraftServer server = client.getSingleplayerServer();
		server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command));
	}

	private static void screenshot(Minecraft client, String name) {
		Screenshot.grab(client.gameDirectory, name, client.getMainRenderTarget(), message -> { });
	}

	private static void check(boolean ok, String what) {
		if (!ok) {
			throw new IllegalStateException("Expected " + what);
		}
	}
}
