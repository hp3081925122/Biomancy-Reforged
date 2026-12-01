package com.github.elenterius.biomancy.datagen.recipes;

import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import java.util.function.Supplier;
import com.github.elenterius.biomancy.BiomancyMod;
import com.github.elenterius.biomancy.crafting.recipe.AcolyteHelmetUpgradeRecipe;
import com.github.elenterius.biomancy.crafting.recipe.BiometricMembraneRecipe;
import com.github.elenterius.biomancy.crafting.recipe.CradleCleansingRecipe;
import com.github.elenterius.biomancy.crafting.recipe.PlayerHeadRecipe;
import com.github.elenterius.biomancy.datagen.recipes.builder.FinishedRecipe;
import com.github.elenterius.biomancy.datagen.recipes.builder.FinishedRecipeOutput;
import com.github.elenterius.biomancy.datagen.recipes.builder.WorkbenchRecipeBuilder;
import com.github.elenterius.biomancy.init.ModItems;
import com.github.elenterius.biomancy.init.tags.ModItemTags;
import com.github.elenterius.biomancy.item.SimpleBlockItem;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.data.recipes.SingleItemRecipeBuilder;
import net.minecraft.data.recipes.SpecialRecipeBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.Tags;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.function.Consumer;
import java.util.function.Function;

public class VanillaRecipeProvider {

	protected static String hasName(ItemLike itemLike) {
		return "has_" + getItemName(itemLike);
	}

	protected static Criterion<InventoryChangeTrigger.TriggerInstance> has(ItemLike itemLike) {
		return InventoryChangeTrigger.TriggerInstance.hasItems(itemLike);
	}

	protected static String getItemName(ItemLike itemLike) {
		Identifier key = BuiltInRegistries.ITEM.getKey(itemLike.asItem());
		return key != null ? key.getPath() : "unknown";
	}

	protected void buildRecipes(Consumer<FinishedRecipe> consumer) {
		buildPrimaryRecipes(consumer);
		buildFleshBlockRecipes(consumer);
		buildGellingAgentRecipes(consumer);
		buildFoodRecipes(consumer);
		buildMiscRecipes(consumer);

		special(consumer, ModItems.BIOMETRIC_MEMBRANE.get(), () -> BiometricMembraneRecipe.INSTANCE);
		special(consumer, Items.PLAYER_HEAD, () -> PlayerHeadRecipe.INSTANCE);
		special(consumer, ModItems.PRIMORDIAL_CRADLE.get(), () -> CradleCleansingRecipe.INSTANCE);
		special(consumer, ModItems.ACOLYTE_ARMOR_HELMET.get(), () -> AcolyteHelmetUpgradeRecipe.INSTANCE);
	}

	private void buildPrimaryRecipes(Consumer<FinishedRecipe> consumer) {
		WorkbenchRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PRIMORDIAL_CORE.get())
				.pattern("PFB")
				.pattern("#E#")
				.pattern("CFM")
				.define('B', Items.BEEF)
				.define('P', Items.PORKCHOP)
				.define('M', Items.MUTTON)
				.define('C', Items.CHICKEN)
				.define('F', Items.ROTTEN_FLESH)
				.define('E', Items.SPIDER_EYE)
				.define('#', Items.ENDER_PEARL)
				.unlockedBy(ModItems.PRIMORDIAL_CORE.get()).save(consumer);

		WorkbenchRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.DESPOIL_SICKLE.get())
				.define('B', Tags.Items.BONES)
				.define('M', ModItemTags.FRESH_RAW_MEATS)
				.pattern("BBM")
				.pattern(" MB")
				.pattern(" BM")
				.unlockedBy(ModItems.PRIMORDIAL_CORE.get()).save(consumer);

		WorkbenchRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PRIMORDIAL_CRADLE.get())
				.define('E', ModItems.PRIMORDIAL_CORE.get())
				.define('M', ModItemTags.FRESH_RAW_MEATS)
				.define('F', ModItemTags.C_FANGS)
				.pattern("F F")
				.pattern("MEM")
				.pattern("MMM")
				.unlockedBy(ModItems.PRIMORDIAL_CORE.get()).save(consumer);

		WorkbenchRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.DECOMPOSER.get())
				.define('M', ModItemTags.FRESH_RAW_MEATS)
				.define('F', ModItemTags.C_FANGS)
				.define('G', ModItems.GENERIC_MOB_GLAND.get())
				.define('E', ModItems.LIVING_FLESH.get())
				.pattern("F F")
				.pattern("MGM")
				.pattern("MEM")
				.unlockedBy(ModItems.LIVING_FLESH.get()).save(consumer);

		WorkbenchRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BIO_FORGE.get())
				.define('S', Items.SLIME_BALL)
				.define('M', ModItemTags.FRESH_RAW_MEATS)
				.define('C', ModItemTags.C_CLAWS)
				.define('E', ModItems.LIVING_FLESH.get())
				.pattern("C C")
				.pattern("MSM")
				.pattern("MEM")
				.unlockedBy(ModItems.LIVING_FLESH.get()).save(consumer);

		WorkbenchRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.FLESH_DOOR.get())
				.requires(ModItems.FULL_FLESH_DOOR.get())
				.unlockedBy(ModItems.FULL_FLESH_DOOR.get())
				.save(consumer, getConversionRecipeId(ModItems.FLESH_DOOR.get(), ModItems.FULL_FLESH_DOOR.get()));

		WorkbenchRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.FULL_FLESH_DOOR.get())
				.requires(ModItems.FLESH_DOOR.get())
				.unlockedBy(ModItems.FLESH_DOOR.get())
				.save(consumer, getConversionRecipeId(ModItems.FULL_FLESH_DOOR.get(), ModItems.FLESH_DOOR.get()));

		WorkbenchRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.PRIMORDIAL_BIO_LANTERN.get())
				.define('B', ModItems.BLOOMBERRY.get())
				.define('V', ModItems.MALIGNANT_FLESH_VEINS.get())
				.define('C', ModItems.TENDON_CHAIN.get())
				.pattern(" C ")
				.pattern("VBV")
				.pattern(" V ")
				.unlockedBy(ModItems.BLOOMBERRY.get())
				.save(consumer);

		WorkbenchRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BLOOMLIGHT.get(), 4)
				.define('B', ModItems.BLOOMBERRY.get())
				.define('V', ModItems.MALIGNANT_FLESH_VEINS.get())
				.pattern("BVB")
				.pattern("VBV")
				.pattern("BVB")
				.unlockedBy(ModItems.BLOOMBERRY.get())
				.save(consumer);

		membrane(consumer, ModItems.IMPERMEABLE_MEMBRANE_PANE.get(), ModItems.IMPERMEABLE_MEMBRANE.get());
		membrane(consumer, ModItems.BABY_PERMEABLE_MEMBRANE_PANE.get(), ModItems.BABY_PERMEABLE_MEMBRANE.get());
		membrane(consumer, ModItems.ADULT_PERMEABLE_MEMBRANE_PANE.get(), ModItems.ADULT_PERMEABLE_MEMBRANE.get());
		membrane(consumer, ModItems.PRIMAL_PERMEABLE_MEMBRANE_PANE.get(), ModItems.PRIMAL_PERMEABLE_MEMBRANE.get());
		membrane(consumer, ModItems.UNDEAD_PERMEABLE_MEMBRANE_PANE.get(), ModItems.UNDEAD_PERMEABLE_MEMBRANE.get());
	}

	private void buildFoodRecipes(Consumer<FinishedRecipe> consumer) {
		WorkbenchRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.NUTRIENT_BAR.get())
				.requires(ModItems.NUTRIENT_PASTE.get(), 9)
				.unlockedBy(ModItems.NUTRIENT_PASTE.get())
				.save(consumer);

		WorkbenchRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.NUTRIENT_PASTE.get(), 9)
				.requires(ModItems.NUTRIENT_BAR.get())
				.unlockedBy(ModItems.NUTRIENT_PASTE.get())
				.save(consumer, getConversionRecipeId(ModItems.NUTRIENT_PASTE.get(), ModItems.NUTRIENT_BAR.get()));
	}

	private void buildGellingAgentRecipes(Consumer<FinishedRecipe> consumer) {
		WorkbenchRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.GELLING_AGENT.get())
				.requires(ModItems.BILE.get(), 4)
				.requires(ModItems.ELASTIC_FIBERS.get(), 5)
				.unlockedBy(ModItems.ELASTIC_FIBERS.get())
				.save(consumer);

		WorkbenchRecipeBuilder.shapeless(RecipeCategory.MISC, Items.SLIME_BALL)
				.requires(ModItems.GELLING_AGENT.get(), 1)
				.requires(ModItems.BILE.get(), 2)
				.requires(ModItems.REGENERATIVE_FLUID.get(), 3)
				.requires(Items.DYE.lime(), 1)
				.unlockedBy(ModItems.GELLING_AGENT.get())
				.save(consumer);

		WorkbenchRecipeBuilder.shapeless(RecipeCategory.MISC, Items.HONEY_BOTTLE)
				.requires(ModItems.GELLING_AGENT.get(), 1)
				.requires(ModItems.BILE.get(), 2)
				.requires(ModItems.NUTRIENTS.get(), 1)
				.requires(Items.SUGAR, 2)
				.requires(Items.DYE.yellow(), 1)
				.requires(Items.GLASS_BOTTLE, 1)
				.unlockedBy(ModItems.GELLING_AGENT.get())
				.save(consumer);

		WorkbenchRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.WATER_GEL_BLOCK.get())
				.requires(Items.WATER_BUCKET)
				.requires(ModItems.GELLING_AGENT.get(), 2)
				.unlockedBy(ModItems.GELLING_AGENT.get())
				.save(consumer);
	}

	private void buildMiscRecipes(Consumer<FinishedRecipe> consumer) {
		SimpleCookingRecipeBuilder.blasting(Ingredient.of(ModItems.STONE_POWDER.get()), RecipeCategory.BUILDING_BLOCKS, CookingBookCategory.BLOCKS, Items.GLASS_PANE, 0.01f, 100)
				.unlockedBy(hasName(ModItems.STONE_POWDER.get()), has(ModItems.STONE_POWDER.get())).save(FinishedRecipeOutput.of(consumer), recipeKey(getBlastingRecipeId(Items.GLASS_PANE)));

		WorkbenchRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, Items.DIORITE)
				.requires(Items.COBBLESTONE)
				.requires(ModItems.MINERAL_FRAGMENT.get())
				.requires(ModItems.STONE_POWDER.get())
				.unlockedBy(ModItems.STONE_POWDER.get())
				.save(consumer, getConversionRecipeId(Items.DIORITE, ModItems.STONE_POWDER.get()));

		WorkbenchRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, Items.GRANITE)
				.requires(Items.DIORITE)
				.requires(ModItems.MINERAL_FRAGMENT.get(), 2)
				.unlockedBy(ModItems.MINERAL_FRAGMENT.get())
				.save(consumer, getConversionRecipeId(Items.GRANITE, ModItems.MINERAL_FRAGMENT.get()));

		WorkbenchRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, Items.RED_SAND)
				.requires(Items.SAND)
				.requires(ModItems.MINERAL_FRAGMENT.get(), 2)
				.unlockedBy(ModItems.MINERAL_FRAGMENT.get())
				.save(consumer, getConversionRecipeId(Items.RED_SAND, ModItems.MINERAL_FRAGMENT.get()));

		WorkbenchRecipeBuilder.shaped(RecipeCategory.MISC, Items.DIRT)
				.define('P', ModItems.ORGANIC_MATTER.get())
				.define('L', ModItems.STONE_POWDER.get())
				.pattern("LPL")
				.pattern("PLP")
				.pattern("LPL")
				.unlockedBy(ModItems.ORGANIC_MATTER.get())
				.save(consumer, getConversionRecipeId(Items.DIRT, ModItems.STONE_POWDER.get()));

		WorkbenchRecipeBuilder.shaped(RecipeCategory.MISC, Items.SAND)
				.define('M', ModItems.MINERAL_FRAGMENT.get())
				.define('L', ModItems.STONE_POWDER.get())
				.pattern("LLL")
				.pattern("LML")
				.pattern("LLL")
				.unlockedBy(ModItems.STONE_POWDER.get())
				.save(consumer, getConversionRecipeId(Items.SAND, ModItems.STONE_POWDER.get()));

		WorkbenchRecipeBuilder.shapeless(RecipeCategory.MISC, Items.CLAY_BALL)
				.requires(Items.WATER_BUCKET)
				.requires(ModItems.STONE_POWDER.get(), 8)
				.unlockedBy(ModItems.STONE_POWDER.get())
				.save(consumer, getConversionRecipeId(Items.CLAY_BALL, ModItems.STONE_POWDER.get()));

		WorkbenchRecipeBuilder.shapeless(RecipeCategory.MISC, Items.GUNPOWDER)
				.requires(Items.CHARCOAL)
				.requires(ModItems.VOLATILE_FLUID.get())
				.requires(Items.BLAZE_POWDER)
				.unlockedBy(ModItems.VOLATILE_FLUID.get())
				.save(consumer, getConversionRecipeId(Items.GUNPOWDER, ModItems.VOLATILE_FLUID.get()));

		WorkbenchRecipeBuilder.shaped(RecipeCategory.DECORATIONS, Items.GLOW_ITEM_FRAME)
				.define('F', Items.ITEM_FRAME)
				.define('L', ModItems.BIO_LUMENS.get())
				.pattern(" L ")
				.pattern("LFL")
				.pattern(" L ")
				.unlockedBy(ModItems.BIO_LUMENS.get())
				.save(consumer);

		WorkbenchRecipeBuilder.shapeless(RecipeCategory.MISC, Items.BONE_MEAL, 4)
				.requires(ModItems.MOB_FANG.get())
				.unlockedBy(ModItems.MOB_FANG.get())
				.save(consumer);

		WorkbenchRecipeBuilder.shapeless(RecipeCategory.MISC, Items.DYE.gray(), 4)
				.requires(ModItems.MOB_CLAW.get())
				.unlockedBy(ModItems.MOB_CLAW.get())
				.save(consumer);

		WorkbenchRecipeBuilder.shapeless(RecipeCategory.MISC, Items.BONE_MEAL, 9)
				.requires(ModItems.PRIMAL_BONE.get())
				.unlockedBy(ModItems.PRIMAL_BONE.get())
				.save(consumer, getConversionRecipeId(Items.BONE_MEAL, ModItems.PRIMAL_BONE.get()));
	}

	private void buildFleshBlockRecipes(Consumer<FinishedRecipe> consumer) {
		stairs(consumer, ModItems.FLESH_STAIRS.get(), ModItems.FLESH_BLOCK.get());
		slab(consumer, ModItems.FLESH_SLAB.get(), ModItems.FLESH_BLOCK.get());
		wall(consumer, ModItems.FLESH_WALL.get(), ModItems.FLESH_BLOCK.get());
		stonecutting(consumer, ModItems.FLESH_STAIRS.get(), ModItems.FLESH_BLOCK.get());
		stonecutting(consumer, ModItems.FLESH_SLAB.get(), ModItems.FLESH_BLOCK.get(), 2);
		stonecutting(consumer, ModItems.FLESH_WALL.get(), ModItems.FLESH_BLOCK.get());

		stairs(consumer, ModItems.PACKED_FLESH_STAIRS.get(), ModItems.PACKED_FLESH_BLOCK.get());
		slab(consumer, ModItems.PACKED_FLESH_SLAB.get(), ModItems.PACKED_FLESH_BLOCK.get());
		wall(consumer, ModItems.PACKED_FLESH_WALL.get(), ModItems.PACKED_FLESH_BLOCK.get());
		stonecutting(consumer, ModItems.PACKED_FLESH_STAIRS.get(), ModItems.PACKED_FLESH_BLOCK.get());
		stonecutting(consumer, ModItems.PACKED_FLESH_SLAB.get(), ModItems.PACKED_FLESH_BLOCK.get(), 2);
		stonecutting(consumer, ModItems.PACKED_FLESH_WALL.get(), ModItems.PACKED_FLESH_BLOCK.get());

		stairs(consumer, ModItems.FIBROUS_FLESH_STAIRS.get(), ModItems.FIBROUS_FLESH_BLOCK.get());
		slab(consumer, ModItems.FIBROUS_FLESH_SLAB.get(), ModItems.FIBROUS_FLESH_BLOCK.get());
		wall(consumer, ModItems.FIBROUS_FLESH_WALL.get(), ModItems.FIBROUS_FLESH_BLOCK.get());
		stonecutting(consumer, ModItems.FIBROUS_FLESH_STAIRS.get(), ModItems.FIBROUS_FLESH_BLOCK.get());
		stonecutting(consumer, ModItems.FIBROUS_FLESH_SLAB.get(), ModItems.FIBROUS_FLESH_BLOCK.get(), 2);
		stonecutting(consumer, ModItems.FIBROUS_FLESH_WALL.get(), ModItems.FIBROUS_FLESH_BLOCK.get());

		slab(consumer, ModItems.ORNATE_FLESH_SLAB.get(), ModItems.ORNATE_FLESH_BLOCK.get());
		blockFromSlabs(consumer, ModItems.ORNATE_FLESH_BLOCK.get(), ModItems.ORNATE_FLESH_SLAB.get());
		stonecutting(consumer, ModItems.ORNATE_FLESH_SLAB.get(), ModItems.ORNATE_FLESH_BLOCK.get(), 2);

		stairs(consumer, ModItems.PRIMAL_FLESH_STAIRS.get(), ModItems.PRIMAL_FLESH_BLOCK.get());
		slab(consumer, ModItems.PRIMAL_FLESH_SLAB.get(), ModItems.PRIMAL_FLESH_BLOCK.get());
		blockFromSlabs(consumer, ModItems.PRIMAL_FLESH_BLOCK.get(), ModItems.PRIMAL_FLESH_SLAB.get());
		wall(consumer, ModItems.PRIMAL_FLESH_WALL.get(), ModItems.PRIMAL_FLESH_BLOCK.get());
		stonecutting(consumer, ModItems.PRIMAL_FLESH_WALL.get(), ModItems.PRIMAL_FLESH_BLOCK.get());
		stonecutting(consumer, ModItems.PRIMAL_FLESH_STAIRS.get(), ModItems.PRIMAL_FLESH_BLOCK.get());
		stonecutting(consumer, ModItems.PRIMAL_FLESH_SLAB.get(), ModItems.PRIMAL_FLESH_BLOCK.get(), 2);

		polished(consumer, ModItems.SMOOTH_PRIMAL_FLESH_BLOCK.get(), ModItems.PRIMAL_FLESH_BLOCK.get());
		stairs(consumer, ModItems.SMOOTH_PRIMAL_FLESH_STAIRS.get(), ModItems.SMOOTH_PRIMAL_FLESH_BLOCK.get());
		slab(consumer, ModItems.SMOOTH_PRIMAL_FLESH_SLAB.get(), ModItems.SMOOTH_PRIMAL_FLESH_BLOCK.get());
		blockFromSlabs(consumer, ModItems.SMOOTH_PRIMAL_FLESH_BLOCK.get(), ModItems.SMOOTH_PRIMAL_FLESH_SLAB.get());
		wall(consumer, ModItems.SMOOTH_PRIMAL_FLESH_WALL.get(), ModItems.SMOOTH_PRIMAL_FLESH_BLOCK.get());
		stonecutting(consumer, ModItems.SMOOTH_PRIMAL_FLESH_BLOCK.get(), ModItems.PRIMAL_FLESH_BLOCK.get());
		stonecutting(consumer, ModItems.SMOOTH_PRIMAL_FLESH_SLAB.get(), ModItems.SMOOTH_PRIMAL_FLESH_BLOCK.get(), 2);
		stonecutting(consumer, ModItems.SMOOTH_PRIMAL_FLESH_STAIRS.get(), ModItems.SMOOTH_PRIMAL_FLESH_BLOCK.get());
		stonecutting(consumer, ModItems.SMOOTH_PRIMAL_FLESH_WALL.get(), ModItems.SMOOTH_PRIMAL_FLESH_BLOCK.get());

		WorkbenchRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModItems.FIBROUS_PRIMAL_FLESH_BLOCK.get())
				.requires(ModItems.SMOOTH_PRIMAL_FLESH_BLOCK.get())
				.unlockedBy(ModItems.SMOOTH_PRIMAL_FLESH_BLOCK.get())
				.save(consumer);
		stairs(consumer, ModItems.FIBROUS_PRIMAL_FLESH_STAIRS.get(), ModItems.FIBROUS_PRIMAL_FLESH_BLOCK.get());
		slab(consumer, ModItems.FIBROUS_PRIMAL_FLESH_SLAB.get(), ModItems.FIBROUS_PRIMAL_FLESH_BLOCK.get());
		blockFromSlabs(consumer, ModItems.FIBROUS_PRIMAL_FLESH_BLOCK.get(), ModItems.FIBROUS_PRIMAL_FLESH_SLAB.get());
		wall(consumer, ModItems.FIBROUS_PRIMAL_FLESH_WALL.get(), ModItems.FIBROUS_PRIMAL_FLESH_BLOCK.get());
		stonecutting(consumer, ModItems.FIBROUS_PRIMAL_FLESH_SLAB.get(), ModItems.FIBROUS_PRIMAL_FLESH_BLOCK.get(), 2);
		stonecutting(consumer, ModItems.FIBROUS_PRIMAL_FLESH_STAIRS.get(), ModItems.FIBROUS_PRIMAL_FLESH_BLOCK.get());
		stonecutting(consumer, ModItems.FIBROUS_PRIMAL_FLESH_WALL.get(), ModItems.FIBROUS_PRIMAL_FLESH_BLOCK.get());

		WorkbenchRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.POROUS_PRIMAL_FLESH_BLOCK.get(), 4)
				.define('M', ModItems.MALIGNANT_FLESH_BLOCK.get())
				.define('P', ModItems.PRIMAL_FLESH_BLOCK.get())
				.pattern("PM")
				.pattern("MP")
				.unlockedBy(ModItems.PRIMAL_FLESH_BLOCK.get())
				.save(consumer);
		stairs(consumer, ModItems.POROUS_PRIMAL_FLESH_STAIRS.get(), ModItems.POROUS_PRIMAL_FLESH_BLOCK.get());
		slab(consumer, ModItems.POROUS_PRIMAL_FLESH_SLAB.get(), ModItems.POROUS_PRIMAL_FLESH_BLOCK.get());
		blockFromSlabs(consumer, ModItems.POROUS_PRIMAL_FLESH_BLOCK.get(), ModItems.POROUS_PRIMAL_FLESH_SLAB.get());
		wall(consumer, ModItems.POROUS_PRIMAL_FLESH_WALL.get(), ModItems.POROUS_PRIMAL_FLESH_BLOCK.get());
		stonecutting(consumer, ModItems.POROUS_PRIMAL_FLESH_WALL.get(), ModItems.POROUS_PRIMAL_FLESH_BLOCK.get());
		stonecutting(consumer, ModItems.POROUS_PRIMAL_FLESH_STAIRS.get(), ModItems.POROUS_PRIMAL_FLESH_BLOCK.get());
		stonecutting(consumer, ModItems.POROUS_PRIMAL_FLESH_SLAB.get(), ModItems.POROUS_PRIMAL_FLESH_BLOCK.get(), 2);

		stairs(consumer, ModItems.MALIGNANT_FLESH_STAIRS.get(), ModItems.MALIGNANT_FLESH_BLOCK.get());
		slab(consumer, ModItems.MALIGNANT_FLESH_SLAB.get(), ModItems.MALIGNANT_FLESH_BLOCK.get());
		blockFromSlabs(consumer, ModItems.MALIGNANT_FLESH_BLOCK.get(), ModItems.MALIGNANT_FLESH_SLAB.get());
		wall(consumer, ModItems.MALIGNANT_FLESH_WALL.get(), ModItems.MALIGNANT_FLESH_BLOCK.get());
		stonecutting(consumer, ModItems.MALIGNANT_FLESH_WALL.get(), ModItems.MALIGNANT_FLESH_BLOCK.get());
		stonecutting(consumer, ModItems.MALIGNANT_FLESH_STAIRS.get(), ModItems.MALIGNANT_FLESH_BLOCK.get());
		stonecutting(consumer, ModItems.MALIGNANT_FLESH_SLAB.get(), ModItems.MALIGNANT_FLESH_BLOCK.get(), 2);

		WorkbenchRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MALIGNANT_FLESH_BLOCK.get())
				.define('F', ModItems.FLESH_BITS.get())
				.define('V', ModItems.MALIGNANT_FLESH_VEINS.get())
				.pattern("VVV")
				.pattern("VFV")
				.pattern("VVV")
				.unlockedBy(ModItems.MALIGNANT_FLESH_VEINS.get())
				.save(consumer);

		WorkbenchRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PRIMAL_FLESH_BLOCK.get())
				.define('F', ModItems.FLESH_BITS.get())
				.define('V', ModItems.MALIGNANT_FLESH_BLOCK.get())
				.pattern("VVV")
				.pattern("VFV")
				.pattern("VVV")
				.unlockedBy(ModItems.MALIGNANT_FLESH_BLOCK.get())
				.save(consumer);
	}

	private void membrane(Consumer<FinishedRecipe> consumer, SimpleBlockItem pane, SimpleBlockItem membrane) {
		WorkbenchRecipeBuilder.shapeless(RecipeCategory.MISC, pane, 2)
				.requires(membrane)
				.unlockedBy(membrane)
				.save(consumer, getConversionRecipeId(pane, membrane));

		WorkbenchRecipeBuilder.shaped(RecipeCategory.MISC, membrane)
				.define('P', pane)
				.pattern("P")
				.pattern("P")
				.unlockedBy(pane)
				.save(consumer, getConversionRecipeId(membrane, pane));
	}

	protected Identifier getSpecialCraftingRecipeId(ItemLike itemLike) {
		return BiomancyMod.rl("special_crafting/" + getItemName(itemLike));
	}

	protected Identifier getCraftingRecipeId(ItemLike itemLike) {
		return BiomancyMod.rl("crafting/" + getItemName(itemLike));
	}

	protected Identifier getRecipeId(ItemLike itemLike) {
		return BiomancyMod.rl(getItemName(itemLike));
	}

	protected Identifier getConversionRecipeId(ItemLike result, ItemLike ingredient) {
		return BiomancyMod.rl(getItemName(result) + "_from_" + getItemName(ingredient));
	}

	protected Identifier getStoneCuttingRecipeId(ItemLike result, ItemLike ingredient) {
		return BiomancyMod.rl("stonecutting/" + getItemName(result) + "_from_" + getItemName(ingredient));
	}

	protected Identifier getSmeltingRecipeId(ItemLike itemLike) {
		return BiomancyMod.rl("smelting/" + getItemName(itemLike));
	}

	protected static ResourceKey<Recipe<?>> recipeKey(Identifier id) {
		return ResourceKey.create(Registries.RECIPE, id);
	}

	protected Identifier getBlastingRecipeId(ItemLike itemLike) {
		return BiomancyMod.rl("blasting/" + getItemName(itemLike));
	}

	protected void special(Consumer<FinishedRecipe> consumer, ItemLike result, Supplier<Recipe<?>> factory) {
		SpecialRecipeBuilder.special(factory).save(FinishedRecipeOutput.of(consumer), recipeKey(getSpecialCraftingRecipeId(result)));
	}

	protected void polished(Consumer<FinishedRecipe> consumer, ItemLike result, ItemLike ingredient) {
		WorkbenchRecipeBuilder.polished(RecipeCategory.BUILDING_BLOCKS, result, ingredient).save(consumer);
	}

	protected void slab(Consumer<FinishedRecipe> consumer, BlockItem result, BlockItem ingredient) {
		WorkbenchRecipeBuilder.slab(RecipeCategory.BUILDING_BLOCKS, result, ingredient).save(consumer);
	}

	protected void wall(Consumer<FinishedRecipe> consumer, BlockItem result, BlockItem ingredient) {
		WorkbenchRecipeBuilder.wall(RecipeCategory.BUILDING_BLOCKS, result, ingredient).save(consumer);
	}

	protected void stairs(Consumer<FinishedRecipe> consumer, ItemLike result, ItemLike ingredient) {
		WorkbenchRecipeBuilder.stairs(RecipeCategory.BUILDING_BLOCKS, result, ingredient).save(consumer);
	}

	protected void stonecutting(Consumer<FinishedRecipe> consumer, ItemLike result, ItemLike ingredient) {
		stonecutting(consumer, result, ingredient, 1);
	}

	protected void stonecutting(Consumer<FinishedRecipe> consumer, ItemLike result, ItemLike ingredient, int count) {
		SingleItemRecipeBuilder builder = SingleItemRecipeBuilder.stonecutting(Ingredient.of(ingredient), RecipeCategory.BUILDING_BLOCKS, result, count).unlockedBy(hasName(ingredient), has(ingredient));
		Identifier recipeName = getStoneCuttingRecipeId(result, ingredient);
		builder.save(FinishedRecipeOutput.of(consumer), recipeKey(recipeName));
	}

	protected void blockFromSlabs(Consumer<FinishedRecipe> consumer, Item result, Item slab) {
		WorkbenchRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, result)
				.define('S', slab)
				.pattern(" S ")
				.pattern(" S ")
				.unlockedBy(slab)
				.save(consumer, getRecipeId(result).withSuffix("_from_slabs"));
	}

}
