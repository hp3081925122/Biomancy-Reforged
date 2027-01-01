package com.github.elenterius.biomancy.client.gui;

import com.github.elenterius.biomancy.BiomancyConfig;
import com.github.elenterius.biomancy.crafting.IngredientStack;
import com.github.elenterius.biomancy.crafting.recipe.BioForgingRecipe;
import com.github.elenterius.biomancy.init.ModBioForgeTabs;
import com.github.elenterius.biomancy.init.ModRecipeBookTypes;
import com.github.elenterius.biomancy.init.ModRecipes;
import com.github.elenterius.biomancy.init.client.ModRecipeBookCategories;
import com.github.elenterius.biomancy.integration.ModsCompatHandler;
import com.github.elenterius.biomancy.integration.nerb.NerbHelper;
import com.github.elenterius.biomancy.menu.BioForgeMenu;
import com.github.elenterius.biomancy.menu.BioForgeTab;
import com.github.elenterius.biomancy.mixin.accessor.RecipeCollectionAccessor;
import com.github.elenterius.biomancy.network.ModNetworkHandler;
import com.github.elenterius.biomancy.util.ItemStackCounter;
import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.stats.RecipeBook;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jspecify.annotations.Nullable;

import java.util.*;

class BioForgeScreenController {

	public static final int ROWS = 6;
	public static final int COLS = 4;
	public static final int GRID_SIZE = COLS * ROWS;
	private static final Comparator<BioForgeTab> CATEGORY_COMPARATOR = (a, b) -> {
		if (a.sortPriority() == b.sortPriority()) return a.enumId().compareTo(b.enumId());
		return b.sortPriority() - a.sortPriority();
	};
	private static RecipeSelection recipeSelection = RecipeSelection.EMPTY;
	private final ItemStackCounter itemCounter;
	private final List<BioForgeTab> tabs;
	private final Minecraft minecraft;
	private final BioForgeMenu menu;
	private int maxPages = 0;
	private int activeTab = 0;
	private int startIndex = 0;
	private int playerInvChanges;
	private String currentSearchString = "";
	private List<RecipeCollection> shownRecipes = List.of();
	@Nullable
	private List<RecipeCollection> fallbackCollections;
	private int crossoverGridIndex = 0;

	public BioForgeScreenController(Minecraft minecraft, BioForgeMenu menu) {
		this.minecraft = minecraft;
		this.menu = menu;

		tabs = ModBioForgeTabs.REGISTRY.stream().sorted(CATEGORY_COMPARATOR).toList();

		playerInvChanges = getPlayer().getInventory().getTimesChanged();
		itemCounter = new ItemStackCounter();
		itemCounter.accountStacks(getPlayer().getInventory().items);

		if (recipeSelection != RecipeSelection.EMPTY && menu.getSelectedRecipe() == null && recipeSelection.recipe != null) {
			ModNetworkHandler.sendBioForgeRecipeToServer(menu.containerId, recipeSelection.recipe);
		}

		updateAndSearchRecipes();
	}

	private ClientLevel getLevel() {
		return Objects.requireNonNull(minecraft.level);
	}

	private LocalPlayer getPlayer() {
		return Objects.requireNonNull(minecraft.player);
	}

	public void resetPagination() {
		startIndex = 0;
	}

	public int getCurrentPage() {
		return startIndex / GRID_SIZE + 1;
	}

	public int getMaxPages() {
		return maxPages;
	}

	public void goToNextPage() {
		if (hasNextPage()) {
			startIndex += GRID_SIZE;
		}
	}

	public boolean hasNextPage() {
		return getCurrentPage() < maxPages;
	}

	public boolean hasPrevPage() {
		return getCurrentPage() > 1;
	}

	public void goToPrevPage() {
		if (hasPrevPage()) {
			startIndex -= GRID_SIZE;
		}
	}

	public boolean hasRecipesOnPage() {
		return !shownRecipes.isEmpty();
	}

	@SuppressWarnings("unchecked")
	public List<RecipeHolder<BioForgingRecipe>> getOrderedRecipes(RecipeCollection recipeCollection) {
		List<RecipeHolder<?>> list = recipeCollection.getDisplayRecipes(true);
		if (!getPlayer().getRecipeBook().isFiltering(ModRecipeBookTypes.BIO_FORGE)) {
			list.addAll(recipeCollection.getDisplayRecipes(false));
		}
		return list.stream().map(holder -> (RecipeHolder<BioForgingRecipe>) holder).toList();
	}

	private RecipeHolder<BioForgingRecipe> getRecipe(int index) {
		if (index >= shownRecipes.size()) throw new IndexOutOfBoundsException(index);
		return getOrderedRecipes(shownRecipes.get(index)).get(0);
	}

	public RecipeCollection getRecipeCollectionByGrid(int gridIndex) {
		if (gridIndex >= GRID_SIZE) throw new IndexOutOfBoundsException(gridIndex);
		return shownRecipes.get(startIndex + gridIndex);
	}

	public RecipeHolder<BioForgingRecipe> getRecipeByGrid(int gridIndex) {
		if (gridIndex >= GRID_SIZE) throw new IndexOutOfBoundsException(gridIndex);
		return getRecipe(startIndex + gridIndex);
	}

