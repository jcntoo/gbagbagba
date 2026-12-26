package dev.craftboy.client;

import java.util.ArrayList;
import java.util.List;

/**
 * Geometría de la consola, sin nada de Minecraft. Lienzo de 440 x 230, Y hacia abajo,
 * Z negativa hacia el jugador.
 */
final class ConsoleShape {
	interface Sink {
		/** p: cuatro vértices x,y,z,u,v (u,v en píxeles del atlas de 256). */
		void quad(float[] p, int color, boolean glow);
	}

	private static final int BODY = 0x6A4CB0, RIM = 0x8E74CE, DARK = 0x241A3D, BEZEL = 0x17121F, SHOULDER = 0x8A70C8, LIT = 0xB9A4F0;

	static void build(Sink out, int buttons) {
		// Carcasa: contorno curvo y cantos biselados
		slab(out, i -> outline(i, 0, 14, 440, 228, 30, 72, 9), -12, 14, 5, BODY);
		// Gatillos curvos
		float l = on(buttons, 10) ? 6 : 0, r = on(buttons, 11) ? 6 : 0;
		slab(out, i -> outline(i, 16, 2 + l, 128, 46, 22, 6, 0), -6, 12, 4, on(buttons, 10) ? LIT : SHOULDER);
		slab(out, i -> outline(i, 312, 2 + r, 424, 46, 22, 6, 0), -6, 12, 4, on(buttons, 11) ? LIT : SHOULDER);
		// Ranura de cartucho (arriba) e interruptor deslizante (lado derecho)
		slab(out, i -> outline(i, 138, 8, 302, 26, 4, 2, 0), -2, 10, 2, DARK);
		slab(out, i -> outline(i, 434, 62, 446, 92, 4, 4, 0), -4, 6, 2, DARK);
		slab(out, i -> outline(i, 437, 66, 448, 78, 3, 3, 0), -5, 5, 1.5f, RIM);
		// Aro del marco, cristal y pantalla
		slab(out, i -> outline(i, 85, 23, 355, 219, 15, 37, 0), -13.5f, -11, 1.5f, RIM);
		slab(out, i -> outline(i, 88, 26, 352, 216, 12, 34, 0), -15, -12, 1.5f, BEZEL);
		picture(out, 100, 36, 340, 196, -15.4f, 0, 0, 240, 160, true);
		picture(out, 160, 198, 280, 214, -15.4f, 0, 164, 120, 180, false);
		// Cruceta en un hueco circular
		slab(out, i -> circle(47, 103, 40 - i), -12.6f, -11, 1, 0x5C409C);
		slab(out, i -> outline(i, 36, 69, 58, 137, 5, 5, 0), -20, -12, 2, DARK);
		slab(out, i -> outline(i, 13, 92, 81, 114, 5, 5, 0), -19.8f, -12, 2, DARK);
		slab(out, i -> circle(47, 103, 7 - i), -20.6f, -19, 0.5f, 0x17102A);
		int[][] arms = {{4, 47, 78}, {5, 47, 128}, {6, 22, 103}, {7, 72, 103}};
		for (int[] a : arms) {
			boolean down = on(buttons, a[0]);
			slab(out, i -> circle(a[1], a[2], (down ? 7 : 2.5f) - i * 0.3f), -21, -19.5f, 0.5f, down ? LIT : 0x4A3A72);
		}
		// Botones A y B, redondos, sobre una base inclinada
		slab(out, i -> capsule(372, 114, 410, 94, 23 - i), -13, -11, 1, 0x5C409C);
		button(out, 410, 94, 0, 184, on(buttons, 8));
		button(out, 372, 114, 20, 184, on(buttons, 0));
		// Start y Select
		for (int[] s : new int[][] {{3, 165}, {2, 187}}) {
			boolean down = on(buttons, s[0]);
			slab(out, i -> capsule(70, s[1], 80, s[1], 6 - i), down ? -13 : -16, -11, 1.5f, down ? LIT : DARK);
		}
		picture(out, 17, 158, 61, 172, -12.4f, 40, 184, 84, 198, false);
		picture(out, 17, 180, 61, 194, -12.4f, 90, 184, 134, 198, false);
		// Luz de encendido
		slab(out, i -> circle(372, 44, 6 - i), -13.5f, -11, 1, DARK);
		face(out, circle(372, 44, 3.5f), -13.7f, 0x6DFF6D, true);
		// Altavoz: rejilla de puntos
		for (int row = 0; row < 5; row++) {
			for (int col = 0; col < 5; col++) {
				if ((row == 0 || row == 4) && (col == 0 || col == 4)) continue;
				face(out, circle(372 + col * 11 + row * 2, 158 + row * 10 - col * 2, 3), -12.3f, 0x2E1F55, false);
			}
		}
		// Tornillos y tapa de pilas por detrás
		for (int[] s : new int[][] {{40, 50}, {400, 50}, {70, 190}, {370, 190}}) {
			face(out, circle(s[0], s[1], 5), 14.3f, 0x2E1F55, false);
		}
		face(out, outline(0, 150, 130, 290, 200, 10, 10, 0), 14.3f, 0x5A3F99, false);
	}

	private static boolean on(int mask, int bit) { return (mask >> bit & 1) != 0; }

