package com.github.elenterius.biomancy.loot;

import java.util.Objects;
import com.github.elenterius.biomancy.util.BlockItemUtil;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public class CopyBlockEntityDataFunction extends LootItemConditionalFunction {

	public static final MapCodec<CopyBlockEntityDataFunction> CODEC = RecordCodecBuilder.mapCodec(instance -> commonFields(instance)
			.and(Codec.STRING.listOf().fieldOf("keys").forGetter(f -> f.keys))
			.apply(instance, CopyBlockEntityDataFunction::new));

	private final List<String> keys;

	private CopyBlockEntityDataFunction(Optional<Holder<LootItemCondition>> condition, List<String> keys) {
		super(condition);
		this.keys = List.copyOf(keys);
	}

	public static LootItemConditionalFunction.Builder<?> copy(String... keys) {
		return simpleBuilder(condition -> new CopyBlockEntityDataFunction(condition, List.of(keys)));
	}

	@Override
	public MapCodec<CopyBlockEntityDataFunction> codec() {
		return CODEC;
	}

	@Override
	public Set<ContextKey<?>> getReferencedContextParams() {
		return Set.of(LootContextParams.BLOCK_ENTITY);
	}

	@Override
	protected ItemStack run(ItemStack stack, LootContext context) {
		BlockEntity blockEntity = context.getOptional(LootContextParams.BLOCK_ENTITY);
		if (blockEntity == null) return stack;

		CompoundTag source = blockEntity.saveCustomOnly(context.getLevel().registryAccess());
		CompoundTag target = Objects.requireNonNullElseGet(BlockItemUtil.getBlockEntityData(stack), CompoundTag::new);

		boolean changed = false;
		for (String key : keys) {
			Tag value = source.get(key);
			if (value != null) {
				target.put(key, value.copy());
				changed = true;
			}
		}

		if (changed) {
			target.remove("id");
			BlockItemUtil.setBlockEntityData(stack, blockEntity.getType(), target);
		}

		return stack;
	}

}
