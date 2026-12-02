package com.github.elenterius.biomancy.block.biolab;

import com.github.elenterius.biomancy.inventory.compat.IItemHandlerModifiable;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.core.HolderLookup;
import com.github.elenterius.biomancy.BiomancyMod;
import com.github.elenterius.biomancy.api.nutrients.FuelHandler;
import com.github.elenterius.biomancy.api.nutrients.FuelHandlerImpl;
import com.github.elenterius.biomancy.api.nutrients.Nutrients;
import com.github.elenterius.biomancy.block.base.MachineBlock;
import com.github.elenterius.biomancy.block.base.MachineBlockEntity;
import com.github.elenterius.biomancy.crafting.IngredientStack;
import com.github.elenterius.biomancy.crafting.recipe.BioBrewingRecipe;
import com.github.elenterius.biomancy.crafting.recipe.PotionSerumRecipes;
import com.github.elenterius.biomancy.crafting.recipe.SimpleRecipeType;
import com.github.elenterius.biomancy.init.ModBlockEntities;
import com.github.elenterius.biomancy.init.ModRecipes;
import com.github.elenterius.biomancy.init.ModSoundEvents;
import com.github.elenterius.biomancy.inventory.BehavioralItemHandler;
import com.github.elenterius.biomancy.inventory.InventoryHandler;
import com.github.elenterius.biomancy.inventory.InventoryHandlers;
import com.github.elenterius.biomancy.inventory.ItemHandlerUtil;
import com.github.elenterius.biomancy.menu.BioLabMenu;
import com.github.elenterius.biomancy.sounds.LoopingSoundHelper;
import com.github.elenterius.biomancy.sounds.SoundUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import com.github.elenterius.biomancy.inventory.compat.IItemHandler;
import com.github.elenterius.biomancy.inventory.compat.CombinedInvWrapper;
import com.github.elenterius.biomancy.inventory.compat.RangedWrapper;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jspecify.annotations.Nullable;
import com.geckolib.animatable.GeoBlockEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.util.GeckoLibUtil;

import java.util.List;

public class BioLabBlockEntity extends MachineBlockEntity<BioBrewingRecipe, BioLabStateData> implements MenuProvider, GeoBlockEntity {

	public static final int FUEL_SLOTS = 1;
	public static final int INPUT_SLOTS = BioBrewingRecipe.MAX_INGREDIENTS + BioBrewingRecipe.MAX_REACTANT;
	public static final int OUTPUT_SLOTS = 1;

	public static final int MAX_FUEL = 1_000;

	public static final DeferredHolder<RecipeType<?>, SimpleRecipeType.AdvancedRecipeType<BioBrewingRecipe>> RECIPE_TYPE = ModRecipes.BIO_BREWING_RECIPE_TYPE;

	protected static final RawAnimation WORKING_ANIM = RawAnimation.begin().thenLoop("bio_lab.working");
	protected static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("bio_lab.idle");

	private final BioLabStateData stateData;
	private final FuelHandlerImpl fuelHandler;
	private final InventoryHandler<?> fuelInventory;

	private final InventoryHandler<BehavioralItemHandler.LockableItemStackFilterInput> inputInventory;

	private final InventoryHandler<?> outputInventory;

	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	private LoopingSoundHelper loopingSoundHelper = LoopingSoundHelper.NULL;

	private final IItemHandlerModifiable combinedInventory;

	public BioLabBlockEntity(BlockPos worldPosition, BlockState blockState) {
		super(ModBlockEntities.BIO_LAB.get(), worldPosition, blockState);

		inputInventory = InventoryHandlers.lockableFilterInput(INPUT_SLOTS, this::onInventoryChanged);

		outputInventory = InventoryHandlers.denyInput(OUTPUT_SLOTS, this::onInventoryChanged);

		fuelInventory = InventoryHandlers.filterFuel(FUEL_SLOTS, this::onInventoryChanged);

		fuelHandler = FuelHandlerImpl.createNutrientFuelHandler(MAX_FUEL, this::setChanged);

		stateData = new BioLabStateData(fuelHandler, inputInventory.get());
		combinedInventory = createCombinedInventory();
	}

	private IItemHandlerModifiable createCombinedInventory() {
		return new CombinedInvWrapper(
				fuelInventory,
				new RangedWrapper(inputInventory, inputInventory.getSlots() - 1, inputInventory.getSlots())) {
					@Override
					public boolean isItemValid(int slot, ItemStack stack) {
						return !Nutrients.FUEL_PREDICATE.test(stack) && super.isItemValid(slot, stack);
					}
				};
	}

	@Override
	public void onLoad() {
		if (level != null && level.isClientSide()) {
			loopingSoundHelper = SoundUtil.Client.createLoopingSoundHandler();
		}
	}

	@Override
	public Component getDisplayName() {
		return getName();
	}

	@Override
	public Component getName() {
		return BiomancyMod.translatableFrom("container", "bio_lab");
	}

