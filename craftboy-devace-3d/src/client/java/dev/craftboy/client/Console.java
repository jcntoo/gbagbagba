package dev.craftboy.client;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import dev.craftboy.CraftBoyItem;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

/** Estado de la consola: encendido, menú de cartuchos, modo enfoque y botones. */
public final class Console {
	private static final float FOCUS_PITCH = 55;

	public static boolean focused;
	static int buttons;
	static float zoom, previousZoom;
	static EmuSession session;
	static List<Path> roms = List.of();
	static int selected;
	static String error = "";
	private static boolean on, returning;
	private static float returnPitch;

	public static boolean isHolding(LocalPlayer player) {
		return player.getMainHandItem().getItem() instanceof CraftBoyItem
				|| player.getOffhandItem().getItem() instanceof CraftBoyItem;
	}

	static void focus() {
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null || focused) return;
		powerOn();
		focused = true;
		returning = false;
		returnPitch = player.getXRot();
		KeyMapping.releaseAll(); // que el jugador no siga andando o usando el objeto
	}

	static void unfocus() {
		if (!focused) return;
		focused = false;
		returning = true;
		buttons = 0;
		if (session != null) session.setButtons(0);
	}

	private static void powerOn() {
		if (on) return;
		on = true;
		openMenu();
	}

	static void powerOff() {
		unfocus();
		on = false;
		session = null;
		EmuSession.stopCurrent(); // guarda la partida
	}

	private static void openMenu() {
		EmuSession.stopCurrent();
		session = null;
		error = "";
		Folders.create();
		roms = Folders.listRoms();
		selected = Math.max(0, Math.min(selected, roms.size() - 1));
	}

	static void tick(Minecraft client) {
		previousZoom = zoom;
		zoom += ((focused ? 1 : 0) - zoom) * 0.35f;
		LocalPlayer player = client.player;
		if (player == null || !player.isAlive() || !isHolding(player)) {
			if (on) powerOff();
			returning = false;
			return;
		}
		powerOn();
		if (session != null) session.paused = client.isPaused();
		if (player.hurtTime > 0) unfocus(); // si te atacan, levantas la vista
		if (focused) {
			player.setXRot(Mth.lerp(0.4f, player.getXRot(), FOCUS_PITCH));
		} else if (returning) {
			player.setXRot(Mth.lerp(0.4f, player.getXRot(), returnPitch));
			returning = Math.abs(player.getXRot() - returnPitch) > 0.5f;
		}
	}

	/** Devuelve true si la tecla es para la consola y Minecraft no debe verla. */
	public static boolean onKey(KeyEvent event, boolean down, boolean repeat) {
		// Esc y las teclas de sistema (F1, F2, F3, F11) siguen siendo de Minecraft.
		int code = event.key();
		if (code == com.mojang.blaze3d.platform.InputConstants.KEY_ESCAPE || code == com.mojang.blaze3d.platform.InputConstants.KEY_F1
				|| code == com.mojang.blaze3d.platform.InputConstants.KEY_F2 || code == com.mojang.blaze3d.platform.InputConstants.KEY_F3
				|| code == com.mojang.blaze3d.platform.InputConstants.KEY_F11) return false;

		if (CraftBoyClient.exit.matches(event)) {
			if (down) unfocus();
			return true;
		}
		if (CraftBoyClient.menu.matches(event)) {
			if (down && !repeat) openMenu();
			return true;
		}
		if (CraftBoyClient.save.matches(event)) {
			if (down && !repeat && session != null) session.quickSave();
			return true;
		}
		if (CraftBoyClient.load.matches(event)) {
			if (down && !repeat && session != null) session.quickLoad();
			return true;
		}
		for (int bit = 0; bit < CraftBoyClient.BUTTONS.length; bit++) {
			KeyMapping key = CraftBoyClient.BUTTONS[bit];
			if (key == null || !key.matches(event)) continue;
			buttons = down ? buttons | 1 << bit : buttons & ~(1 << bit);
			if (session != null) session.setButtons(buttons);
			else if (down) menuButton(bit);
		}
		return true;
	}

	private static void menuButton(int bit) {
		if (roms.isEmpty()) {
			if (bit == 8 || bit == 3) openMenu(); // vuelve a buscar ROMs
			return;
		}
		if (bit == 4) selected = Math.floorMod(selected - 1, roms.size());
		if (bit == 5) selected = Math.floorMod(selected + 1, roms.size());
		if (bit != 8 && bit != 3) return;
		if (!Files.exists(Folders.core())) {
			error = "Falta el nucleo mGBA en roms/core";
			return;
		}
		try {
			session = EmuSession.start(roms.get(selected));
			buttons = 0;
		} catch (Exception e) {
			error = String.valueOf(e.getMessage());
		}
	}
}
