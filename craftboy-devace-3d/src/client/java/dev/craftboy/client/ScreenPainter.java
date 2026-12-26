package dev.craftboy.client;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.List;

/** Dibuja con Java2D lo que no viene del emulador: menú de cartuchos y rótulos. No usa Minecraft. */
final class ScreenPainter {
	static byte[] menu(List<Path> roms, int selected, String error) {
		BufferedImage image = new BufferedImage(240, 160, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = image.createGraphics();
		g.setColor(new Color(0x1B1030));
		g.fillRect(0, 0, 240, 160);
		text(g, "CraftBoy Devace", 62, 16, 14, 0xC9B6FF);
		if (roms.isEmpty()) {
			text(g, "Pega tus ROMs en mods/roms", 34, 75, 12, 0xFFFFFF);
			text(g, "y pulsa A para buscar", 52, 92, 12, 0xFFFFFF);
		}
		int first = Math.max(0, Math.min(selected - 3, roms.size() - 7));
		for (int i = first; i < Math.min(roms.size(), first + 7); i++) {
			int y = 36 + (i - first) * 14;
			if (i == selected) {
				g.setColor(new Color(0x6A4CB0));
				g.fillRect(4, y - 11, 232, 14);
			}
			String name = roms.get(i).getFileName().toString();
			text(g, name.length() > 32 ? name.substring(0, 31) + "~" : name, 8, y, 12, 0xFFFFFF);
		}
		text(g, error.isEmpty() ? "A: jugar   I: salir   M: menu" : error, 8, 152, 11, error.isEmpty() ? 0xAAAAAA : 0xFF7777);
		g.dispose();
		return rgba(image);
	}

	/** Atlas de 256x256: la zona de pantalla (arriba), los rótulos y un cuadrado blanco. */
	static byte[] atlas() {
		BufferedImage image = new BufferedImage(256, 256, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = image.createGraphics();
		label(g, "CraftBoy Devace", 0, 164, 120, 16, 0x17121F);
		label(g, "A", 0, 184, 16, 16, 0x241A3D);
		label(g, "B", 20, 184, 16, 16, 0x241A3D);
		label(g, "START", 40, 184, 44, 14, 0x6A4CB0);
		label(g, "SELECT", 90, 184, 44, 14, 0x6A4CB0);
		g.setColor(Color.WHITE);
		g.fillRect(240, 240, 16, 16);
		g.dispose();
		return rgba(image);
	}

	private static void label(Graphics2D g, String value, int x, int y, int w, int h, int background) {
		g.setColor(new Color(background));
		g.fillRect(x, y, w, h);
		g.setFont(new Font(Font.MONOSPACED, Font.BOLD, h - 3));
		g.setColor(new Color(0xE0D6FF));
		g.drawString(value, x + (w - g.getFontMetrics().stringWidth(value)) / 2, y + h - 4);
	}

	private static void text(Graphics2D g, String value, int x, int y, int size, int color) {
		g.setFont(new Font(Font.MONOSPACED, Font.BOLD, size));
		g.setColor(new Color(color));
		g.drawString(value, x, y);
	}

	private static byte[] rgba(BufferedImage image) {
		int w = image.getWidth(), h = image.getHeight();
		int[] argb = image.getRGB(0, 0, w, h, null, 0, w);
		byte[] out = new byte[w * h * 4];
		for (int i = 0; i < argb.length; i++) {
			out[i * 4] = (byte) (argb[i] >> 16);
			out[i * 4 + 1] = (byte) (argb[i] >> 8);
			out[i * 4 + 2] = (byte) argb[i];
			out[i * 4 + 3] = (byte) (argb[i] >>> 24);
		}
		return out;
	}
}
