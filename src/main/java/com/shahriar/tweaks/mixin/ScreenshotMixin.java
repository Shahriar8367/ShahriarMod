package com.shahriar.tweaks.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import com.shahriar.tweaks.Config;
import com.shahriar.tweaks.ScreenshotActions;
import java.io.File;
import java.util.function.Consumer;
import net.minecraft.client.Screenshot;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Targets the code that saves the file and then prints "Saved screenshot as ...". */
@Mixin(Screenshot.class)
public class ScreenshotMixin {
	@Inject(method = "lambda$grab$3", at = @At("HEAD"))
	private static void shahriarstweaks$rememberFile(NativeImage image, File file,
			Consumer<Component> messageConsumer, CallbackInfo ci) {
		ScreenshotActions.setCurrentFile(file);
	}

	// ordinal 0 is the "saved" message. The "couldn't save" message (ordinal 1) is left alone.
	@ModifyArg(method = "lambda$grab$3", index = 0, at = @At(value = "INVOKE", ordinal = 0,
			target = "Ljava/util/function/Consumer;accept(Ljava/lang/Object;)V"))
	private static Object shahriarstweaks$addButtons(Object message) {
		if (Config.get().screenshotButtons && message instanceof Component component) {
			return ScreenshotActions.addButtons(component);
		}

		return message;
	}
}
