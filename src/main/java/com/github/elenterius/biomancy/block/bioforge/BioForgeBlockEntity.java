package com.github.elenterius.biomancy.block.bioforge;

import com.github.elenterius.biomancy.inventory.compat.IItemHandlerModifiable;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.core.HolderLookup;
import com.github.elenterius.biomancy.BiomancyMod;
import com.github.elenterius.biomancy.api.nutrients.FuelHandler;
import com.github.elenterius.biomancy.api.nutrients.FuelHandlerImpl;
import com.github.elenterius.biomancy.init.ModBlockEntities;
import com.github.elenterius.biomancy.inventory.InventoryHandler;
import com.github.elenterius.biomancy.inventory.InventoryHandlers;
import com.github.elenterius.biomancy.inventory.ItemHandlerUtil;
import com.github.elenterius.biomancy.menu.BioForgeMenu;
import com.github.elenterius.biomancy.util.PlayerInteractionPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import com.github.elenterius.biomancy.inventory.compat.IItemHandler;
import org.jspecify.annotations.Nullable;
import com.geckolib.animatable.GeoBlockEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.util.GeckoLibUtil;

import java.util.Objects;

public class BioForgeBlockEntity extends BlockEntity implements MenuProvider, PlayerInteractionPredicate, Nameable, GeoBlockEntity {

	public static final int FUEL_SLOTS = 1;
	public static final int MAX_FUEL = 1_000;
	static final int OPENERS_CHANGE_EVENT = 1;

	protected final int tickOffset = BiomancyMod.GLOBAL_RANDOM.nextInt(20);

	private final BioForgeStateData stateData;
	private final FuelHandlerImpl fuelHandler;
	private final InventoryHandler<?> fuelInventory;

	private final ContainerOpenersCounter openersCounter = new ContainerOpenersCounter() {

		@Override
		protected void onOpen(Level level, BlockPos pos, BlockState state) {
		}

		@Override
		protected void onClose(Level level, BlockPos pos, BlockState state) {
		}

		@Override
		protected void openerCountChanged(Level level, BlockPos pos, BlockState state, int prevOpenCount, int openCount) {
			if (openCount != prevOpenCount) {
				level.blockEvent(BioForgeBlockEntity.this.worldPosition, state.getBlock(), OPENERS_CHANGE_EVENT, openCount);
			}
		}

		@Override
		public boolean isOwnContainer(Player player) {
			if (player.containerMenu instanceof BioForgeMenu menu) {
				return menu.getStateData() == stateData;
			}
			return false;
		}
	};

	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

	protected int ticks = tickOffset;
	private boolean playWorkingAnimation = false;
	private int nearbyTimer = -10;

	public BioForgeBlockEntity(BlockPos worldPosition, BlockState blockState) {
		super(ModBlockEntities.BIO_FORGE.get(), worldPosition, blockState);
		fuelInventory = InventoryHandlers.filterFuel(FUEL_SLOTS, this::onInventoryChanged);

		fuelHandler = FuelHandlerImpl.createNutrientFuelHandler(MAX_FUEL, this::setChanged);
		stateData = new BioForgeStateData(fuelHandler);
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, BioForgeBlockEntity entity) {
		entity.serverTick((ServerLevel) level);
	}

	public static void clientTick(Level level, BlockPos pos, BlockState state, BioForgeBlockEntity entity) {
		entity.clientTick(level);
	}

	@Override
	public boolean triggerEvent(int id, int type) {
		if (id == OPENERS_CHANGE_EVENT) {
			playWorkingAnimation = type > 0;
			return true;
		}
		return super.triggerEvent(id, type);
	}

	@Override
	public boolean canPlayerInteract(Player player) {
		if (level == null || level.getBlockEntity(worldPosition) != this) return false;
		return player.distanceToSqr(Vec3.atCenterOf(worldPosition)) < 8d * 8d;
	}

	protected void onInventoryChanged() {
		if (level != null && !level.isClientSide()) setChanged();
	}

	public void startOpen(Player player) {
		if (remove || player.isSpectator()) return;
		openersCounter.incrementOpeners(player, Objects.requireNonNull(getLevel()), getBlockPos(), getBlockState(), player.getContainerInteractionRange());
	}

	public void stopOpen(Player player) {
		if (remove || player.isSpectator()) return;
		openersCounter.decrementOpeners(player, Objects.requireNonNull(getLevel()), getBlockPos(), getBlockState());
	}

	public void recheckOpen() {
		if (remove) return;
		openersCounter.recheckOpeners(Objects.requireNonNull(getLevel()), getBlockPos(), getBlockState());
	}