	private static void button(Sink out, int x, int y, int u, int v, boolean down) {
		float front = down ? -16 : -21;
		slab(out, i -> circle(x, y, 16 - i), front, -12, 4, down ? SHOULDER : DARK);
		picture(out, x - 8, y - 8, x + 8, y + 8, front - 0.3f, u, v, u + 16, v + 16, false);
	}

	// ---- Contornos 2D (lista de puntos {x, y}) ----

	private interface Outline { List<float[]> at(float inset); }

	private static List<float[]> outline(float inset, float x0, float y0, float x1, float y1, float top, float bottom, float bulge) {
		x0 += inset; y0 += inset; x1 -= inset; y1 -= inset;
		float t = Math.max(1, top - inset), b = Math.max(1, bottom - inset);
		List<float[]> p = new ArrayList<>();
		arc(p, x0 + t, y0 + t, t, 180, 270);
		arc(p, x1 - t, y0 + t, t, 270, 360);
		arc(p, x1 - b, y1 - b, b, 0, 90);
		for (int i = 1; i < 10; i++) { // borde inferior ligeramente abombado
			float f = i / 10f;
			p.add(new float[] {x1 - b + (x0 - x1 + 2 * b) * f, y1 + bulge * (float) Math.sin(Math.PI * f)});
		}
		arc(p, x0 + b, y1 - b, b, 90, 180);
		return p;
	}

	private static List<float[]> circle(float x, float y, float radius) {
		List<float[]> p = new ArrayList<>();
		for (int i = 0; i < 18; i++) arc(p, x, y, radius, i * 20, i * 20);
		return p;
	}

	private static List<float[]> capsule(float ax, float ay, float bx, float by, float radius) {
		List<float[]> p = new ArrayList<>();
		double a = Math.toDegrees(Math.atan2(by - ay, bx - ax));
		arc(p, bx, by, radius, a - 90, a + 90);
		arc(p, ax, ay, radius, a + 90, a + 270);
		return p;
	}

	private static void arc(List<float[]> p, float cx, float cy, float radius, double from, double to) {
		int steps = from == to ? 0 : 7;
		for (int i = 0; i <= steps; i++) {
			double a = Math.toRadians(from + (to - from) * i / Math.max(1, steps));
			p.add(new float[] {cx + radius * (float) Math.cos(a), cy + radius * (float) Math.sin(a)});
		}
	}

	// ---- Volúmenes ----

	/** Prisma con bisel delantero y trasero. */
	private static void slab(Sink out, Outline shape, float front, float back, float bevel, int color) {
		List<float[]> outer = shape.at(0), inner = shape.at(bevel);
		float depth = Math.min(bevel, (back - front) / 2);
		face(out, inner, front, color, false);
		ring(out, inner, front, outer, front + depth, color, -0.7f);
		ring(out, outer, front + depth, outer, back - depth, color, 0);
		ring(out, outer, back - depth, inner, back, color, 0.7f);
		face(out, inner, back, shade(color, 0.7f), false);
	}

	private static void face(Sink out, List<float[]> shape, float z, int color, boolean glow) {
		float cx = 0, cy = 0;
		for (float[] q : shape) { cx += q[0] / shape.size(); cy += q[1] / shape.size(); }
		for (int i = 0; i < shape.size(); i++) {
			float[] a = shape.get(i), b = shape.get((i + 1) % shape.size());
			out.quad(new float[] {cx, cy, z, 248, 248, a[0], a[1], z, 248, 248, b[0], b[1], z, 248, 248, b[0], b[1], z, 248, 248}, color, glow);
		}
	}

	/** Banda entre dos contornos, sombreada según hacia dónde mira (luz desde arriba a la izquierda). */
	private static void ring(Sink out, List<float[]> a, float za, List<float[]> b, float zb, int color, float nz) {
		int n = a.size();
		for (int i = 0; i < n; i++) {
			float[] a0 = a.get(i), a1 = a.get((i + 1) % n), b0 = b.get(i), b1 = b.get((i + 1) % n);
			float dx = b1[0] + a1[0] - b0[0] - a0[0], dy = b1[1] + a1[1] - b0[1] - a0[1];
			float len = (float) Math.hypot(dx, dy) + 0.001f, side = (float) Math.sqrt(1 - nz * nz);
			float nx = dy / len * side, ny = -dx / len * side;
			float light = -0.35f * nx - 0.75f * ny - 0.56f * nz;
			float factor = Math.max(0.5f, Math.min(1.35f, 1 + 0.45f * (light - 0.56f)));
			out.quad(new float[] {a0[0], a0[1], za, 248, 248, b0[0], b0[1], zb, 248, 248, b1[0], b1[1], zb, 248, 248, a1[0], a1[1], za, 248, 248},
					shade(color, factor), false);
		}
	}

	private static void picture(Sink out, float x0, float y0, float x1, float y1, float z, float u0, float v0, float u1, float v1, boolean glow) {
		out.quad(new float[] {x0, y0, z, u0, v0, x0, y1, z, u0, v1, x1, y1, z, u1, v1, x1, y0, z, u1, v0}, 0xFFFFFF, glow);
	}

	private static int shade(int color, float factor) {
		int r = Math.min(255, (int) ((color >> 16 & 255) * factor));
		int g = Math.min(255, (int) ((color >> 8 & 255) * factor));
		int b = Math.min(255, (int) ((color & 255) * factor));
		return r << 16 | g << 8 | b;
	}
}
