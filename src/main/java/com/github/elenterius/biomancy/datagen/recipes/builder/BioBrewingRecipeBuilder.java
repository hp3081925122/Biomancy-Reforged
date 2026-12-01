package com.github.elenterius.biomancy.datagen.recipes.builder;

import com.github.elenterius.biomancy.util.ItemHolders;
import com.github.elenterius.biomancy.BiomancyMod;
import com.github.elenterius.biomancy.crafting.IngredientStack;
import com.github.elenterius.biomancy.crafting.recipe.BioBrewingRecipe;
import com.github.elenterius.biomancy.crafting.recipe.RecipeUtil;
import com.github.elenterius.biomancy.init.ModItems;
import com.github.elenterius.biomancy.init.ModRecipes;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.DynamicOps;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;
import net.neoforged.neoforge.common.conditions.NotCondition;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class BioBrewingRecipeBuilder implements RecipeBuilder<BioBrewingRecipeBuilder> {

	public static final String RECIPE_SUB_FOLDER = ModRecipes.BIO_BREWING_RECIPE_TYPE.getId().getPath();

	private final Identifier recipeId;
	private final List<ICondition> conditions = new ArrayList<>();
	private final ItemData result;
	private final List<IngredientStack> ingredients = new ArrayList<>();
	private final RecipeAdvancement advancement = new RecipeAdvancement();
	private Ingredient reactant = Ingredient.of(ModItems.VIAL.get());
	private int craftingTimeTicks = -1;
	private int craftingCostNutrients = -1;

	private BioBrewingRecipeBuilder(Identifier recipeId, ItemData result) {
		this.recipeId = Identifier.fromNamespaceAndPath(recipeId.getNamespace(), RECIPE_SUB_FOLDER + "/" + recipeId.getPath());
		this.result = result;
	}

	public static BioBrewingRecipeBuilder create(Identifier recipeId, ItemData result) {
		return new BioBrewingRecipeBuilder(recipeId, result);
	}

	public static BioBrewingRecipeBuilder create(String modId, String outputName, ItemData result) {
		Identifier rl = Identifier.fromNamespaceAndPath(modId, outputName);
		return new BioBrewingRecipeBuilder(rl, result);
	}

	public static BioBrewingRecipeBuilder create(String outputName, ItemData result) {
		Identifier rl = BiomancyMod.rl(outputName);
		return new BioBrewingRecipeBuilder(rl, result);
	}

	public static BioBrewingRecipeBuilder create(ItemData result) {
		Identifier rl = BiomancyMod.rl(result.getItemPath());
		return new BioBrewingRecipeBuilder(rl, result);
	}

	public static BioBrewingRecipeBuilder create(ItemStack stack) {
		return create(new ItemData(stack));
	}

	public static BioBrewingRecipeBuilder create(ItemLike item) {
		return create(new ItemData(item));
	}

	public static BioBrewingRecipeBuilder create(ItemLike item, int count) {
		return create(new ItemData(item, count));
	}

	public BioBrewingRecipeBuilder ifModLoaded(String modId) {
		return withCondition(new ModLoadedCondition(modId));
	}

	public BioBrewingRecipeBuilder ifModMissing(String modId) {
		return withCondition(new NotCondition(new ModLoadedCondition(modId)));
	}

	public BioBrewingRecipeBuilder withCondition(ICondition condition) {
		conditions.add(condition);
		return this;
	}

	public BioBrewingRecipeBuilder setCraftingTime(int timeTicks) {
		if (timeTicks < 0) throw new IllegalArgumentException("Invalid crafting time: " + timeTicks);
		craftingTimeTicks = timeTicks;
		return this;
	}

	public BioBrewingRecipeBuilder setCraftingCost(int costNutrients) {
		if (costNutrients < 0) throw new IllegalArgumentException("Invalid crafting cost: " + costNutrients);
		craftingCostNutrients = costNutrients;
		return this;
	}

	public BioBrewingRecipeBuilder setReactant(ItemLike item) {
		return setReactant(Ingredient.of(item));
	}

	public BioBrewingRecipeBuilder setReactant(TagKey<Item> tag) {
		return setReactant(ItemHolders.ingredient(tag));
	}

	public BioBrewingRecipeBuilder setReactant(ItemStack stack) {
		return setReactant(Ingredient.of(stack.getItem()));
	}

	public BioBrewingRecipeBuilder setReactant(Ingredient ingredient) {
		reactant = ingredient;
		return this;
	}

	public BioBrewingRecipeBuilder addIngredient(TagKey<Item> tag) {
		return addIngredient(ItemHolders.ingredient(tag));
	}

	public BioBrewingRecipeBuilder addIngredient(TagKey<Item> tag, int quantity) {
		return addIngredient(ItemHolders.ingredient(tag), quantity);
	}

	public BioBrewingRecipeBuilder addIngredient(ItemLike item) {
		return addIngredient(item, 1);
	}

	public BioBrewingRecipeBuilder addIngredient(ItemStack stack) {
		return addIngredient(Ingredient.of(stack.getItem()), 1);
	}

	public BioBrewingRecipeBuilder addIngredient(Ingredient ingredient) {
		return addIngredient(ingredient, 1);
	}

	public BioBrewingRecipeBuilder addIngredient(ItemLike item, int quantity) {
		addIngredient(Ingredient.of(item), quantity);
		return this;
	}

	public BioBrewingRecipeBuilder addIngredient(Ingredient ingredient, int quantity) {
		ingredients.add(new IngredientStack(ingredient, quantity));
		return this;
	}

	@Override
	public BioBrewingRecipeBuilder unlockedBy(String name, Criterion<?> criterion) {
		advancement.addCriterion(name, criterion);
		return this;
	}

	@Override
	public void save(Consumer<FinishedRecipe> consumer, @Nullable RecipeCategory category) {
		validateCriteria();

		if (craftingTimeTicks < 0) {
			craftingTimeTicks = BioBrewingRecipe.DEFAULT_CRAFTING_TIME_TICKS;
		}

		if (craftingCostNutrients < 0) {
			craftingCostNutrients = RecipeCostUtil.getCost(BioBrewingRecipe.DEFAULT_CRAFTING_COST_NUTRIENTS, craftingTimeTicks);
		}

		String folderName = RecipeBuilder.getRecipeFolderName(category, BiomancyMod.MOD_ID);
		Identifier advancementId = Identifier.fromNamespaceAndPath(recipeId.getNamespace(), "recipes/%s/%s".formatted(folderName, recipeId.getPath()));

		consumer.accept(new Result(this, advancement.build(recipeId, advancementId)));
	}

	private void validateCriteria() {
		if (advancement.hasNoCriteria()) {
			throw new IllegalStateException("No way of obtaining recipe %s because Criteria are empty.".formatted(recipeId));
		}
	}

	public static class Result implements FinishedRecipe, WikiRecipe {
		private final Identifier id;
		private final List<IngredientStack> ingredients;
		private final Ingredient reactant;
		private final ItemData result;
		private final int craftingTime;
		private final int craftingCost;
		private final List<ICondition> conditions;

		private final AdvancementHolder advancement;

		public Result(BioBrewingRecipeBuilder builder, AdvancementHolder advancement) {
			id = builder.recipeId;
			ingredients = builder.ingredients;
			reactant = builder.reactant;
			result = builder.result;
			craftingTime = builder.craftingTimeTicks;
			craftingCost = builder.craftingCostNutrients;
			conditions = builder.conditions;

			this.advancement = advancement;
		}

		@Override
		public void serializeRecipeData(JsonObject json, DynamicOps<JsonElement> ops) {
			JsonArray jsonArray = new JsonArray();
			for (IngredientStack ingredient : ingredients) {
				jsonArray.add(RecipeJson.ingredientStack(ingredient, ops));
			}
			json.add(RecipeUtil.JsonKeys.INGREDIENTS, jsonArray);

			if (!reactant.isEmpty()) {
				json.add(RecipeUtil.JsonKeys.REACTANT, RecipeJson.ingredient(reactant, ops));
			}

			json.add(RecipeUtil.JsonKeys.RESULT, result.toJson(ops));

			json.addProperty(RecipeUtil.JsonKeys.PROCESSING_TIME, craftingTime);
			json.addProperty(RecipeUtil.JsonKeys.NUTRIENTS_COST, craftingCost);
		}

		@Override
		public void serializeWikiRecipeData(Consumer<JsonElement> input, Consumer<JsonElement> output, DynamicOps<JsonElement> ops) {
			input.accept(RecipeJson.ingredient(reactant, ops));

			for (IngredientStack ingredient : ingredients) {
				input.accept(RecipeJson.ingredientStack(ingredient, ops));
			}

			output.accept(result.toJson(ops));
		}

		@Override
		public RecipeSerializer<?> getType() {
			return ModRecipes.BIO_BREWING_SERIALIZER.get();
		}

		@Override
		public Identifier getId() {
			return id;
		}

		@Override
		public List<ICondition> getConditions() {
			return conditions;
		}

		@Override
		public AdvancementHolder getAdvancement() {
			return advancement;
		}
	}
}
