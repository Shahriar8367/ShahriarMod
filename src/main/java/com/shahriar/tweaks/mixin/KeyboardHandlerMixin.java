package com.shahriar.tweaks.mixin;

import com.shahriar.tweaks.ScreenshotActions;
import net.minecraft.client.KeyboardHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Catches the click on our [COPY] / [DELETE] chat buttons. */
@Mixin(KeyboardHandler.class)
public class KeyboardHandlerMixin {
	@Inject(method = "setClipboard", at = @At("HEAD"), cancellable = true)
	private void shahriarstweaks$screenshotButtons(String text, CallbackInfo ci) {
		if (ScreenshotActions.handleClipboardText(text)) {
			ci.cancel();
		}
	}
}