	@Nullable
	@Override
	public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
		return BioLabMenu.createServerMenu(containerId, playerInventory, this);
	}

	@Override
	public BioLabStateData getStateData() {
		return stateData;
	}

	@Override
	public InventoryHandler<BehavioralItemHandler.LockableItemStackFilterInput> getInputInventory() {
		return inputInventory;
	}

	public InventoryHandler<?> getFuelInventory() {
		return fuelInventory;
	}

	public InventoryHandler<?> getOutputInventory() {
		return outputInventory;
	}

	@Override
	protected FuelHandler getFuelHandler() {
		return fuelHandler;
	}

	@Override
	public ItemStack getStackInFuelSlot() {
		return fuelInventory.getStackInSlot(0);
	}

	@Override
	public void setStackInFuelSlot(ItemStack stack) {
		fuelInventory.setStackInSlot(0, stack);
	}

	@Override
	protected boolean doesRecipeResultFitIntoOutputInv(BioBrewingRecipe craftingGoal, ItemStack stackToCraft) {
		return ItemHandlerUtil.doesItemFit(outputInventory.getRaw(), 0, stackToCraft);
	}

	@Override
	protected @Nullable RecipeHolder<BioBrewingRecipe> resolveRecipeFromInput(Level level) {
		return RECIPE_TYPE.get()
				.getBestRecipeFor(level, inputInventory.getRecipeWrapper())
				.orElseGet(() -> PotionSerumRecipes.getRecipeFor(level, inputInventory.getRecipeWrapper()));
	}

	@Override
	protected boolean doesRecipeMatchInput(BioBrewingRecipe recipeToTest, Level level) {
		return recipeToTest.matches(inputInventory.getRecipeWrapper(), level);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		stateData.serialize(output);
		fuelHandler.serialize(output.child("Fuel"));
		fuelInventory.serialize(output.child("FuelSlots"));
		inputInventory.serialize(output.child("InputSlots"));
		outputInventory.serialize(output.child("OutputSlots"));
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		stateData.deserialize(input);
		fuelHandler.deserialize(input.childOrEmpty("Fuel"));
		fuelInventory.deserialize(input.childOrEmpty("FuelSlots"));
		inputInventory.deserialize(input.childOrEmpty("InputSlots"));
		outputInventory.deserialize(input.childOrEmpty("OutputSlots"));
	}

	@Override
	public void dropAllInvContents(Level level, BlockPos pos) {
		ItemHandlerUtil.dropContents(level, pos, fuelInventory);
		ItemHandlerUtil.dropContents(level, pos, inputInventory);
		ItemHandlerUtil.dropContents(level, pos, outputInventory);
	}

	@Override
	protected boolean craftRecipe(BioBrewingRecipe recipeToCraft, Level level) {
		ItemStack result = recipeToCraft.getResultItem(level.registryAccess()).copy();
		if (result.isEmpty() || !doesRecipeResultFitIntoOutputInv(recipeToCraft, result)) {
			return false;
		}

		List<IngredientStack> ingredients = recipeToCraft.getIngredientQuantities();
		int[] ingredientCost = new int[ingredients.size()];
		for (int i = 0; i < ingredients.size(); i++) {
			ingredientCost[i] = ingredients.get(i).count();
		}

		final int lastIndex = inputInventory.getSlots() - 1;
		inputInventory.extractItem(lastIndex, 1, false);

		for (int idx = 0; idx < lastIndex; idx++) {
			final ItemStack foundStack = inputInventory.getStackInSlot(idx);
			if (!foundStack.isEmpty()) {
				for (int i = 0; i < ingredients.size(); i++) {
					int remainingCost = ingredientCost[i];
					if (remainingCost > 0 && ingredients.get(i).testItem(foundStack)) {
						int amount = Math.min(remainingCost, foundStack.getCount());
						inputInventory.extractItem(idx, amount, false);
						ingredientCost[i] -= amount;
						break;
					}
				}
			}
		}

		outputInventory.getRaw().insertItem(0, result, false);

		SoundUtil.Server.playBlockSound((ServerLevel) level, getBlockPos(), ModSoundEvents.BIO_LAB_CRAFTING_COMPLETED);

		setChanged();
		return true;
	}

	private <T extends BioLabBlockEntity> PlayState handleAnimationState(AnimationTest<T> event) {
		boolean isCrafting = getBlockState().getValue(MachineBlock.CRAFTING);

		if (isCrafting) {
			event.controller().setAnimation(WORKING_ANIM);
			loopingSoundHelper.startLoop(this, ModSoundEvents.BIO_LAB_CRAFTING.get(), 0.65f);
		}
		else {
			event.controller().setAnimation(IDLE_ANIM);
			loopingSoundHelper.stopLoop();
		}

		return PlayState.CONTINUE;
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<BioLabBlockEntity>("main", 0, this::handleAnimationState));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return cache;
	}

	@Override
	public void setRemoved() {
		if (level != null && level.isClientSide()) {
			loopingSoundHelper.clear();
		}
		super.setRemoved();
	}

	public @Nullable IItemHandlerModifiable getItemHandler(@Nullable Direction side) {
		if (isRemoved()) return null;
		if (side == null || side == Direction.DOWN) return outputInventory;
		if (side == Direction.UP) return inputInventory;
		return combinedInventory;
	}

	public @Nullable ResourceHandler<FluidResource> getFluidHandler(@Nullable Direction side) {
		if (isRemoved()) return null;
		return fuelHandler.getFluidConsumer();
	}

}