	public int getTotalItemCountInPlayerInv(ItemStack stack) {
		return itemCounter.getCount(stack);
	}

	public boolean hasSufficientIngredientCount(IngredientStack ingredientStack) {
		return ingredientStack.hasSufficientCount(itemCounter);
	}

	public int getMaxRecipesOnGrid() {
		return Math.min(GRID_SIZE, shownRecipes.size() - startIndex);
	}

	public boolean isSelectedRecipeVisible() {
		int maxIndex = startIndex + GRID_SIZE;
		if (recipeSelection.tab == activeTab) {
			return recipeSelection.index >= startIndex && recipeSelection.index < maxIndex && getGridIndexOfSelectedRecipe() < getMaxRecipesOnGrid();
		}

		if (recipeSelection.recipe != null && (activeTab == 0 || getCurrentCategory() == recipeSelection.recipe.value().getTab())) {
			int maxRecipes = getMaxRecipesOnGrid();
			for (int gridIndex = 0; gridIndex < maxRecipes; gridIndex++) {
				if (getRecipe(startIndex + gridIndex).id().equals(recipeSelection.recipe.id())) {
					crossoverGridIndex = startIndex + gridIndex;
					return true;
				}
			}
		}
		crossoverGridIndex = 0;

		return false;
	}

	public int getGridIndexOfSelectedRecipe() {
		if (recipeSelection.tab == activeTab) {
			return recipeSelection.index - startIndex;
		}

		if (recipeSelection.recipe != null && (activeTab == 0 || getCurrentCategory() == recipeSelection.recipe.value().getTab())) {
			return crossoverGridIndex - startIndex;
		}

		return 0;
	}

	public final boolean hasSelectedRecipe() {
		return getSelectedRecipe() != null;
	}

	@Nullable
	public BioForgingRecipe getSelectedRecipeValue() {
		return recipeSelection.recipe != null ? recipeSelection.recipe.value() : null;
	}

	@Nullable
	public RecipeHolder<BioForgingRecipe> getSelectedRecipe() {
		return recipeSelection.recipe;
	}

	void setSelectedRecipe(int gridIndex) {
		if (gridIndex < 0) {
			recipeSelection = RecipeSelection.EMPTY;
			return;
		}

		int recipeIndex = startIndex + gridIndex;
		RecipeHolder<BioForgingRecipe> recipe = getRecipe(recipeIndex);
		recipeSelection = new RecipeSelection(recipe, activeTab, recipeIndex);

		ModNetworkHandler.sendBioForgeRecipeToServer(menu.containerId, recipe);
	}

	public BioForgeTab getCurrentCategory() {
		return tabs.get(activeTab);
	}

	public int getTabIndex(BioForgeTab category) {
		for (int tabIndex = 0; tabIndex < tabs.size(); tabIndex++) {
			if (tabs.get(tabIndex) == category) return tabIndex;
		}
		return 0;
	}

	public void tick() {
		trackPlayerInvChanges();
	}

	public void trackPlayerInvChanges() {
		if (playerInvChanges != getPlayer().getInventory().getTimesChanged()) {
			countPlayerInvItems();
			playerInvChanges = getPlayer().getInventory().getTimesChanged();
		}
	}

	private void countPlayerInvItems() {
		itemCounter.clear();
		itemCounter.accountStacks(getPlayer().getInventory().items);
		updateAndSearchRecipes();
	}

	public void updateSearchString(String searchString) {
		searchString = searchString.toLowerCase(Locale.ROOT);
		if (searchString.equals(currentSearchString)) return;
		currentSearchString = searchString;
		updateAndSearchRecipes();
	}

	private static void canCraftRecipe(RecipeCollection recipeCollection, ItemStackCounter itemCounter, RecipeBook book, boolean isCreativePlayer) {
		RecipeCollectionAccessor accessor = (RecipeCollectionAccessor) recipeCollection;
		Set<RecipeHolder<?>> fitDimensions = accessor.biomancy$getFitDimensions();
		Set<RecipeHolder<?>> craftable = accessor.biomancy$getCraftable();

		for (RecipeHolder<?> recipe : recipeCollection.getRecipes()) {
			boolean isRecipeKnown = isCreativePlayer || book.contains(recipe);
			boolean canCraftRecipe = recipe.value().canCraftInDimensions(0, 0) && isRecipeKnown;

			if (canCraftRecipe) {
				fitDimensions.add(recipe);
			}
			else {
				fitDimensions.remove(recipe);
			}

			if (recipe.value() instanceof BioForgingRecipe bioForgingRecipe) {
				if (canCraftRecipe && bioForgingRecipe.isCraftable(itemCounter)) {
					craftable.add(recipe);
				}
				else {
					craftable.remove(recipe);
				}
			}
			else {
				craftable.remove(recipe);
			}
		}
	}

