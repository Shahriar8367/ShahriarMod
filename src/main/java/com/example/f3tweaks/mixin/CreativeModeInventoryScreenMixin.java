package com.example.f3tweaks.mixin;

import com.example.f3tweaks.Config;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.CreativeModeTab;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Lets letter hotbar keys (X, Z, ...) work on a hovered item in the creative search tab. */
@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeModeInventoryScreenMixin
		extends AbstractContainerScreen<CreativeModeInventoryScreen.ItemPickerMenu> {
	@Shadow
	private static CreativeModeTab selectedTab;

	@Shadow
	private boolean ignoreTextInput;

	// Required by Java only. Mixin never calls this.
	private CreativeModeInventoryScreenMixin(CreativeModeInventoryScreen.ItemPickerMenu menu,
			Inventory inventory, Component title) {
		super(menu, inventory, title);
	}

	@Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
	private void f3tweaks$hotbarKeysInSearch(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
		if (selectedTab.getType() != CreativeModeTab.Type.SEARCH) {
			return;
		}

		boolean enabled = Config.get().hotbarKeysInSearch;
		SlotWidget hovered = this.getHoveredSlot();
		boolean overItem = hovered != null && hovered.slot().hasItem();

		int hotbarSlot = 0; // 0 means this key isn't bound to the hotbar
		KeyMapping[] hotbarKeys = this.minecraft.options.keyHotbarSlots;

		for (int i = 0; i < hotbarKeys.length; i++) {
			if (hotbarKeys[i].matches(event)) {
				hotbarSlot = i + 1;
				break;
			}
		}

		// checkHotbarKeyPressed does the same move the number keys do.
		boolean moved = enabled && overItem && hotbarSlot > 0 && this.checkHotbarKeyPressed(event);

		// Temporary, to find out why a key isn't working. Shows up in logs/latest.log.
		LoggerFactory.getLogger("f3tweaks").info(
				"Creative search key={} hotbarSlot={} enabled={} overItem={} moved={}",
				event.key(), hotbarSlot, enabled, overItem, moved);

		if (moved) {
			this.ignoreTextInput = true; // don't also type the letter
			cir.setReturnValue(true);
		}
	}
}
