package com.github.elenterius.biomancy.inventory.compat;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * 面向内部 IItemHandler 的容器菜单槽位。
 */
public class SlotItemHandler extends Slot {

	private static final Container EMPTY_INVENTORY = new SimpleContainer(0);
	private final IItemHandler itemHandler;
	protected final int index;

	public SlotItemHandler(IItemHandler itemHandler, int index, int xPosition, int yPosition) {
		super(EMPTY_INVENTORY, index, xPosition, yPosition);
		this.itemHandler = itemHandler;
		this.index = index;
	}

	@Override
	public boolean mayPlace(ItemStack stack) {
		if (stack.isEmpty()) return false;
		return itemHandler.isItemValid(index, stack);
	}

	@Override
	public ItemStack getItem() {
		return getItemHandler().getStackInSlot(index);
	}

	@Override
	public void set(ItemStack stack) {
		((IItemHandlerModifiable) getItemHandler()).setStackInSlot(index, stack);
		setChanged();
	}

	@Override
	public void onQuickCraft(ItemStack oldStackIn, ItemStack newStackIn) {}

	@Override
	public int getMaxStackSize() {
		return itemHandler.getSlotLimit(index);
	}

	@Override
	public int getMaxStackSize(ItemStack stack) {
		return Math.min(stack.getMaxStackSize(), itemHandler.getSlotLimit(index));
	}

	@Override
	public boolean mayPickup(Player playerIn) {
		return !getItemHandler().extractItem(index, 1, true).isEmpty();
	}

	@Override
	public ItemStack remove(int amount) {
		return getItemHandler().extractItem(index, amount, false);
	}

	public IItemHandler getItemHandler() {
		return itemHandler;
	}

	@Override
	public boolean isSameInventory(Slot other) {
		return other instanceof SlotItemHandler sih && sih.itemHandler == itemHandler;
	}

}
