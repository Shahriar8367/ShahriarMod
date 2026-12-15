package com.shahriar.tweaks.mixin;

import com.shahriar.tweaks.Config;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.debug.DebugColumn;
import net.minecraft.client.gui.components.debug.DebugGroupContents;
import net.minecraft.client.renderer.Rect2i;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Every box on the 26.4 F3 screen is drawn here. We skip the one holding the help text. */
@Mixin(DebugGroupContents.class)
public abstract class DebugGroupContentsMixin {
	@Shadow
	@Final
	private List<String> lines;

	@Inject(method = "extract", at = @At("HEAD"), cancellable = true)
	private void shahriarstweaks$hideHelp(GuiGraphicsExtractor graphics, int top, Font font, DebugColumn.Side side,
			int screenWidth, CallbackInfoReturnable<Rect2i> cir) {
		if (!Config.get().hideHelp) {
			return;
		}

		for (String line : this.lines) {
			if (line.contains("Debug charts:")) {
				// Draw nothing and take up no space.
				cir.setReturnValue(new Rect2i(0, top, 0, 0));
				return;
			}
		}
	}
}
