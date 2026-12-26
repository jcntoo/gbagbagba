package dev.craftboy.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.craftboy.CraftBoyItem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;

/** Sostiene la consola igual que se sostiene un mapa. */
public final class HandRenderer {
	/** Súbelo si las manos quedan por encima de la consola; bájalo si la consola flota. */
	private static final float HOLD_DROP = 0.17f;

	/** Devuelve true si ha dibujado la consola en lugar del objeto normal. */
	public static boolean render(PlayerRenderState playerState, PoseStack poses, SubmitNodeCollector collector, InteractionHand hand) {
		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;
		if (player == null || !(player.getItemInHand(hand).getItem() instanceof CraftBoyItem)) return false;
		// Con dos consolas solo se enciende la principal.
		if (hand == InteractionHand.OFF_HAND && player.getMainHandItem().getItem() instanceof CraftBoyItem) return true;
		AvatarRenderState avatar = playerState.avatarRenderState;
		if (avatar == null) return true;

		float partial = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(true);
		float zoom = Mth.lerp(partial, Console.previousZoom, Console.zoom);
		int light = avatar.lightCoords;
		boolean twoHands = hand == InteractionHand.MAIN_HAND && player.getOffhandItem().isEmpty();

		poses.pushPose();
		if (twoHands) {
			float t = Math.clamp(1 - player.getViewXRot(partial) / 45f + 0.1f, 0f, 1f);
			float tilt = -Mth.cos(t * Mth.PI) * 0.5f + 0.5f;
			poses.translate(0, 0.04f - tilt * 0.5f + zoom * 0.1f, -0.72f + zoom * 0.1f);
			poses.rotateDegrees(Axis.XP, tilt * -85);
			if (!avatar.isInvisible) {
				poses.pushPose();
				poses.rotateDegrees(Axis.YP, 90);
				arm(poses, collector, light, avatar, HumanoidArm.RIGHT);
				arm(poses, collector, light, avatar, HumanoidArm.LEFT);
				poses.popPose();
			}
		} else {
			boolean right = (hand == InteractionHand.MAIN_HAND) == (player.getMainArm() == HumanoidArm.RIGHT);
			float side = right ? 1 : -1;
			poses.translate(side * 0.42f * (1 - zoom), -0.3f * (1 - zoom), -0.72f);
		}
		if (twoHands) poses.translate(0, -HOLD_DROP, 0); // baja solo la consola, hasta las manos
		poses.rotateDegrees(Axis.XP, 180);
		float size = (twoHands ? 0.77f : 0.42f + 0.3f * zoom) / 440f;
		poses.scale(size, size, size);
		poses.translate(-220, -115, 0);
		ConsoleModel.submit(poses, collector, light);
		poses.popPose();
		return true;
	}

	/** Las mismas transformaciones que usa el juego para las manos del mapa. */
	private static void arm(PoseStack poses, SubmitNodeCollector collector, int light, AvatarRenderState avatar, HumanoidArm arm) {
		AvatarRenderer<?> renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(avatar);
		float side = arm == HumanoidArm.RIGHT ? 1 : -1;
		poses.pushPose();
		poses.rotateDegrees(Axis.YP, 92);
		poses.rotateDegrees(Axis.XP, 45);
		poses.rotateDegrees(Axis.ZP, side * -41);
		poses.translate(side * 0.3f, -1.1f, 0.45f);
		if (arm == HumanoidArm.RIGHT) {
			renderer.submitRightHand(poses, collector, light, avatar.skin.body().texturePath(), avatar.showRightSleeve);
		} else {
			renderer.submitLeftHand(poses, collector, light, avatar.skin.body().texturePath(), avatar.showLeftSleeve);
		}
		poses.popPose();
	}
}
