package com.example.f3tweaks.mixin;

import com.example.f3tweaks.Config;
import java.lang.reflect.Method;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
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
		if (!Config.get().hotbarKeysInSearch || selectedTab.getType() != CreativeModeTab.Type.SEARCH) {
			return;
		}

		// Not over an item: let the game type into the search bar.
		// This must be the slot under the MOUSE. The "focused" slot is for keyboard
		// navigation, and it's empty while the search bar has the focus.
		if (!f3tweaks$isMouseOverItem()) {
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

	// getHoveredSlot() is looked up by name, so its access level doesn't matter.
	@Unique
	private boolean f3tweaks$isMouseOverItem() {
		try {
			Method getHovered = AbstractContainerScreen.class.getDeclaredMethod("getHoveredSlot");
			getHovered.setAccessible(true);
			Object widget = getHovered.invoke(this);

			if (widget == null) {
				return false;
			}

			Method getSlot = widget.getClass().getMethod("slot");
			getSlot.setAccessible(true);
			return ((Slot) getSlot.invoke(widget)).hasItem();
		} catch (ReflectiveOperationException e) {
			LoggerFactory.getLogger("f3tweaks").error("Could not find the hovered slot", e);
			return false;
		}
	}
}
