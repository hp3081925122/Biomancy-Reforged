package com.github.elenterius.biomancy.block.modularlarynx;

import com.github.elenterius.biomancy.inventory.compat.IItemHandlerModifiable;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.core.HolderLookup;
import com.github.elenterius.biomancy.init.ModBlockEntities;
import com.github.elenterius.biomancy.inventory.SingleItemStackHandler;
import com.github.elenterius.biomancy.item.EssenceItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import com.github.elenterius.biomancy.inventory.compat.IItemHandler;
import org.jspecify.annotations.Nullable;

import java.util.Optional;
import java.util.function.Predicate;

public class ModularLarynxBlockEntity extends BlockEntity {

	public static final String INVENTORY_TAG = "inventory";
	public static final String SOUND_EVENT_TAG = "sound_event";

	public static final Predicate<ItemStack> VALID_ITEM = stack -> stack.getItem() instanceof EssenceItem;

	private final SingleItemStackHandler inventory;

	private SoundEvent soundEvent;

	public ModularLarynxBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.MODULAR_LARYNX.get(), pos, state);
		inventory = new SingleItemStackHandler() {
			@Override
			public int getSlotLimit(int slot) {
				return 1;
			}

			@Override
			public boolean isItemValid(ItemStack stack) {
				return VALID_ITEM.test(stack);
			}

			@Override
			protected void onContentsChanged() {
				updateSounds();
				setChanged();
			}
		};

		soundEvent = ModularLarynxBlock.getMobSoundType(state).getSoundFallback();
	}

	public boolean isInventoryEmpty() {
		return inventory.isEmpty();
	}

	public ItemStack insertItemStack(ItemStack stack) {
		return inventory.insertItem(stack, false);
	}

	protected void updateSounds() {
		ItemStack stack = inventory.getStack();
		MobSoundType mobSoundType = ModularLarynxBlock.getMobSoundType(getBlockState());

		if (stack.getItem() instanceof EssenceItem essenceItem) {
			soundEvent = essenceItem
					.getMobSound(stack, mobSoundType)
					.orElse(mobSoundType.getSoundFallback());
		}
		else {
			soundEvent = mobSoundType.getSoundFallback();
		}
	}

	public boolean playSound(float volume, float pitch) {
		if (level == null || level.isClientSide()) return false;

		BlockPos pos = getBlockPos();
		double x = pos.getX() + 0.5d;
		double y = pos.getY() + 0.5d;
		double z = pos.getZ() + 0.5d;
		level.playSound(null, x, y, z, soundEvent, SoundSource.RECORDS, volume, pitch);

		return true;
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		inventory.serialize(output.child(INVENTORY_TAG));
		output.putString(SOUND_EVENT_TAG, soundEvent.location().toString());
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		inventory.deserialize(input.childOrEmpty(INVENTORY_TAG));
		soundEvent = deserializeSoundEvent(input.getStringOr(SOUND_EVENT_TAG, "")).orElseGet(() -> ModularLarynxBlock.getMobSoundType(getBlockState()).getSoundFallback());
	}

	public Optional<SoundEvent> deserializeSoundEvent(String stringKey) {
		Identifier key = Identifier.tryParse(stringKey);
		if (key != null) {
			return BuiltInRegistries.SOUND_EVENT.getOptional(key);
		}
		return Optional.empty();
	}

	public void dropInventoryContents(Level level, BlockPos pos) {
		ItemStack stack = inventory.extractItem(inventory.getMaxAmount(), false);
		if (!stack.isEmpty()) {
			Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
		}
	}

	public void giveInventoryContentsTo(Level level, BlockPos pos, Player player) {
		ItemStack stack = inventory.extractItem(inventory.getMaxAmount(), false);
		if (!stack.isEmpty() && !player.addItem(stack)) {
			player.drop(stack, false, net.minecraft.util.Prediction.SERVER_ONLY);
		}
	}

	public @Nullable IItemHandlerModifiable getItemHandler(@Nullable Direction side) {
		if (isRemoved()) return null;
		return inventory;
	}

	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		if (level != null) {
			dropInventoryContents(level, pos);
		}
	}
}