	@Nullable
	@Override
	public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
		return BioForgeMenu.createServerMenu(containerId, playerInventory, this);
	}

	public InventoryHandler<?> getFuelInventory() {
		return fuelInventory;
	}

	public BioForgeStateData getStateData() {
		return stateData;
	}

	protected void serverTick(ServerLevel level) {
		ticks++;
		if (ticks % 8 == 0) {
			refuel();
		}
	}

	protected FuelHandler getFuelHandler() {
		return fuelHandler;
	}

	public void refuel() {
		if (getFuelHandler().getFuelAmount() < getFuelHandler().getMaxFuelAmount()) {
			ItemStack stack = getStackInFuelSlot();
			if (getFuelHandler().isValidFuel(stack)) {
				ItemStack remainder = getFuelHandler().addFuel(stack);
				if (remainder.getCount() != stack.getCount()) {
					setStackInFuelSlot(remainder);
					setChanged();
				}
			}
		}
	}

	public int getMaxFuelAmount() {
		return MAX_FUEL;
	}

	public ItemStack getStackInFuelSlot() {
		return fuelInventory.getStackInSlot(0);
	}

	public void setStackInFuelSlot(ItemStack stack) {
		fuelInventory.setStackInSlot(0, stack);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		fuelHandler.serialize(output.child("Fuel"));
		fuelInventory.serialize(output.child("FuelSlots"));
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		fuelHandler.deserialize(input.childOrEmpty("Fuel"));
		fuelInventory.deserialize(input.childOrEmpty("FuelSlots"));
	}

	public void dropAllInvContents(Level level, BlockPos pos) {
		ItemHandlerUtil.dropContents(level, pos, fuelInventory);
	}

	@Override
	public Component getDisplayName() {
		return getName();
	}

	@Override
	public Component getName() {
		return BiomancyMod.translatableFrom("container", "bio_forge");
	}

	protected void clientTick(Level level) {
		if (playWorkingAnimation) return;

		BlockPos pos = getBlockPos();
		Player player = level.getNearestPlayer(pos.getX() + 0.5d, pos.getY() + 0.5d, pos.getZ() + 0.5d, 4.5d, false);
		nearbyTimer = Mth.clamp(nearbyTimer + (player != null ? 1 : -1), -10, 10);
	}

	private <T extends BioForgeBlockEntity> PlayState handleAnimationState(AnimationTest<T> state) {

		if (playWorkingAnimation) {
			return state.setAndContinue(Animations.WORKING);
		}

		if (nearbyTimer > 0) {
			if (state.isCurrentAnimation(Animations.WORKING)) return state.setAndContinue(Animations.UNFOLDED);

			if (!state.isCurrentAnimation(Animations.UNFOLDED) && !state.isCurrentAnimation(Animations.UNFOLDING)) {
				return state.setAndContinue(Animations.UNFOLDING);
			}

			return state.setAndContinue(Animations.UNFOLDED);
		}
		else {
			if (!state.isCurrentAnimation(Animations.FOLDED) && !state.isCurrentAnimation(Animations.FOLDING)) {
				return state.setAndContinue(Animations.FOLDING);
			}

			return state.setAndContinue(Animations.FOLDED);
		}
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		AnimationController<BioForgeBlockEntity> controller = new AnimationController<>(Animations.MAIN_CONTROLLER, 10, this::handleAnimationState);
		controller.setAnimation(Animations.FOLDED);
		controllers.add(controller);
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return cache;
	}

	protected static class Animations {
		protected static final String MAIN_CONTROLLER = "main";
		protected static final RawAnimation UNFOLDING = RawAnimation.begin().thenPlay("bio_forge.unfold").thenLoop("bio_forge.idle");
		protected static final RawAnimation UNFOLDED = RawAnimation.begin().thenLoop("bio_forge.idle");
		protected static final RawAnimation FOLDING = RawAnimation.begin().thenPlay("bio_forge.fold").thenLoop("bio_forge.folded_state");
		protected static final RawAnimation FOLDED = RawAnimation.begin().thenLoop("bio_forge.folded_state");
		protected static final RawAnimation WORKING = RawAnimation.begin().thenLoop("bio_forge.working");

		private Animations() {}

	}

	public @Nullable IItemHandlerModifiable getItemHandler(@Nullable Direction side) {
		if (isRemoved()) return null;
		if (side != null && side.getAxis().isHorizontal()) return fuelInventory;
		return null;
	}

	public @Nullable ResourceHandler<FluidResource> getFluidHandler(@Nullable Direction side) {
		if (isRemoved()) return null;
		return fuelHandler.getFluidConsumer();
	}

	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		if (level != null) {
			dropAllInvContents(level, pos);
		}
	}
}
