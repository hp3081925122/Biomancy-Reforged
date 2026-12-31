package com.github.elenterius.biomancy.client.render;

import com.github.elenterius.biomancy.BiomancyMod;
import com.github.elenterius.biomancy.init.client.ModRenderTypes;
import com.mojang.blaze3d.shaders.Uniform;
import net.minecraft.client.renderer.ShaderInstance;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import org.jspecify.annotations.Nullable;

@EventBusSubscriber(modid = BiomancyMod.MOD_ID, value = Dist.CLIENT)
public final class PartyTimeShaderHandler {

	private static int ticks = 0;
	// 仅用于判断日志状态，资源重载后不能复用旧实例的 Uniform。
	private static @Nullable ShaderInstance lastShader;
	private static boolean skipping;

	private PartyTimeShaderHandler() {}

	@SubscribeEvent
	static void onClientTick(final ClientTickEvent.Pre event) {
		ticks++;
	}

	@SubscribeEvent
	static void onRenderTick(final RenderFrameEvent.Pre event) {
		ShaderInstance shader = ModRenderTypes.getEntityCutoutPartyTimeShader();
		Uniform time = shader == null ? null : shader.getUniform("Time");
		boolean skip = time == null;
		if (shader != lastShader || skip != skipping) {
			lastShader = shader;
			skipping = skip;
			if (shader == null) {
				BiomancyMod.LOGGER.debug("Skipping Party Time update: shader not loaded.");
			}
			else if (time == null) {
				BiomancyMod.LOGGER.debug("Skipping Party Time update: Time uniform missing.");
			}
			else {
				BiomancyMod.LOGGER.debug("Bound Time uniform to the current Party Time shader.");
			}
		}
		if (time == null) return;

		float totalTicks = ticks + event.getPartialTick().getGameTimeDeltaPartialTick(true);
		float t = totalTicks * 0.05f;
		time.set(t);
	}

}
