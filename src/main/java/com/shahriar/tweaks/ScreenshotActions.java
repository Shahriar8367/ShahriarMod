package com.shahriar.tweaks;

import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The [COPY] / [OPEN FOLDER] / [DELETE] buttons after a screenshot.
 *
 * COPY and DELETE use the game's own "copy text" click. Nothing is sent to a server: the click
 * only reaches KeyboardHandler.setClipboard on your PC, where KeyboardHandlerMixin catches it.
 * Each screenshot gets a random token, so a chat message from a server can never name a file.
 */
public final class ScreenshotActions {
	private static final Logger LOGGER = LoggerFactory.getLogger("shahriarstweaks");
	private static final String PREFIX = "shahriarstweaks:";
	private static final Map<String, Path> SCREENSHOTS = new ConcurrentHashMap<>();

	/** Set by ScreenshotMixin while a screenshot is being saved. */
	private static final ThreadLocal<File> CURRENT_FILE = new ThreadLocal<>();

	private ScreenshotActions() {
	}

	public static void setCurrentFile(File file) {
		CURRENT_FILE.set(file);
	}

	public static Component addButtons(Component original) {
		File file = CURRENT_FILE.get();
		CURRENT_FILE.remove();

		if (file == null) {
			return original;
		}

		File absolute = file.getAbsoluteFile();
		String token = UUID.randomUUID().toString();
		SCREENSHOTS.put(token, absolute.toPath());

		return Component.empty()
				.append(original)
				.append(" ")
				.append(button("[COPY]", ChatFormatting.AQUA, "Copy the image to the clipboard",
						new ClickEvent.CopyToClipboard(PREFIX + "copy:" + token)))
				.append(" ")
				.append(button("[OPEN FOLDER]", ChatFormatting.GOLD, "Open the screenshots folder",
						new ClickEvent.OpenFile(absolute.getParentFile())))
				.append(" ")
				.append(button("[DELETE]", ChatFormatting.RED, "Delete this screenshot",
						new ClickEvent.CopyToClipboard(PREFIX + "delete:" + token)));
	}

	private static MutableComponent button(String text, ChatFormatting color, String hover, ClickEvent click) {
		return Component.literal(text).withStyle(color).withStyle(style -> style
				.withClickEvent(click)
				.withHoverEvent(new HoverEvent.ShowText(Component.literal(hover))));
	}

	/** Returns true if the text was one of ours, so it must not reach the real clipboard. */
	public static boolean handleClipboardText(String text) {
		if (text == null || !text.startsWith(PREFIX)) {
			return false;
		}

		String[] parts = text.substring(PREFIX.length()).split(":", 2);
		Path path = parts.length == 2 ? SCREENSHOTS.get(parts[1]) : null;

		if (path == null) {
			say("Screenshot not found (maybe it was already deleted).");
		} else if (parts[0].equals("copy")) {
			copy(path);
		} else if (parts[0].equals("delete")) {
			delete(parts[1], path);
		}

		return true;
	}

	private static void delete(String token, Path path) {
		try {
			Files.deleteIfExists(path);
			SCREENSHOTS.remove(token);
			say("Screenshot deleted: " + path.getFileName());
		} catch (IOException e) {
			LOGGER.warn("Could not delete the screenshot", e);
			say("Couldn't delete the screenshot.");
		}
	}

	private static void copy(Path path) {
		Thread thread = new Thread(() -> {
			try {
				BufferedImage image = ImageIO.read(path.toFile());

				if (image == null) {
					throw new IOException("Not an image: " + path);
				}

				Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new ImageTransferable(image), null);
				sayLater("Screenshot copied to the clipboard.");
			} catch (Throwable e) {
				LOGGER.warn("Could not copy the screenshot", e);
				sayLater("Couldn't copy the screenshot.");
			}
		}, "shahriarstweaks-copy");

		thread.setDaemon(true);
		thread.start();
	}

	private static void sayLater(String message) {
		Minecraft.getInstance().execute(() -> say(message));
	}

	/** Shows a message in your own chat. It is never sent to the server. */
	private static void say(String message) {
		Minecraft.getInstance().gui.hud.getChat().addClientSystemMessage(Component.literal(message));
	}

	private record ImageTransferable(BufferedImage image) implements Transferable {
		@Override
		public DataFlavor[] getTransferDataFlavors() {
			return new DataFlavor[] {DataFlavor.imageFlavor};
		}

		@Override
		public boolean isDataFlavorSupported(DataFlavor flavor) {
			return DataFlavor.imageFlavor.equals(flavor);
		}

		@Override
		public Object getTransferData(DataFlavor flavor) throws UnsupportedFlavorException {
			if (!isDataFlavorSupported(flavor)) {
				throw new UnsupportedFlavorException(flavor);
			}

			return this.image;
		}
	}
}
