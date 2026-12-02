package com.github.elenterius.biomancy.client.extensions;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.fluid.FluidTintSources;
import org.joml.Vector4f;

public class TintedFluidTypeExtensions implements IClientFluidTypeExtensions {

	protected static final Identifier STILL_TEXTURE = Identifier.withDefaultNamespace("block/water_still");
	protected static final Identifier FLOWING_TEXTURE = Identifier.withDefaultNamespace("block/water_flow");
	protected static final Identifier OVERLAY_TEXTURE = Identifier.withDefaultNamespace("block/water_overlay");
	protected static final Identifier INSIDE_FLUID_TEXTURE = Identifier.withDefaultNamespace("textures/block/water_overlay.png");

	protected final int colorARGB;

	public TintedFluidTypeExtensions(int colorARGB) {
		this.colorARGB = colorARGB;
	}

	public static FluidModel.Unbaked createFluidModel(int colorARGB) {
		return new FluidModel.Unbaked(new Material(STILL_TEXTURE), new Material(FLOWING_TEXTURE), new Material(OVERLAY_TEXTURE), FluidTintSources.constant(colorARGB));
	}

	@Override
	public void modifyFogColor(Camera camera, float partialTick, ClientLevel level, int renderDistance, float darkenWorldAmount, Vector4f fluidFogColor) {
		float red = (ARGB.red(colorARGB) / 255f) * fluidFogColor.x();
		float green = (ARGB.green(colorARGB) / 255f) * fluidFogColor.y();
		float blue = (ARGB.blue(colorARGB) / 255f) * fluidFogColor.z();
		fluidFogColor.set(red, green, blue, fluidFogColor.w());
	}

	@Override
	public Identifier getRenderOverlayTexture(Minecraft mc) {
		return INSIDE_FLUID_TEXTURE;
	}

	@Override
	public void extractOverlay(Minecraft minecraft, LocalPlayer player, PlayerRenderState playerRenderState, BlockPos eyePos, float brightness) {
		// 26.3 通过 PlayerRenderState 提取染色流体视角覆盖层，完整保留 0.5 透明度与光照调制
		float red = (ARGB.red(colorARGB) / 255f) * brightness;
		float green = (ARGB.green(colorARGB) / 255f) * brightness;
		float blue = (ARGB.blue(colorARGB) / 255f) * brightness;
		int color = ARGB.colorFromFloat(0.5f, red, green, blue);
		PlayerRenderState.WaterOverlay overlay = new PlayerRenderState.WaterOverlay(color, -player.getYRot() / 64f, player.getXRot() / 64f);
		playerRenderState.customFluidOverlayRenderer = (_, _, submitNodeCollector, poseStack, _, _, _) -> {
			ScreenEffectRenderer.submitFluid(overlay, poseStack, submitNodeCollector, INSIDE_FLUID_TEXTURE);
			return true;
		};
	}

}
