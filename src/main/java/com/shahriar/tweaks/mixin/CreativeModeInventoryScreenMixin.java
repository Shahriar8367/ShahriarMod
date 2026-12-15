package com.shahriar.tweaks.mixin;

import com.shahriar.tweaks.Config;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.CreativeModeTab;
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
	private void shahriarstweaks$hotbarKeysInSearch(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
		if (!Config.get().hotbarKeysInSearch || selectedTab.getType() != CreativeModeTab.Type.SEARCH) {
			return;
		}

		// Only when the mouse is over an item. Otherwise the key types into the search bar.
		SlotWidget hovered = this.getHoveredSlot();

		if (hovered == null || !hovered.slot().hasItem()) {
			return;
		}

		for (KeyMapping hotbarKey : this.minecraft.options.keyHotbarSlots) {
			// checkHotbarKeyPressed does the same move the number keys do.
			if (hotbarKey.matches(event) && this.checkHotbarKeyPressed(event)) {
				this.ignoreTextInput = true; // don't also type the letter
				cir.setReturnValue(true);
				return;
			}
		}
	}
}
