package com.github.elenterius.biomancy.datagen.loot;

import com.github.elenterius.biomancy.BiomancyMod;
import com.github.elenterius.biomancy.init.ModItems;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class ModDespoilLoot extends DespoilLootProvider {

	protected static final Set<EntityType<?>> BONE_MARROW_MOBS = Set.of(
			EntityTypes.SKELETON_HORSE, EntityTypes.SKELETON, EntityTypes.STRAY,
			EntityTypes.WARDEN
	);

	protected static final Set<EntityType<?>> WITHERED_BONE_MARROW_MOBS = Set.of(
			EntityTypes.WITHER_SKELETON, EntityTypes.WITHER
	);

	protected static final Set<EntityType<?>> TOXIC_MOBS = Set.of(
			EntityTypes.CAVE_SPIDER,
			EntityTypes.PUFFERFISH,
			EntityTypes.BEE
	);

	protected static final Set<EntityType<?>> VOLATILE_MOBS = Set.of(
			EntityTypes.CREEPER,
			EntityTypes.GHAST, EntityTypes.BLAZE,
			EntityTypes.WITHER, EntityTypes.ENDER_DRAGON
	);

	protected static final Set<EntityType<?>> SHARP_CLAW_MOBS = Set.of(
			EntityTypes.BAT, EntityTypes.PARROT,
			EntityTypes.CAT, EntityTypes.OCELOT,
			EntityTypes.WOLF, EntityTypes.FOX,
			EntityTypes.POLAR_BEAR, EntityTypes.PANDA,
			EntityTypes.ENDER_DRAGON
	);

	protected static final Set<EntityType<?>> SHARP_FANG_MOBS = Set.of(
			EntityTypes.BAT,
			EntityTypes.CAT, EntityTypes.OCELOT,
			EntityTypes.WOLF, EntityTypes.FOX,
			EntityTypes.POLAR_BEAR, EntityTypes.PANDA,
			EntityTypes.HOGLIN, EntityTypes.ZOGLIN,
			EntityTypes.ENDER_DRAGON
	);

	protected static final Set<EntityType<?>> INVALID_MOBS_FOR_MEATY_LOOT = Set.of(
			EntityTypes.SLIME, EntityTypes.MAGMA_CUBE,
			EntityTypes.IRON_GOLEM, EntityTypes.SNOW_GOLEM, EntityTypes.SHULKER,
			EntityTypes.VEX, EntityTypes.GHAST, EntityTypes.ALLAY, EntityTypes.PHANTOM,
			EntityTypes.BLAZE,
			EntityTypes.HUSK, EntityTypes.DROWNED, EntityTypes.ZOMBIE, EntityTypes.ZOMBIE_HORSE, EntityTypes.ZOMBIE_VILLAGER,
			EntityTypes.SKELETON, EntityTypes.SKELETON_HORSE, EntityTypes.STRAY, EntityTypes.WITHER_SKELETON, EntityTypes.WITHER,
			EntityTypes.WARDEN,
			EntityTypes.CREEPER
	);

	public ModDespoilLoot(LootTableSubProvider.Context context) {
		super(context);
	}

	public ModDespoilLoot(HolderLookup.Provider registries) {
		super(registries);
	}

	@Override
	public void generate() {
		Set<String> validNamespaces = Set.of("minecraft", BiomancyMod.MOD_ID);
		Predicate<EntityType<?>> allowedNamespace = entityType -> validNamespaces.contains(Objects.requireNonNull(BuiltInRegistries.ENTITY_TYPE.getKey(entityType)).getNamespace());

		Predicate<EntityType<?>> validEntityType = entityType -> entityType.getCategory() != MobCategory.MISC;
		Predicate<EntityType<?>> ignoreEntityType = entityType -> entityType != EntityTypes.WARDEN;

		BuiltInRegistries.ENTITY_TYPE.stream()
				.filter(allowedNamespace)
				.filter(validEntityType)
				.filter(ignoreEntityType)
				.forEach(this::add);

		add(EntityTypes.PLAYER);
		add(EntityTypes.VILLAGER);

		add(EntityTypes.WARDEN, lootTable -> lootTable.withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add(LootItem.lootTableItem(Items.ECHO_SHARD))));
	}

	protected void add(EntityType<?> entityType) {
		add(entityType, createLootTable(entityType));
	}

	protected void add(EntityType<?> entityType, Consumer<LootTable.Builder> consumer) {
		LootTable.Builder lootTable = createLootTable(entityType);
		consumer.accept(lootTable);
		add(entityType, lootTable);
	}

	protected LootTable.Builder createLootTable(EntityType<?> entityType) {
		LootTable.Builder lootTable = LootTable.lootTable();

		EntityType<? extends LivingEntity> livingEntityType = (EntityType<? extends LivingEntity>) entityType;

		createCommonPool(livingEntityType).ifPresent(lootTable::withPool);
		createSpecialPool(livingEntityType).ifPresent(lootTable::withPool);

		return lootTable;
	}

	protected Optional<LootPool.Builder> createCommonPool(EntityType<? extends LivingEntity> entityType) {
		LootPool.Builder builder = LootPool.lootPool().setRolls(ContextIntProviders.exactly(1));
		boolean hasLoot = false;

		AttributeSupplier baseAttributes = DefaultAttributes.getSupplier(entityType);
		final double attackDamage = baseAttributes.hasAttribute(Attributes.ATTACK_DAMAGE) ? baseAttributes.getValue(Attributes.ATTACK_DAMAGE) : 0;

		final float volume = entityType.getWidth() * entityType.getHeight() * entityType.getWidth();
		final float fangMultiplier = 0.825f;
		final float clawMultiplier = 7f;
		final float marrowMultiplier = 2.9f;
		final float sinewMultiplier = 7f;
		final float bileGlandMultiplier = 0.5f;

		final boolean hasToxinGland = TOXIC_MOBS.contains(entityType);
		final boolean hasVolatileGland = VOLATILE_MOBS.contains(entityType);

		if (SHARP_FANG_MOBS.contains(entityType)) {
			int minCount = 1;
			int maxCount = Mth.ceil(Math.log(volume * fangMultiplier + 1));

			if (attackDamage >= 5d) minCount += 1;
			if (attackDamage >= 3d) maxCount += 1;

			Holder<ContextIntProvider> countProvider = maxCount > minCount ? ContextIntProviders.between(minCount, maxCount) : ContextIntProviders.exactly(minCount);

			builder.add(
					LootItem.lootTableItem(ModItems.MOB_FANG.get()).setWeight(144)
							.apply(SetItemCountFunction.setCount(countProvider))
							.apply(EnchantedCountIncreaseFunction.lootingMultiplier(enchantments, ContextFloatProviders.between(0, 1)))
			);

			despoilDropSources.computeIfAbsent(ModItems.MOB_FANG.get(), k -> new HashSet<>()).add(entityType);

			hasLoot = true;
		}

		if (SHARP_CLAW_MOBS.contains(entityType)) {
			int minCount = 1;
			int maxCount = Mth.ceil(Math.log(volume * clawMultiplier + 1));

			if (attackDamage >= 5d) minCount += 1;
			if (attackDamage >= 3d) maxCount += 1;

			Holder<ContextIntProvider> countProvider = maxCount > minCount ? ContextIntProviders.between(minCount, maxCount) : ContextIntProviders.exactly(minCount);

			builder.add(
					LootItem.lootTableItem(ModItems.MOB_CLAW.get()).setWeight(150)
							.apply(SetItemCountFunction.setCount(countProvider))
							.apply(EnchantedCountIncreaseFunction.lootingMultiplier(enchantments, ContextFloatProviders.between(0, 1)))
			);

			despoilDropSources.computeIfAbsent(ModItems.MOB_CLAW.get(), k -> new HashSet<>()).add(entityType);

			hasLoot = true;
		}

		if (volume >= 0.25f && !INVALID_MOBS_FOR_MEATY_LOOT.contains(entityType)) {
			int maxCount = Mth.ceil(Math.log(volume * sinewMultiplier + 1));
			Holder<ContextIntProvider> countProvider = maxCount > 1 ? ContextIntProviders.between(1, maxCount) : ContextIntProviders.exactly(1);

			builder.add(
					LootItem.lootTableItem(ModItems.MOB_SINEW.get()).setWeight(50)
							.apply(SetItemCountFunction.setCount(countProvider))
							.apply(EnchantedCountIncreaseFunction.lootingMultiplier(enchantments, ContextFloatProviders.between(0, 1)))
			);

			despoilDropSources.computeIfAbsent(ModItems.MOB_SINEW.get(), k -> new HashSet<>()).add(entityType);

			hasLoot = true;
		}

		if (volume >= 0.25f && !hasToxinGland && !hasVolatileGland && !INVALID_MOBS_FOR_MEATY_LOOT.contains(entityType)) {
			int maxCount = Mth.ceil(Math.log(volume * bileGlandMultiplier + 1));
			Holder<ContextIntProvider> countProvider = ContextIntProviders.between(0, maxCount);

			int weight = 40;

			if (!baseAttributes.hasAttribute(Attributes.ATTACK_DAMAGE) || baseAttributes.getValue(Attributes.ATTACK_DAMAGE) <= 0.125d) {
				weight += 10;
			}

			builder.add(
					LootItem.lootTableItem(ModItems.GENERIC_MOB_GLAND.get()).setWeight(weight)
							.apply(SetItemCountFunction.setCount(countProvider))
			);

			despoilDropSources.computeIfAbsent(ModItems.GENERIC_MOB_GLAND.get(), k -> new HashSet<>()).add(entityType);

			hasLoot = true;
		}

		if (BONE_MARROW_MOBS.contains(entityType)) {
			int maxCount = Mth.ceil(Math.log(volume * marrowMultiplier + 1));
			Holder<ContextIntProvider> countProvider = maxCount > 1 ? ContextIntProviders.between(1, maxCount) : ContextIntProviders.exactly(1);

			builder.add(
					LootItem.lootTableItem(ModItems.MOB_MARROW.get()).setWeight(45)
							.apply(SetItemCountFunction.setCount(countProvider))
							.apply(EnchantedCountIncreaseFunction.lootingMultiplier(enchantments, ContextFloatProviders.between(0, 1)))
			);

			despoilDropSources.computeIfAbsent(ModItems.MOB_MARROW.get(), k -> new HashSet<>()).add(entityType);

			hasLoot = true;
		}

		if (!hasLoot) return Optional.empty();

		return Optional.of(builder);
	}

	protected Optional<LootPool.Builder> createSpecialPool(EntityType<? extends LivingEntity> entityType) {
		LootPool.Builder builder = LootPool.lootPool().setRolls(ContextIntProviders.exactly(1));
		boolean hasLoot = false;

		final float volume = entityType.getWidth() * entityType.getHeight() * entityType.getWidth();
		final float organMultiplier = 0.9f;
		final float witheredMarrowMultiplier = 3f;

		boolean hasToxinGland = TOXIC_MOBS.contains(entityType);
		boolean hasVolatileGland = VOLATILE_MOBS.contains(entityType);

		if (hasToxinGland) {
			int maxCount = Mth.ceil(Math.log(volume * organMultiplier + 1));
			Holder<ContextIntProvider> countProvider = maxCount > 1 ? ContextIntProviders.between(1, maxCount) : ContextIntProviders.exactly(1);

			builder.add(
					LootItem.lootTableItem(ModItems.TOXIN_GLAND.get()).setWeight(75)
							.apply(SetItemCountFunction.setCount(countProvider))
			);

			despoilDropSources.computeIfAbsent(ModItems.TOXIN_GLAND.get(), k -> new HashSet<>()).add(entityType);

			hasLoot = true;
		}

		if (hasVolatileGland) {
			int maxCount = Mth.ceil(Math.log(volume * organMultiplier + 1));
			Holder<ContextIntProvider> countProvider = maxCount > 1 ? ContextIntProviders.between(1, maxCount) : ContextIntProviders.exactly(1);

			builder.add(
					LootItem.lootTableItem(ModItems.VOLATILE_GLAND.get()).setWeight(50)
							.apply(SetItemCountFunction.setCount(countProvider))
			);

			despoilDropSources.computeIfAbsent(ModItems.VOLATILE_GLAND.get(), k -> new HashSet<>()).add(entityType);

			hasLoot = true;
		}

		if (WITHERED_BONE_MARROW_MOBS.contains(entityType)) {
			int maxCount = Mth.ceil(Math.log(volume * witheredMarrowMultiplier + 1));
			Holder<ContextIntProvider> countProvider = maxCount > 1 ? ContextIntProviders.between(1, maxCount) : ContextIntProviders.exactly(1);

			builder.add(
					LootItem.lootTableItem(ModItems.WITHERED_MOB_MARROW.get()).setWeight(65)
							.apply(SetItemCountFunction.setCount(countProvider))
							.apply(EnchantedCountIncreaseFunction.lootingMultiplier(enchantments, ContextFloatProviders.between(0, 1)))
			);

			despoilDropSources.computeIfAbsent(ModItems.WITHERED_MOB_MARROW.get(), k -> new HashSet<>()).add(entityType);

			hasLoot = true;
		}

		if (!hasLoot) return Optional.empty();

		return Optional.of(builder);
	}

	protected Map<Item, Set<EntityType<?>>> despoilDropSources = new HashMap<>();

}