	private void updateAndSearchRecipes() {
		LocalPlayer player = getPlayer();
		boolean isCreativePlayer = player.isCreative() || !BiomancyConfig.SERVER_SYNCED.doBioForgeRecipeProgression.get();

		ClientRecipeBook recipeBook = player.getRecipeBook();
		NerbHelper nerbHelper = ModsCompatHandler.getNerbHelper();
		boolean clientRecipeBookDisabled = nerbHelper.isClientRecipeBookDisabled();
		List<RecipeCollection> bioForgeCollections = clientRecipeBookDisabled ? List.of() : recipeBook.getCollection(ModRecipeBookCategories.BIO_FORGE);
		boolean useFallback = clientRecipeBookDisabled || bioForgeCollections.isEmpty();
		if (useFallback) {
			bioForgeCollections = getFallbackCollections();
		}

		// 当配方书被 NERB 禁用或客户端配方集为空时，直接回退到 RecipeManager 并跳过配方书解锁限制
		boolean bypassProgression = isCreativePlayer || useFallback || nerbHelper.isServerRecipeBookDisabled();

		BioForgeTab currentTab = tabs.get(activeTab);
		List<RecipeCollection> recipesForCategory = bioForgeCollections.stream().filter(recipeCollection -> ModRecipeBookCategories.isInTab(recipeCollection, currentTab)).toList();
		recipesForCategory.forEach(recipeCollection -> canCraftRecipe(recipeCollection, itemCounter, recipeBook, bypassProgression));

		List<RecipeCollection> recipes = Lists.newArrayList(recipesForCategory);
		if (!bypassProgression) recipes.removeIf(recipeCollection -> !recipeCollection.hasKnownRecipes());
		recipes.removeIf(recipeCollection -> !recipeCollection.hasFitting());

		if (!currentSearchString.isEmpty()) {
			if (useFallback || minecraft.getConnection() == null) {
				RegistryAccess registryAccess = getLevel().registryAccess();
				recipes.removeIf(recipeCollection -> !matchesFallbackSearch(recipeCollection, registryAccess, currentSearchString));
			}
			else {
				ObjectSet<RecipeCollection> searchResult = new ObjectLinkedOpenHashSet<>(minecraft.getConnection().searchTrees().recipes().search(currentSearchString));
				recipes.removeIf(recipeCollection -> !searchResult.contains(recipeCollection));
			}
		}

		if (recipeBook.isFiltering(ModRecipeBookTypes.BIO_FORGE)) {
			recipes.removeIf(recipeCollection -> !recipeCollection.hasCraftable());
		}

		setShownRecipes(recipes);
	}

	private List<RecipeCollection> getFallbackCollections() {
		if (fallbackCollections != null) return fallbackCollections;

		ClientLevel level = getLevel();
		RegistryAccess registryAccess = level.registryAccess();
		List<RecipeCollection> collections = new ArrayList<>();
		Map<String, List<RecipeHolder<?>>> grouped = new LinkedHashMap<>();

		for (RecipeHolder<BioForgingRecipe> holder : level.getRecipeManager().getAllRecipesFor(ModRecipes.BIO_FORGING_RECIPE_TYPE.get())) {
			String group = holder.value().getGroup();
			if (group.isEmpty()) {
				collections.add(new RecipeCollection(registryAccess, List.of(holder)));
			}
			else {
				grouped.computeIfAbsent(group, ignored -> new ArrayList<>()).add(holder);
			}
		}

		for (List<RecipeHolder<?>> groupRecipes : grouped.values()) {
			collections.add(new RecipeCollection(registryAccess, groupRecipes));
		}

		fallbackCollections = collections;
		return collections;
	}

	private static boolean matchesFallbackSearch(RecipeCollection recipeCollection, RegistryAccess registryAccess, String query) {
		for (RecipeHolder<?> holder : recipeCollection.getRecipes()) {
			ItemStack result = holder.value().getResultItem(registryAccess);
			if (result.getHoverName().getString().toLowerCase(Locale.ROOT).contains(query)) return true;
			ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(result.getItem());
			if (itemId.toString().toLowerCase(Locale.ROOT).contains(query)) return true;
		}
		return false;
	}

	private void setShownRecipes(List<RecipeCollection> recipes) {
		shownRecipes = recipes;

		maxPages = Mth.ceil(recipes.size() / (float) GRID_SIZE);
		if (maxPages <= getCurrentPage()) {
			resetPagination();
		}
	}

	public int getTabCount() {
		return tabs.size();
	}

	public BioForgeTab getTab(int tabIndex) {
		return tabs.get(tabIndex);
	}

	public int getActiveTab() {
		return activeTab;
	}

	public void setActiveTab(int tabIndex) {
		activeTab = tabIndex;
		resetPagination();
		updateAndSearchRecipes();
	}

	public boolean isActiveTab(int tabIndex) {
		return tabIndex == activeTab;
	}

	public void onRecipeBookUpdated() {
		fallbackCollections = null;
		updateAndSearchRecipes();
	}

	record RecipeSelection(@Nullable RecipeHolder<BioForgingRecipe> recipe, int tab, int index) {
		public static RecipeSelection EMPTY = new RecipeSelection(null, -1, -1);

		@Nullable
		public ResourceLocation getRecipeId() {
			return recipe != null ? recipe.id() : null;
		}
	}

}
