package dev.craftboy.client;

import java.nio.ByteBuffer;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.textures.FilterMode;
import dev.craftboy.CraftBoyMod;
import org.lwjgl.system.MemoryUtil;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;

/**
 * La consola en 3D. Coordenadas: 440 x 230, con la Y hacia abajo;
 * la Z negativa apunta hacia el jugador.
 */
final class ConsoleModel {
	private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(CraftBoyMod.ID, "console");
	private static final int FULL_BRIGHT = 0xF000F0;
	private static TextureResources texture;
	private static ByteBuffer upload;
	private static final byte[] frame = new byte[240 * 160 * 4];

	private static void updateScreen() {
		if (texture == null) {
			texture = TextureResources.from2dImage(TEXTURE::toString, new NativeImage(256, 256, true),
					RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
			Minecraft.getInstance().getTextureManager().registerProvider(TEXTURE, new ExternalTextureProvider(texture));
			upload = MemoryUtil.memAlloc(256 * 256 * 4);
			write(ScreenPainter.atlas(), 256, 256);
		}
		if (Console.session != null) {
			Console.session.copyFrame(frame);
			write(frame, 240, 160);
		} else {
			write(ScreenPainter.menu(Console.roms, Console.selected, Console.error), 240, 160);
		}
	}

	private static void write(byte[] pixels, int w, int h) {
		upload.clear();
		upload.put(pixels).flip();
		RenderSystem.getDevice().createCommandEncoder()
				.writeToTexture(texture.textureView().texture(), upload, 0, 0, 0, 0, w, h);
	}

	static void submit(PoseStack poses, SubmitNodeCollector collector, int light) {
		updateScreen();
		int buttons = Console.buttons;
		collector.submitCustomGeometry(poses, RenderTypes.entitySolid(TEXTURE), (pose, out) -> {
			// Carcasa con esquinas escalonadas
			box(out, pose, 0, 40, 440, 200, -10, 14, 0x5A3F99, light);
			box(out, pose, 12, 24, 428, 218, -12, 14, 0x6A4CB0, light);
			box(out, pose, 30, 14, 410, 230, -11, 13, 0x6A4CB0, light);
			// Gatillos
			box(out, pose, 24, bit(buttons, 10) ? 6 : 0, 110, 22, -4, 12, bit(buttons, 10) ? 0xB9A4F0 : 0x8A70C8, light);
			box(out, pose, 330, bit(buttons, 11) ? 6 : 0, 416, 22, -4, 12, bit(buttons, 11) ? 0xB9A4F0 : 0x8A70C8, light);
			// Marco y pantalla (la pantalla se ve igual de noche)
			box(out, pose, 90, 26, 350, 214, -17, -12, 0x17121F, light);
			quad(out, pose, 100, 36, 340, 196, -17.6f, 0, 0, 240, 160, 0xFFFFFF, FULL_BRIGHT);
			quad(out, pose, 160, 198, 280, 214, -17.6f, 0, 164, 120, 180, 0xFFFFFF, light);
			// Cruceta
			box(out, pose, 36, 70, 58, 136, -19, -12, 0x241A3D, light);
			box(out, pose, 14, 92, 80, 114, -18.8f, -12, 0x241A3D, light);
			if (bit(buttons, 4)) box(out, pose, 36, 70, 58, 92, -20, -19, 0x8A70C8, light);
			if (bit(buttons, 5)) box(out, pose, 36, 114, 58, 136, -20, -19, 0x8A70C8, light);
			if (bit(buttons, 6)) box(out, pose, 14, 92, 36, 114, -20, -19, 0x8A70C8, light);
			if (bit(buttons, 7)) box(out, pose, 58, 92, 80, 114, -20, -19, 0x8A70C8, light);
			// A y B
			round(out, pose, 394, 80, 30, bit(buttons, 8), light);
			label(out, pose, 401, 87, 16, 16, 0, 184, light, bit(buttons, 8));
			round(out, pose, 357, 100, 30, bit(buttons, 0), light);
			label(out, pose, 364, 107, 16, 16, 20, 184, light, bit(buttons, 0));
			// Start y Select
			box(out, pose, 66, 160, 84, 170, bit(buttons, 3) ? -13 : -16, -12, 0x241A3D, light);
			box(out, pose, 66, 182, 84, 192, bit(buttons, 2) ? -13 : -16, -12, 0x241A3D, light);
			quad(out, pose, 18, 158, 62, 172, -12.4f, 40, 184, 84, 198, 0xFFFFFF, light);
			quad(out, pose, 18, 180, 62, 194, -12.4f, 90, 184, 134, 198, 0xFFFFFF, light);
			// Luz de encendido y altavoz
			box(out, pose, 368, 40, 376, 48, -14, -12, 0x6DFF6D, FULL_BRIGHT);
			for (int i = 0; i < 5; i++) box(out, pose, 368 + i * 10, 172 - i * 4, 373 + i * 10, 204 - i * 4, -13, -12, 0x3B2870, light);
		});
	}

	private static boolean bit(int mask, int bit) { return (mask >> bit & 1) != 0; }

	private static void round(VertexConsumer out, PoseStack.Pose pose, float x, float y, float size, boolean down, int light) {
		float z = down ? -15 : -20;
		int color = down ? 0x8A70C8 : 0x241A3D;
		box(out, pose, x + 6, y, x + size - 6, y + size, z, -12, color, light);
		box(out, pose, x, y + 6, x + size, y + size - 6, z + 0.2f, -12, color, light);
	}

	private static void label(VertexConsumer out, PoseStack.Pose pose, float x, float y, float w, float h, int u, int v, int light, boolean down) {
		quad(out, pose, x, y, x + w, y + h, down ? -15.6f : -20.6f, u, v, u + w, v + h, 0xFFFFFF, light);
	}

	/** Caja de un color: cara frontal y los cuatro lados, cada uno con su sombra, y la trasera. */
	private static void box(VertexConsumer out, PoseStack.Pose pose, float x0, float y0, float x1, float y1, float front, float back, int color, int light) {
		face(out, pose, color, light, x0, y0, front, x0, y1, front, x1, y1, front, x1, y0, front);
		face(out, pose, shade(color, 0.6f), light, x0, y0, back, x1, y0, back, x1, y1, back, x0, y1, back);
		face(out, pose, shade(color, 1.2f), light, x0, y0, back, x0, y0, front, x1, y0, front, x1, y0, back);
		face(out, pose, shade(color, 0.55f), light, x0, y1, front, x0, y1, back, x1, y1, back, x1, y1, front);
		face(out, pose, shade(color, 0.75f), light, x0, y0, back, x0, y1, back, x0, y1, front, x0, y0, front);
		face(out, pose, shade(color, 0.75f), light, x1, y0, front, x1, y1, front, x1, y1, back, x1, y0, back);
	}

	private static int shade(int color, float factor) {
		int r = Math.min(255, (int) ((color >> 16 & 255) * factor));
		int g = Math.min(255, (int) ((color >> 8 & 255) * factor));
		int b = Math.min(255, (int) ((color & 255) * factor));
		return r << 16 | g << 8 | b;
	}

	private static void face(VertexConsumer out, PoseStack.Pose pose, int color, int light, float... p) {
		// Se emiten los dos sentidos para no depender del descarte de caras traseras.
		for (int i = 0; i < 4; i++) vertex(out, pose, p[i * 3], p[i * 3 + 1], p[i * 3 + 2], 248, 248, color, light);
		for (int i = 3; i >= 0; i--) vertex(out, pose, p[i * 3], p[i * 3 + 1], p[i * 3 + 2], 248, 248, color, light);
	}

	private static void quad(VertexConsumer out, PoseStack.Pose pose, float x0, float y0, float x1, float y1, float z,
			float u0, float v0, float u1, float v1, int color, int light) {
		float[][] c = {{x0, y0, u0, v0}, {x0, y1, u0, v1}, {x1, y1, u1, v1}, {x1, y0, u1, v0}};
		for (int i = 0; i < 4; i++) vertex(out, pose, c[i][0], c[i][1], z, c[i][2], c[i][3], color, light);
		for (int i = 3; i >= 0; i--) vertex(out, pose, c[i][0], c[i][1], z, c[i][2], c[i][3], color, light);
	}

	private static void vertex(VertexConsumer out, PoseStack.Pose pose, float x, float y, float z, float u, float v, int color, int light) {
		out.addVertex(pose, x, y, z)
				.setColor(0xFF000000 | color)
				.setUv(u / 256f, v / 256f)
				.setOverlay(OverlayTexture.NO_OVERLAY)
				.setLight(light)
				.setNormal(0, 1, 0);
	}
}
