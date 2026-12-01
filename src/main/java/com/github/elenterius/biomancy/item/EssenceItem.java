package com.github.elenterius.biomancy.item;

import net.minecraft.world.item.component.TooltipDisplay;
import java.util.function.Consumer;
import com.github.elenterius.biomancy.util.EnchantmentUtil;
import com.github.elenterius.biomancy.block.modularlarynx.MobSoundType;
import com.github.elenterius.biomancy.client.util.ClientTextUtil;
import com.github.elenterius.biomancy.component.EssenceData;
import com.github.elenterius.biomancy.init.ModDataComponents;
import com.github.elenterius.biomancy.init.ModEnchantments;
import com.github.elenterius.biomancy.init.ModItems;
import com.github.elenterius.biomancy.util.ComponentUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class EssenceItem extends Item implements ItemTooltipStyleProvider {

	public EssenceItem(Properties properties) {
		super(properties);
	}

	public static ItemStack fromEntity(LivingEntity livingEntity, int surgicalPrecisionLevel, int lootingLevel) {
		int count = 1 + livingEntity.getRandom().nextInt(0, 1 + lootingLevel);

		float precisionFactor = (float) surgicalPrecisionLevel / EnchantmentUtil.getMaxLevel(livingEntity.registryAccess(), ModEnchantments.SURGICAL_PRECISION);
		int bonus = livingEntity.getRandom().nextFloat() < Mth.lerp(precisionFactor, 0.5f, 0.125f) ? 1 : 0;
		int tier = Mth.clamp(surgicalPrecisionLevel + bonus, 1, 3);

		EssenceItem essenceItem = ModItems.ESSENCE.get();
		ItemStack stack = new ItemStack(essenceItem, count);

		if (essenceItem.setEssenceData(stack, tier, livingEntity)) {
			if (tier >= 3 && livingEntity instanceof Player player) {
				EssenceData essenceData = stack.get(ModDataComponents.ESSENCE);
				if (essenceData != null) {
					stack.set(ModDataComponents.ESSENCE, essenceData.withPlayerName(player.getGameProfile().name()));
				}
			}
			return stack;
		}

		return ItemStack.EMPTY;
	}

	public static ItemStack fromEntityType(EntityType<?> entityType, UUID entityUUID) {
		return fromEntityType(entityType, entityUUID, 3);
	}

	public static ItemStack fromEntityType(EntityType<?> entityType, int essenceTier) {
		return fromEntityType(entityType, null, Mth.clamp(essenceTier, 0, 3));
	}

	private static ItemStack fromEntityType(EntityType<?> entityType, @Nullable UUID entityUUID, int essenceTier) {
		EssenceItem essenceItem = ModItems.ESSENCE.get();
		ItemStack stack = new ItemStack(essenceItem, 1);

		int[] colors = getEssenceColors(entityType, entityUUID, essenceTier);

		if (essenceItem.setEssenceData(stack, essenceTier, entityType, null, colors, null)) {
			return stack;
		}

		return ItemStack.EMPTY;
	}

	public static int[] getEssenceColors(LivingEntity livingEntity, int tier) {
		return getEssenceColors(livingEntity.getType(), livingEntity.getUUID(), tier);
	}

	public static int[] getEssenceColors(EntityType<?> entityType, @Nullable UUID entityUUID, int tier) {
		if (entityType == EntityTypes.PLAYER && entityUUID != null && tier >= 3) {
			return getEssenceColors(entityUUID);
		}
		return getEssenceColors(entityType);
	}

	public static int[] getEssenceColors(UUID uuid) {
		int background = (int) (uuid.getMostSignificantBits() & 0xffffff);
		int highlight = (int) (uuid.getLeastSignificantBits() & 0xffffff);
		return new int[]{background, highlight};
	}

	public static int[] getEssenceColors(EntityType<?> entityType) {
		if (entityType == EntityTypes.PLAYER) {
			return new int[]{0x00AFAF, 0x463AA5};
		}

		int[] eggColors = SpawnEggColors.get(EntityType.getKey(entityType));
		if (eggColors != null) {
			return new int[]{eggColors[0], eggColors[1]};
		}
		else {
			Identifier key = EntityType.getKey(entityType);
			int background = key.hashCode() & 0xffffff;
			int highlight = key.toString().hashCode() & 0xffffff;
			return new int[]{background, highlight};
		}
	}

	public boolean isValidSamplingTarget(LivingEntity livingEntity) {
		return true;
	}

	public boolean setEssenceData(ItemStack stack, int tier, LivingEntity livingEntity) {
		boolean isValidEntity = livingEntity.isAlive() && isValidSamplingTarget(livingEntity);
		if (!isValidEntity) return false;

		UUID entityUUID = tier >= 3 ? livingEntity.getUUID() : null;
		int[] colors = getEssenceColors(livingEntity, tier);

		CompoundTag mobSounds = MobSoundType.saveSounds(livingEntity);

		return setEssenceData(stack, tier, livingEntity.getType(), entityUUID, colors, mobSounds);
	}

	public boolean setEssenceData(ItemStack stack, int tier, EntityType<?> entityType, @Nullable UUID entityUUID, int[] colors, @Nullable CompoundTag mobSounds) {
		if (entityType != EntityTypes.PLAYER && !entityType.canSerialize()) return false;

		Identifier entityTypeId = EntityType.getKey(entityType);

		List<Integer> colorList = Arrays.stream(colors).boxed().toList();
		EssenceData essenceData = new EssenceData(entityTypeId, entityType.getDescriptionId(), Optional.ofNullable(entityUUID), colorList, Math.max(tier, 0), Optional.ofNullable(mobSounds), Optional.empty());
		stack.set(ModDataComponents.ESSENCE, essenceData);

		return true;

	}

	public boolean isValid(ItemStack stack) {
		return getEntityType(stack).isPresent();
	}

	public Optional<EntityType<?>> getEntityType(ItemStack stack) {
		EssenceData essenceData = stack.get(ModDataComponents.ESSENCE);
		if (essenceData == null) return Optional.empty();
		return essenceData.getEntityType();
	}

	public Optional<UUID> getEntityUUID(ItemStack stack) {
		EssenceData essenceData = stack.get(ModDataComponents.ESSENCE);
		if (essenceData == null) return Optional.empty();
		return essenceData.entityUUID();
	}

	public Optional<SoundEvent> getMobSound(ItemStack stack, MobSoundType soundType) {
		EssenceData essenceData = stack.get(ModDataComponents.ESSENCE);
		CompoundTag tag = essenceData != null ? essenceData.sounds().orElseGet(CompoundTag::new) : new CompoundTag();
		return Optional.ofNullable(soundType.getSound(tag));
	}

	public int getColor(ItemStack stack, int tintIndex) {
		EssenceData essenceData = stack.get(ModDataComponents.ESSENCE);
		if (essenceData != null && essenceData.colors().size() >= 2) {
			return tintIndex == 0 ? essenceData.colors().get(0) : essenceData.colors().get(1);
		}
		return -1;
	}

	public int[] getColors(ItemStack stack) {
		EssenceData essenceData = stack.get(ModDataComponents.ESSENCE);
		if (essenceData != null && !essenceData.colors().isEmpty()) {
			return essenceData.colorArray();
		}

		return new int[]{0xffff_ffff, 0xffff_ffff};
	}

	@Override
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag isAdvanced) {
		ClientTextUtil.getItemInfoTooltip(stack).forEach(tooltip);

		EssenceData essenceData = stack.get(ModDataComponents.ESSENCE);
		if (essenceData == null) return;

		if (essenceData.entityUUID().isPresent()) {
			tooltip.accept(ComponentUtil.EMPTY_LINE);

			UUID entityUUID = essenceData.entityUUID().get();

			if (essenceData.name().equals(EntityTypes.PLAYER.getDescriptionId()) && essenceData.playerName().isPresent()) {
				String name = essenceData.playerName().get();
				tooltip.accept(ComponentUtil.literal("Player: " + name).withStyle(ChatFormatting.GRAY));
			}
			else {
				tooltip.accept(ComponentUtil.literal("UUID: " + entityUUID).withStyle(ChatFormatting.GRAY));
			}
		}

		int tier = essenceData.tier();
		if (tier > 0) {
			tooltip.accept(ComponentUtil.EMPTY_LINE);
			tooltip.accept(ComponentUtil.literal("Tier: " + tier));
		}
	}

	@Override
	public Component getName(ItemStack stack) {
		EssenceData essenceData = stack.get(ModDataComponents.ESSENCE);

		if (essenceData == null) {
			return Component.translatable(getDescriptionId());
		}

		MutableComponent entityName = ComponentUtil.translatable(essenceData.name());

		if (essenceData.entityUUID().isPresent()) {
			return Component.translatable(getDescriptionId() + ".unique_mob", entityName);
		}

		return Component.translatable(getDescriptionId() + ".mob", entityName);
	}

}
