package com.bigvogs21.autoclicker;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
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
	/** A sword recharges in 12.5 ticks, so 13 gives full-strength hits. */
	private static final int DEFAULT_INTERVAL = 13;

	private final SwingTimer timer = new SwingTimer(DEFAULT_INTERVAL);
	private boolean enabled;

	private KeyMapping toggleKey;
	private KeyMapping fasterKey;
	private KeyMapping slowerKey;

	@Override
	public void onInitializeClient() {
		toggleKey = registerKey("toggle", GLFW.GLFW_KEY_R);
		fasterKey = registerKey("faster", GLFW.GLFW_KEY_LEFT_BRACKET);
		slowerKey = registerKey("slower", GLFW.GLFW_KEY_RIGHT_BRACKET);

		ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
		// Never carry on clicking after leaving a world or joining another one.
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> enabled = false);
		LOGGER.info("Autoclicker ready");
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

		if (enabled && !client.isPaused() && timer.tick(canSwing(client, player))) {
			swing(client, player);
		}
	}

	private void handleKeys(LocalPlayer player) {
		while (toggleKey.consumeClick()) {
			enabled = !enabled;
			timer.reset();
			player.displayClientMessage(enabled
					? Component.translatable("message.autoclicker.on", timer.interval())
					: Component.translatable("message.autoclicker.off"), true);
		}
		while (fasterKey.consumeClick()) {
			changeInterval(player, -1);
		}
		while (slowerKey.consumeClick()) {
			changeInterval(player, 1);
		}
	}

	private void changeInterval(LocalPlayer player, int change) {
		timer.setInterval(timer.interval() + change);
		player.displayClientMessage(Component.translatable("message.autoclicker.interval", timer.interval()), true);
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
