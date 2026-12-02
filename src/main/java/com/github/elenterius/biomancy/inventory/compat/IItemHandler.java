package com.github.elenterius.biomancy.inventory.compat;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;

import java.util.Objects;

/**
 * 内部物品槽接口，用于衔接 Biomancy 既有机器逻辑与 NeoForge 26.3 Transfer API。
 */
public interface IItemHandler {

	static IItemHandler of(ResourceHandler<ItemResource> handler) {
		Objects.requireNonNull(handler, "handler");
		return new ItemResourceHandlerAdapter(handler);
	}

	int getSlots();

	ItemStack getStackInSlot(int slot);

	ItemStack insertItem(int slot, ItemStack stack, boolean simulate);

	ItemStack extractItem(int slot, int amount, boolean simulate);

	int getSlotLimit(int slot);

	boolean isItemValid(int slot, ItemStack stack);

}
