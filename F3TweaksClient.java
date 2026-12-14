package com.example.f3tweaks;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public class F3TweaksClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		Config.load();

		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath("f3tweaks", "general"));

		// F7 is only the default. It can be changed in Options > Controls > Key Binds.
		KeyMapping openConfig = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.f3tweaks.config",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_F7,
				category));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (openConfig.consumeClick()) {
				if (client.gui.screen() == null) {
					client.gui.setScreen(new ConfigScreen(null));
				}
			}
		});
	}
}
