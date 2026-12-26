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
		collector.submitCustomGeometry(poses, RenderTypes.entitySolid(TEXTURE), (pose, out) -> ConsoleShape.build((p, color, glow) -> {
			int lit = glow ? FULL_BRIGHT : light; // la pantalla y el piloto se ven de noche
			// Se emiten los dos sentidos para no depender del descarte de caras traseras.
			for (int i = 0; i < 4; i++) vertex(out, pose, p, i * 5, color, lit);
			for (int i = 3; i >= 0; i--) vertex(out, pose, p, i * 5, color, lit);
		}, buttons));
	}

	private static void vertex(VertexConsumer out, PoseStack.Pose pose, float[] p, int i, int color, int light) {
		out.addVertex(pose, p[i], p[i + 1], p[i + 2])
				.setColor(0xFF000000 | color)
				.setUv(p[i + 3] / 256f, p[i + 4] / 256f)
				.setOverlay(OverlayTexture.NO_OVERLAY)
				.setLight(light)
				.setNormal(0, 1, 0);
	}
}
