package com.shahriar.tweaks;

import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class ConfigScreen extends Screen {
	private final Screen parent;

	public ConfigScreen(Screen parent) {
		super(Component.translatable("screen.shahriarstweaks.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int left = this.width / 2 - 110;
		int top = this.height / 2 - 62;

		StringWidget titleText = new StringWidget(this.title, this.font);
		titleText.setPosition(this.width / 2 - this.font.width(this.title) / 2, top);
		this.addRenderableWidget(titleText);

		Config config = Config.get();

		// To add a feature: add a field in Config, then one line here and one in the lang file.
		addToggle(left, top + 18, "hide_help", () -> config.hideHelp, v -> config.hideHelp = v);
		addToggle(left, top + 42, "hotbar_keys", () -> config.hotbarKeysInSearch, v -> config.hotbarKeysInSearch = v);
		addToggle(left, top + 66, "screenshot_buttons", () -> config.screenshotButtons, v -> config.screenshotButtons = v);

		this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> this.onClose())
				.bounds(left, top + 100, 220, 20).build());
	}

	private void addToggle(int x, int y, String name, BooleanSupplier getter, java.util.function.Consumer<Boolean> setter) {
		this.addRenderableWidget(Button.builder(label(name, getter.getAsBoolean()), button -> {
			setter.accept(!getter.getAsBoolean());
			Config.save();
			button.setMessage(label(name, getter.getAsBoolean()));
		}).bounds(x, y, 220, 20).build());
	}

	private static Component label(String name, boolean on) {
		return Component.translatable("screen.shahriarstweaks." + name,
				Component.translatable(on ? "screen.shahriarstweaks.on" : "screen.shahriarstweaks.off"));
	}

	@Override
	public void onClose() {
		this.minecraft.gui.setScreen(this.parent);
	}
}
