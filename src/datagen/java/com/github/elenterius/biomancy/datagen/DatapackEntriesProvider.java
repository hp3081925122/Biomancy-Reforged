package com.github.elenterius.biomancy.datagen;

import com.github.elenterius.biomancy.BiomancyMod;
import com.github.elenterius.biomancy.init.ModBannerPatterns;
import com.github.elenterius.biomancy.init.ModDamageTypes;
import com.github.elenterius.biomancy.init.ModEnchantments;
import com.github.elenterius.biomancy.init.ModPaintings;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.registries.RegistryPatchGenerator;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.registries.DataPackRegistriesHooks;

import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class DatapackEntriesProvider extends DatapackBuiltinEntriesProvider {

	private static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
			.add(Registries.DAMAGE_TYPE, ModDamageTypes::bootstrap)
			.add(Registries.PAINTING_VARIANT, ModPaintings::bootstrap)
			.add(Registries.BANNER_PATTERN, ModBannerPatterns::bootstrap)
			.add(Registries.ENCHANTMENT, ModEnchantments::bootstrap);

	public DatapackEntriesProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, "world", DataPackRegistriesHooks.getWorldRegistriesWithDimensions().toList(), RegistryPatchGenerator.createWorldLookup(registries, BUILDER), Set.of(BiomancyMod.MOD_ID));
	}

	@Override
	public String getName() {
		return "Biomancy's Datapack Entries";
	}

}
