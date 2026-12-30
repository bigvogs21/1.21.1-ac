package com.bigvogs21.autoclicker;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.Locale;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AutoclickerClient implements ClientModInitializer {
	private static final Logger LOGGER = LoggerFactory.getLogger("autoclicker");

	private static AutoclickerConfig config;

	private final SwingTimer timer = new SwingTimer();
	private boolean enabled;

	private KeyMapping toggleKey;
	private KeyMapping fasterKey;
	private KeyMapping slowerKey;

	@Override
	public void onInitializeClient() {
		config = AutoclickerConfig.load(FabricLoader.getInstance().getConfigDir().resolve("autoclicker.json"));
		toggleKey = registerKey("toggle", GLFW.GLFW_KEY_R);
		fasterKey = registerKey("faster", GLFW.GLFW_KEY_LEFT_BRACKET);
		slowerKey = registerKey("slower", GLFW.GLFW_KEY_RIGHT_BRACKET);

		ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
		// Never carry on clicking after leaving a world or joining another one.
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> enabled = false);
		LOGGER.info("Autoclicker ready");
	}

	public static AutoclickerConfig config() {
		return config;
	}

	/** Describes the selected style's delay, such as "Time between swings: 5 ticks (0.25 s)". */
	static Component delayText(AutoclickerConfig config) {
		AttackStyle style = config.style();
		int delay = config.delay(style);
		return Component.translatable("delay.autoclicker." + style.key(), delay,
				String.format(Locale.ROOT, "%.2f", delay / 20.0));
	}

	private static KeyMapping registerKey(String name, int defaultKey) {
		return KeyBindingHelper.registerKeyBinding(new KeyMapping("key.autoclicker." + name,
				InputConstants.Type.KEYSYM, defaultKey, "key.categories.autoclicker"));
	}

	private void onTick(Minecraft client) {
		LocalPlayer player = client.player;
		if (player == null || client.level == null || client.gameMode == null) {
			return;
		}

		handleKeys(player);

		if (enabled && !client.isPaused() && timer.tick(config.style(), config.delay(config.style()),
				player.getAttackStrengthScale(0) >= 1, canSwing(client, player))) {
			swing(client, player);
		}
	}

	private void handleKeys(LocalPlayer player) {
		while (toggleKey.consumeClick()) {
			enabled = !enabled;
			timer.reset();
			player.displayClientMessage(enabled
					? Component.translatable("message.autoclicker.on",
							Component.translatable("style.autoclicker." + config.style().key()))
					: Component.translatable("message.autoclicker.off"), true);
		}
		while (fasterKey.consumeClick()) {
			changeDelay(player, -1);
		}
		while (slowerKey.consumeClick()) {
			changeDelay(player, 1);
		}
	}

	private static void changeDelay(LocalPlayer player, int change) {
		config.setDelay(config.style(), config.delay(config.style()) + change);
		config.save();
		player.displayClientMessage(delayText(config), true);
	}

	/** Same limits as a normal left click, plus: never while aiming at a block, so nothing gets broken. */
	private static boolean canSwing(Minecraft client, LocalPlayer player) {
		return client.screen == null
				&& client.hitResult != null
				&& client.hitResult.getType() != HitResult.Type.BLOCK
				&& player.isAlive()
				&& !player.isSpectator()
				&& !player.isUsingItem()
				&& !player.isHandsBusy();
	}

	private static void swing(Minecraft client, LocalPlayer player) {
		if (client.hitResult instanceof EntityHitResult hit) {
			client.gameMode.attack(player, hit.getEntity());
		} else {
			player.resetAttackStrengthTicker();
		}
		player.swing(InteractionHand.MAIN_HAND);
	}
}
