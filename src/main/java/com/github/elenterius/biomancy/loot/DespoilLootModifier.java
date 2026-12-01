package com.github.elenterius.biomancy.loot;

import com.github.elenterius.biomancy.init.ModEnchantments;
import com.github.elenterius.biomancy.init.ModMobEffects;
import com.github.elenterius.biomancy.util.EnchantmentUtil;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.advancements.predicates.entity.EntityFlagsPredicate;
import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemKilledByPlayerCondition;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

import java.util.Optional;
import java.util.function.Consumer;

public class DespoilLootModifier extends LootModifier {

	public static final MapCodec<DespoilLootModifier> CODEC = RecordCodecBuilder.mapCodec(inst ->
			codecStart(inst).apply(inst, DespoilLootModifier::new)
	);

	public static final String LOOT_PREFIX = "biomancy/despoil/";

	public DespoilLootModifier() {
		this(
				new LootItemCondition[]{
						LootItemEntityPropertyCondition.hasProperties(LootContext.EntityTarget.THIS, EntityPredicate.Builder.entity().flags(EntityFlagsPredicate.Builder.flags().setIsBaby(false))).build(),
						LootItemKilledByPlayerCondition.killedByPlayer().build()
				});
	}

	public DespoilLootModifier(LootItemCondition[] conditions) {
		this(conditions, IGlobalLootModifier.DEFAULT_PRIORITY);
	}

	public DespoilLootModifier(LootItemCondition[] conditions, int priority) {
		super(conditions, priority);
	}

	public static Identifier getLootTableId(EntityType<?> entityType) {
		Identifier key = BuiltInRegistries.ENTITY_TYPE.getKey(entityType);
		return key.withPrefix(LOOT_PREFIX);
	}

	public static Identifier getLootTableId(Identifier entityTypeId) {
		return entityTypeId.withPrefix(LOOT_PREFIX);
	}

	protected static int getDespoilLevel(LootContext lootContext) {
		Entity killer = lootContext.getOptionalParameter(LootContextParams.ATTACKING_ENTITY);
		if (killer instanceof LivingEntity livingEntity) {
			Optional<Holder.Reference<Enchantment>> despoil = EnchantmentUtil.getHolder(livingEntity.registryAccess(), ModEnchantments.DESPOIL);
			int itemDespoilLevel = despoil.map(enchantment -> enchantment.value().getSlotItems(livingEntity).values().stream()
					.mapToInt(stack -> stack.getEnchantmentLevel(enchantment))
					.max()
					.orElse(0)).orElse(0);

			MobEffectInstance effectInstance = livingEntity.getEffect(ModMobEffects.DESPOIL);
			int effectDespoilLevel = effectInstance != null ? effectInstance.getAmplifier() + 1 : 0;

			return Math.max(itemDespoilLevel, effectDespoilLevel);
		}

		return 0;
	}

	protected static boolean isUsingTool(LootContext lootContext) {
		Entity killer = lootContext.getOptionalParameter(LootContextParams.ATTACKING_ENTITY);

		if (killer instanceof LivingEntity livingEntity) {
			ItemStack stack = livingEntity.getMainHandItem();
			return stack.is(Tags.Items.TOOLS);
		}

		return false;
	}

	@Override
	public MapCodec<? extends IGlobalLootModifier> codec() {
		return CODEC;
	}

	public LootItemCondition[] getConditions() {
		return conditions;
	}

	@Override
	protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
		Entity thisEntity = context.getOptionalParameter(LootContextParams.THIS_ENTITY);

		if (thisEntity instanceof LivingEntity || thisEntity instanceof Player) {
			LootTable lootTable = getLootTable(context.getLevel(), thisEntity);
			if (lootTable == LootTable.EMPTY) return generatedLoot;

			int despoilLevel = getDespoilLevel(context);
			if (despoilLevel <= 0) return generatedLoot;

			boolean usingTool = isUsingTool(context);
			float despoilChance = (usingTool ? 0.32f : 0.16f) + 0.32f * despoilLevel;

			LootParams lootParams = createLootParams(context);
			Consumer<ItemStack> stackSplitter = LootTable.createStackSplitter(context.getLevel(), generatedLoot::add);

			for (int roll = 0; roll < despoilLevel; roll++) {
				if (context.getRandom().nextFloat() > despoilChance) continue;
				getRandomItems(lootTable, lootParams, stackSplitter);
			}
		}

		return generatedLoot;
	}

	private static void getRandomItems(LootTable lootTable, LootParams lootParams, Consumer<ItemStack> output) {
		lootTable.getRandomItemsRaw(lootParams, output);
	}

	protected LootTable getLootTable(ServerLevel level, Entity entity) {
		ResourceKey<LootTable> lootTableKey = ResourceKey.create(Registries.LOOT_TABLE, getLootTableId(entity.getType()));
		return level.getServer().reloadableRegistries().getLootTable(lootTableKey);
	}

	protected LootParams createLootParams(LootContext context) {
		LootParams.Builder builder = new LootParams.Builder(context.getLevel())
				.withParameter(LootContextParams.THIS_ENTITY, context.getParameter(LootContextParams.THIS_ENTITY))
				.withParameter(LootContextParams.ORIGIN, context.getParameter(LootContextParams.ORIGIN))
				.withParameter(LootContextParams.DAMAGE_SOURCE, context.getParameter(LootContextParams.DAMAGE_SOURCE))
				.withOptionalParameter(LootContextParams.ATTACKING_ENTITY, context.getOptionalParameter(LootContextParams.ATTACKING_ENTITY))
				.withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, context.getOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY));

		if (context.hasParameter(LootContextParams.LAST_DAMAGE_PLAYER)) {
			Player player = context.getParameter(LootContextParams.LAST_DAMAGE_PLAYER);
			builder = builder.withParameter(LootContextParams.LAST_DAMAGE_PLAYER, player).withLuck(player.getLuck());
		}

		return builder.create(LootContextParamSets.ENTITY);
	}

}
