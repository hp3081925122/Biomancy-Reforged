package com.github.elenterius.biomancy.datagen.tags;

import com.github.elenterius.biomancy.BiomancyMod;
import com.github.elenterius.biomancy.init.ModMobEffects;
import com.github.elenterius.biomancy.init.tags.ModMobEffectTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import org.apache.commons.lang3.StringUtils;
import org.jspecify.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class ModMobEffectTagsProvider extends TagsProvider<MobEffect> {

	public ModMobEffectTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
		super(output, Registries.MOB_EFFECT, lookupProvider, BiomancyMod.MOD_ID);
	}

	private EnhancedTagAppender<MobEffect> enhancedTag(TagKey<MobEffect> tag) {
		return new EnhancedTagAppender<>(tag(tag), getOrCreateRawBuilder(tag), BuiltInRegistries.MOB_EFFECT, modId);
	}

	private static TagKey<MobEffect> neoforgeTag(String path) {
		return TagKey.create(Registries.MOB_EFFECT, Identifier.fromNamespaceAndPath("neoforge", path));
	}

	@Override
	public String getName() {
		return StringUtils.capitalize(modId) + " " + super.getName();
	}

	@Override
	protected void addTags(HolderLookup.Provider pProvider) {
		addBiomancyTags();

		enhancedTag(neoforgeTag("is_poison")).add(ModMobEffects.TOXIN.get());

		enhancedTag(ModMobEffectTags.C_IS_ACID).add(
				ModMobEffects.CORROSIVE.get()
		);
	}

	private void addBiomancyTags() {
		enhancedTag(ModMobEffectTags.NOT_REMOVABLE_WITH_CLEANSING_SERUM).add(
				ModMobEffects.ESSENCE_ANEMIA.get(),
				ModMobEffects.WITHDRAWAL.get()
		);

		enhancedTag(ModMobEffectTags.CRADLE_LIFE_ENERGY_SOURCE).add(
				MobEffects.INSTANT_HEALTH.value(),
				MobEffects.REGENERATION.value(),
				MobEffects.HEALTH_BOOST.value(),
				MobEffects.ABSORPTION.value()
		);

		enhancedTag(ModMobEffectTags.CRADLE_DISEASE_SOURCE).add(
				MobEffects.WEAKNESS.value(),
				MobEffects.WITHER.value(),
				MobEffects.POISON.value(),
				ModMobEffects.BLEED.get()
		);

		enhancedTag(ModMobEffectTags.CRADLE_SUCCESS_SOURCE).add(
				MobEffects.LUCK.value(),
				MobEffects.SATURATION.value(),
				ModMobEffects.LIBIDO.get()
		);

		enhancedTag(ModMobEffectTags.CRADLE_HOSTILITY_SOURCE).add(
				MobEffects.HUNGER.value(),
				MobEffects.NAUSEA.value(),
				MobEffects.BLINDNESS.value(),
				MobEffects.INSTANT_DAMAGE.value(),
				MobEffects.WITHER.value(),
				MobEffects.POISON.value(),
				ModMobEffects.BLEED.get()
		);

		enhancedTag(ModMobEffectTags.CRADLE_ANOMALY_SOURCE).add(
				MobEffects.BAD_OMEN.value(),
				MobEffects.DARKNESS.value(),
				ModMobEffects.CORROSIVE.get(),
				ModMobEffects.PRIMORDIAL_INFESTATION.get()
		);
	}

}
