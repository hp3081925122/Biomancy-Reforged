package com.github.elenterius.biomancy.crafting.recipe;

import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.UUIDUtil;
import com.github.elenterius.biomancy.util.BlockItemUtil;
import com.github.elenterius.biomancy.block.membrane.BiometricMembraneBlock;
import com.github.elenterius.biomancy.block.membrane.BiometricMembraneBlockEntity;
import com.github.elenterius.biomancy.init.ModItems;
import com.github.elenterius.biomancy.init.ModRecipes;
import com.github.elenterius.biomancy.item.EssenceItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.Optional;
import java.util.UUID;

public class BiometricMembraneRecipe extends CustomRecipe {

	public static final BiometricMembraneRecipe INSTANCE = new BiometricMembraneRecipe();
	public static final MapCodec<BiometricMembraneRecipe> MAP_CODEC = MapCodec.unit(INSTANCE);
	public static final StreamCodec<RegistryFriendlyByteBuf, BiometricMembraneRecipe> STREAM_CODEC = StreamCodec.unit(INSTANCE);
	public static final RecipeSerializer<BiometricMembraneRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

	@Override
	public boolean matches(CraftingInput container, Level level) {
		if (!canCraftInDimensions(container.width(), container.height())) return false;

		ItemStack membrane = ItemStack.EMPTY;
		ItemStack essence = ItemStack.EMPTY;
		ItemStack inversion = ItemStack.EMPTY;

		for (int i = 0; i < container.size(); i++) {
			ItemStack stack = container.getItem(i);
			if (stack.isEmpty()) continue;

			if (stack.is(ModItems.BIOMETRIC_MEMBRANE.get())) {
				if (!membrane.isEmpty()) return false;
				membrane = stack;
			}
			else if (stack.getItem() instanceof EssenceItem) {
				if (!essence.isEmpty()) return false;
				essence = stack;
			}
			else if (stack.is(Items.REDSTONE_TORCH)) {
				if (!inversion.isEmpty()) return false;
				inversion = stack;
			}
			else return false;
		}

		if (membrane.isEmpty()) return false;

		if (essence.isEmpty() && inversion.isEmpty()) {
			return BlockItemUtil.getBlockEntityData(membrane) != null;
		}

		return true;
	}

	@Override
	public ItemStack assemble(CraftingInput container) {
		ItemStack membrane = ItemStack.EMPTY;
		ItemStack essence = ItemStack.EMPTY;
		ItemStack inversion = ItemStack.EMPTY;

		for (int i = 0; i < container.size(); i++) {
			ItemStack stack = container.getItem(i);
			if (stack.isEmpty()) continue;

			if (stack.is(ModItems.BIOMETRIC_MEMBRANE.get())) {
				if (!membrane.isEmpty()) return ItemStack.EMPTY;
				membrane = stack;
			}
			else if (stack.getItem() instanceof EssenceItem) {
				if (!essence.isEmpty()) return ItemStack.EMPTY;
				essence = stack;
			}
			else if (stack.is(Items.REDSTONE_TORCH)) {
				if (!inversion.isEmpty()) return ItemStack.EMPTY;
				inversion = stack;
			}
			else return ItemStack.EMPTY;
		}

		return !membrane.isEmpty() ? createItem(membrane, essence, inversion) : ItemStack.EMPTY;
	}

	public ItemStack createItem(ItemStack membrane, ItemStack essenceStack, ItemStack inversionStack) {
		CompoundTag compoundTag = BlockItemUtil.getBlockEntityData(membrane);
		CompoundTag tag = compoundTag != null ? compoundTag.getCompoundOrEmpty(BiometricMembraneBlockEntity.MEMBRANE_KEY) : new CompoundTag();

		Identifier entityTypeId = Identifier.tryParse(tag.getStringOr(BiometricMembraneBlockEntity.ENTITY_TYPE_KEY, ""));
		EntityType<?> entityType = entityTypeId != null ? BuiltInRegistries.ENTITY_TYPE.getOptional(entityTypeId).orElse(null) : null;
		UUID entityUUID = tag.read(BiometricMembraneBlockEntity.ENTITY_UUID_KEY, UUIDUtil.CODEC).isPresent() ? tag.read(BiometricMembraneBlockEntity.ENTITY_UUID_KEY, UUIDUtil.CODEC).orElseThrow() : null;
		int[] entityColors = tag.getIntArray(BiometricMembraneBlockEntity.ENTITY_COLORS_KEY).isPresent() ? tag.getIntArray(BiometricMembraneBlockEntity.ENTITY_COLORS_KEY).orElseThrow() : BiometricMembraneBlockEntity.DEFAULT_COLORS;
		boolean isInverted = tag.getBooleanOr(BiometricMembraneBlockEntity.IS_INVERTED_KEY, false);

		if (essenceStack.getItem() instanceof EssenceItem essenceItem) {
			Optional<EntityType<?>> optional = essenceItem.getEntityType(essenceStack);
			if (optional.isPresent()) {
				entityType = optional.orElse(null);
				entityUUID = essenceItem.getEntityUUID(essenceStack).orElse(null);
				entityColors = essenceItem.getColors(essenceStack);
			}
		}

		if (inversionStack.is(Items.REDSTONE_TORCH)) {
			isInverted = !isInverted;
		}

		if (essenceStack.isEmpty() && inversionStack.isEmpty()) {
			return new ItemStack(ModItems.BIOMETRIC_MEMBRANE.get());
		}

		return BiometricMembraneBlock.createItem(entityType, entityUUID, entityColors, isInverted);
	}

	public boolean canCraftInDimensions(int width, int height) {
		return width * height >= 4;
	}

	@Override
	public RecipeSerializer<BiometricMembraneRecipe> getSerializer() {
		return ModRecipes.BIOMETRIC_MEMBRANE_CRAFTING_SERIALIZER.get();
	}

}
