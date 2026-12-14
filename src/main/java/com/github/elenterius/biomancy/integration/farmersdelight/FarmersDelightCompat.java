package com.github.elenterius.biomancy.integration.farmersdelight;

import com.github.elenterius.biomancy.BiomancyMod;
import com.github.elenterius.biomancy.api.tribute.SimpleTribute;
import com.github.elenterius.biomancy.api.tribute.Tribute;
import com.github.elenterius.biomancy.api.tribute.Tributes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.Objects;

public final class FarmersDelightCompat {

	private FarmersDelightCompat() {}

	public static void onPostSetup() {
		Tributes.register(getItem("melon_juice"), SimpleTribute.builder().lifeEnergy(10).build());

		// 在 CommonSetup 阶段物品默认组件尚未绑定，直接按 Item 查询避免调用 getDefaultInstance()
		Tribute milkBucketTribute = Tributes.getTribute(Items.MILK_BUCKET);
		Tribute milkBottleTribute = SimpleTribute.builder()
				.biomass(milkBucketTribute.biomass() / 4)
				.lifeEnergy(milkBucketTribute.lifeEnergy() / 4)
				.successModifier(milkBucketTribute.successModifier() / 4)
				.diseaseModifier(milkBucketTribute.diseaseModifier() / 4)
				.hostileModifier(milkBucketTribute.hostileModifier() / 4)
				.anomalyModifier(milkBucketTribute.anomalyModifier() / 4)
				.build();
		Tributes.register(getItem("milk_bottle"), milkBottleTribute);

		Tribute hotCocoaTribute = SimpleTribute.builder()
				.biomass(milkBucketTribute.biomass() / 4)
				.lifeEnergy(milkBucketTribute.lifeEnergy() / 4)
				.successModifier(milkBucketTribute.successModifier() / 4)
				.diseaseModifier(milkBucketTribute.diseaseModifier() / 4)
				.hostileModifier(milkBucketTribute.hostileModifier() / 4 - 80)
				.anomalyModifier(milkBucketTribute.anomalyModifier() / 4)
				.build();
		Tributes.register(getItem("hot_cocoa"), hotCocoaTribute);
		BiomancyMod.LOGGER.debug("Registered Farmer's Delight tributes without constructing ItemStack during common setup");
	}

	private static Block getBlock(String name) {
		Identifier id = Identifier.fromNamespaceAndPath("farmersdelight", name);
		return Objects.requireNonNull(BuiltInRegistries.BLOCK.getValue(id));
	}

	private static Item getItem(String name) {
		Identifier id = Identifier.fromNamespaceAndPath("farmersdelight", name);
		return Objects.requireNonNull(BuiltInRegistries.ITEM.getValue(id));
	}

}
