package com.github.elenterius.biomancy.inventory.compat;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemUtil;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/**
 * 将 NeoForge 26.3 原生 ResourceHandler&lt;ItemResource&gt; 桥接为内部 IItemHandler。
 */
final class ItemResourceHandlerAdapter implements IItemHandler {

	private final ResourceHandler<ItemResource> handler;

	ItemResourceHandlerAdapter(ResourceHandler<ItemResource> handler) {
		this.handler = handler;
	}

	@Override
	public int getSlots() {
		return handler.size();
	}

	@Override
	public ItemStack getStackInSlot(int slot) {
		return ItemUtil.getStack(handler, slot);
	}

	@Override
	public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
		return ItemUtil.insertItemReturnRemaining(handler, slot, stack, simulate, null);
	}

	@Override
	public ItemStack extractItem(int slot, int amount, boolean simulate) {
		if (amount <= 0) {
			return ItemStack.EMPTY;
		}
		ItemResource resource = handler.getResource(slot);
		if (resource.isEmpty()) {
			return ItemStack.EMPTY;
		}
		int clampedAmount = Math.min(amount, resource.getMaxStackSize());
		try (Transaction tx = Transaction.openRoot()) {
			int extracted = handler.extract(slot, resource, clampedAmount, tx);
			if (!simulate) {
				tx.commit();
			}
			return resource.toStack(extracted);
		}
	}

	@Override
	public int getSlotLimit(int slot) {
		return handler.getCapacityAsInt(slot, ItemResource.EMPTY);
	}

	@Override
	public boolean isItemValid(int slot, ItemStack stack) {
		return handler.isValid(slot, ItemResource.of(stack));
	}

}
