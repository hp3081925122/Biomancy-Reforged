package com.github.elenterius.biomancy.datagen.tags;

import com.github.elenterius.biomancy.BiomancyMod;
import com.github.elenterius.biomancy.init.ModEntityTypes;
import com.github.elenterius.biomancy.init.tags.ModEntityTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import org.apache.commons.lang3.StringUtils;
import org.jspecify.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class ModEntityTypeTagsProvider extends EntityTypeTagsProvider {

	public ModEntityTypeTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
		super(output, lookupProvider, BiomancyMod.MOD_ID);
	}

	protected EnhancedTagAppender<EntityType<?>> createTag(TagKey<EntityType<?>> tag) {
		return new EnhancedTagAppender<>(tag(tag), getOrCreateRawBuilder(tag), BuiltInRegistries.ENTITY_TYPE, modId);
	}

	@Override
	protected void addTags(HolderLookup.Provider provider) {
		addBiomancyTags();
		addMinecraftTags();
		addForgeTags();
		addConventionalTags();
	}

	private void addBiomancyTags() {
		createTag(ModEntityTags.NOT_CLONEABLE)
				.addTag(ModEntityTags.C_BOSSES)
				.addTag(ModEntityTags.C_GOLEMS);

		createTag(ModEntityTags.CAPTURING_BY_CHRYSALIS_NOT_ALLOWED)
				.addTag(ModEntityTags.C_BOSSES)
				.add(EntityTypes.WARDEN, EntityTypes.ELDER_GUARDIAN, EntityTypes.GIANT);

		createTag(ModEntityTags.RESIZING_NOT_ALLOWED);

		createTag(ModEntityTags.FLESHKIN).add(
				ModEntityTypes.FLESH_BLOB.get(), ModEntityTypes.HUNGRY_FLESH_BLOB.get(), ModEntityTypes.LEGACY_FLESH_BLOB.get(),
				ModEntityTypes.PRIMORDIAL_FLESH_BLOB.get(), ModEntityTypes.PRIMORDIAL_HUNGRY_FLESH_BLOB.get(),
				ModEntityTypes.FLESH_COW.get(), ModEntityTypes.FLESH_SHEEP.get(), ModEntityTypes.FLESH_PIG.get(), ModEntityTypes.FLESH_CHICKEN.get()
		);

		createTag(ModEntityTags.FLESHKIN_IGNORES)
				.addTag(
						ModEntityTags.FLESHKIN
				);

		createTag(EntityTypeTags.FALL_DAMAGE_IMMUNE).add(
				ModEntityTypes.FLESH_CHICKEN.get()
		);

		createTag(EntityTypeTags.DISMOUNTS_UNDERWATER).add(
				ModEntityTypes.FLESH_CHICKEN.get()
		);
	}

	private void addMinecraftTags() {

	}

	private void addForgeTags() {

	}

	private void addConventionalTags() {
		createTag(ModEntityTags.C_BOSSES)
				.add(EntityTypes.WITHER, EntityTypes.ENDER_DRAGON);

		createTag(ModEntityTags.C_GOLEMS)
				.add(EntityTypes.IRON_GOLEM, EntityTypes.SNOW_GOLEM)
				.addOptional("strawgolem:strawgolem", "strawgolem:strawnggolem");
	}

	@Override
	public String getName() {
		return StringUtils.capitalize(modId) + " " + super.getName();
	}

}
