package com.bigvogs21.autoclicker;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** The settings menu, opened from the mods list. */
public final class AutoclickerScreen extends Screen {
	private static final int WIDTH = 240;
	private static final int HEIGHT = 20;
	private static final int ROW = 24;

	private final Screen parent;
	private final AutoclickerConfig config;

	public AutoclickerScreen(Screen parent, AutoclickerConfig config) {
		super(Component.translatable("screen.autoclicker.title"));
		this.parent = parent;
		this.config = config;
	}

	@Override
	protected void init() {
		int x = (width - WIDTH) / 2;
		int y = height / 2 - 2 * ROW;

		DelaySlider slider = new DelaySlider(x, y + ROW);
		addRenderableWidget(CycleButton.<AttackStyle>builder(style -> Component.translatable("style.autoclicker." + style.key()))
				.withValues(AttackStyle.values())
				.withInitialValue(config.style())
				.withTooltip(style -> Tooltip.create(Component.translatable("style.autoclicker." + style.key() + ".tooltip")))
				.create(x, y, WIDTH, HEIGHT, Component.translatable("option.autoclicker.style"), (button, style) -> {
					config.setStyle(style);
					slider.refresh();
				}));
		addRenderableWidget(slider);
		addRenderableWidget(Button.builder(Component.translatable("option.autoclicker.keys"),
						button -> minecraft.setScreen(new KeyBindsScreen(this, minecraft.options)))
				.bounds(x, y + 2 * ROW, WIDTH, HEIGHT).build());
		addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
				.bounds(x, y + 3 * ROW + 8, WIDTH, HEIGHT).build());
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.render(graphics, mouseX, mouseY, partialTick);
		graphics.drawCenteredString(font, title, width / 2, height / 2 - 3 * ROW, 0xFFFFFF);
	}

	@Override
	public void removed() {
		config.save();
	}

	@Override
	public void onClose() {
		minecraft.setScreen(parent);
	}

	/** Sets the delay of whichever style is selected. */
	private final class DelaySlider extends AbstractSliderButton {
		DelaySlider(int x, int y) {
			super(x, y, AutoclickerScreen.WIDTH, AutoclickerScreen.HEIGHT, Component.empty(), 0);
			refresh();
		}

		void refresh() {
			AttackStyle style = config.style();
			value = (config.delay(style) - style.minDelay) / (double) (style.maxDelay - style.minDelay);
			updateMessage();
		}

		@Override
		protected void updateMessage() {
			setMessage(AutoclickerClient.delayText(config));
		}

		@Override
		protected void applyValue() {
			AttackStyle style = config.style();
			config.setDelay(style, style.minDelay + (int) Math.round(value * (style.maxDelay - style.minDelay)));
		}
	}
}
