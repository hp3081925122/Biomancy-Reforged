package com.github.elenterius.biomancy.init.client;

import com.github.elenterius.biomancy.BiomancyMod;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

import java.util.function.Function;

@EventBusSubscriber(modid = BiomancyMod.MOD_ID, value = Dist.CLIENT)
public final class ModRenderTypes {

	public static final RenderPipeline ENTITY_CUTOUT_PARTY_TIME_PIPELINE = RenderPipeline.builder(RenderPipelines.ENTITY_SNIPPET)
			.withLocation(BiomancyMod.rl("pipeline/entity_cutout_party_time"))
			.withVertexShader(BiomancyMod.rl("core/entity_cutout_party_time"))
			.withFragmentShader(BiomancyMod.rl("core/entity_cutout_party_time"))
			.withShaderDefine("ALPHA_CUTOUT", 0.1f)
			.withBindGroupLayout(BindGroupLayouts.SAMPLER1)
			.withColorTargetState(ColorTargetState.DEFAULT)
			.build();

	public static final RenderPipeline PROJECTILE_TRAIL_PIPELINE = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
			.withBindGroupLayout(BindGroupLayouts.PROJECTION)
			.withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
			.withLocation(BiomancyMod.rl("pipeline/projectile_trail"))
			.withVertexShader("core/position_color")
			.withFragmentShader("core/position_color")
			.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
			.withCull(false)
			.withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
			.withPrimitiveTopology(PrimitiveTopology.TRIANGLE_STRIP)
			// 26.2 启用了 Reverse-Z 深度缓冲，对应不写入深度的测试条件为 GREATER_THAN_OR_EQUAL
			.withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
			.build();

	private static final Function<Identifier, RenderType> ENTITY_CUTOUT_PARTY_TIME = Util.memoize(texture -> RenderType.create(
			"biomancy_entity_cutout_party_time",
			RenderSetup.builder(ENTITY_CUTOUT_PARTY_TIME_PIPELINE)
					.withTexture("Sampler0", texture)
					.useLightmap()
					.useOverlay()
					.affectsCrumbling()
					.setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
					.createRenderSetup()
	));

	public static final RenderPipeline POSITION_TEX_COLOR_PIPELINE = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
			.withBindGroupLayout(BindGroupLayouts.PROJECTION)
			.withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
			.withBindGroupLayout(BindGroupLayouts.SAMPLER0)
			.withLocation(BiomancyMod.rl("pipeline/position_tex_color"))
			.withVertexShader("core/position_tex_color")
			.withFragmentShader("core/position_tex_color")
			.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
			.withCull(false)
			.withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
			.withPrimitiveTopology(PrimitiveTopology.QUADS)
			.withDepthStencilState(DepthStencilState.DEFAULT)
			.build();

	private static final Function<Identifier, RenderType> POSITION_TEX_COLOR = Util.memoize(texture -> RenderType.create(
			"biomancy_position_tex_color",
			RenderSetup.builder(POSITION_TEX_COLOR_PIPELINE).withTexture("Sampler0", texture).createRenderSetup()
	));

	private static final Function<Identifier, RenderType> ENTITY_TRANSLUCENT_CULL = Util.memoize(texture -> RenderType.create(
			"biomancy_entity_translucent_cull",
			RenderSetup.builder(RenderPipelines.ENTITY_TRANSLUCENT_CULL)
					.withTexture("Sampler0", texture)
					.useLightmap()
					.useOverlay()
					.affectsCrumbling()
					.sortOnUpload()
					.setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
					.createRenderSetup()
	));

	public static final RenderPipeline BLOCK_PREVIEW_PIPELINE = RenderPipeline.builder(RenderPipelines.ITEM_SNIPPET)
			.withLocation(BiomancyMod.rl("pipeline/block_preview"))
			.withShaderDefine("ALPHA_CUTOUT", 0.1f)
			.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
			.withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
			.build();

	private static final RenderType BLOCK_PREVIEW = RenderType.create(
			"biomancy_block_preview",
			RenderSetup.builder(BLOCK_PREVIEW_PIPELINE)
					.withTexture("Sampler0", TextureAtlas.LOCATION_BLOCKS)
					.useLightmap()
					.useOverlay()
					.sortOnUpload()
					.createRenderSetup()
	);

	private static final RenderType PROJECTILE_TRAIL = RenderType.create(
			"biomancy_projectile_trail",
			// 26.2 StagedVertexBuffer 仅允许 QUADS 拓扑启用 sortOnUpload，TRIANGLE_STRIP 不可排序
			RenderSetup.builder(PROJECTILE_TRAIL_PIPELINE).createRenderSetup()
	);

	private ModRenderTypes() {}

	@SubscribeEvent
	public static void registerPipelines(final RegisterRenderPipelinesEvent event) {
		event.registerPipeline(ENTITY_CUTOUT_PARTY_TIME_PIPELINE);
		event.registerPipeline(PROJECTILE_TRAIL_PIPELINE);
		event.registerPipeline(POSITION_TEX_COLOR_PIPELINE);
		event.registerPipeline(BLOCK_PREVIEW_PIPELINE);
	}

	public static RenderType blockPreview() {
		return BLOCK_PREVIEW;
	}

	public static RenderType entityTranslucentCull(Identifier texture) {
		return ENTITY_TRANSLUCENT_CULL.apply(texture);
	}

	public static RenderType positionTexColor(Identifier texture) {
		return POSITION_TEX_COLOR.apply(texture);
	}

	public static RenderType getCutoutPartyTime(Identifier textureLocation) {
		return ENTITY_CUTOUT_PARTY_TIME.apply(textureLocation);
	}

	public static RenderType trail() {
		return PROJECTILE_TRAIL;
	}

}
