package com.github.elenterius.biomancy.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.DataMapProvider;

import java.util.concurrent.CompletableFuture;

public class ModDataMapProvider extends DataMapProvider {

	public ModDataMapProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
		super(packOutput, lookupProvider);
	}

	@Override
	protected void gather(HolderLookup.Provider provider) {
		// 26.3 已将原版堆肥几率迁移至 DataComponents.COMPOSTABLE 与 context_int_provider 注册表，
		// ORGANIC_MATTER 的 25% 堆肥几率已在 ModItems 与 data/biomancy/context_int_provider/compostable/organic_matter.json 中配置
	}

}
