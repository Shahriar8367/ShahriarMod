package com.example.f3tweaks;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class ConfigScreen extends Screen {
	private final Screen parent;

	public ConfigScreen(Screen parent) {
		super(Component.translatable("screen.f3tweaks.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int left = this.width / 2 - 100;
		int middle = this.height / 2;

		StringWidget titleText = new StringWidget(this.title, this.font);
		titleText.setPosition(this.width / 2 - this.font.width(this.title) / 2, middle - 60);
		this.addRenderableWidget(titleText);

		this.addRenderableWidget(Button.builder(helpLabel(), button -> {
			Config.get().hideHelp = !Config.get().hideHelp;
			Config.save();
			button.setMessage(helpLabel());
		}).bounds(left, middle - 34, 200, 20).build());

		this.addRenderableWidget(Button.builder(hotbarLabel(), button -> {
			Config.get().hotbarKeysInSearch = !Config.get().hotbarKeysInSearch;
			Config.save();
			button.setMessage(hotbarLabel());
		}).bounds(left, middle - 10, 200, 20).build());

		this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> this.onClose())
				.bounds(left, middle + 26, 200, 20).build());
	}

	private static Component helpLabel() {
		return Component.translatable(Config.get().hideHelp
				? "screen.f3tweaks.help.hidden"
				: "screen.f3tweaks.help.shown");
	}

	private static Component hotbarLabel() {
		return Component.translatable(Config.get().hotbarKeysInSearch
				? "screen.f3tweaks.hotbar.on"
				: "screen.f3tweaks.hotbar.off");
	}

	@Override
	public void onClose() {
		this.minecraft.gui.setScreen(this.parent);
	}
}
