package com.github.elenterius.biomancy.inventory.compat;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

/**
 * 将内部 IItemHandler 适配为原版 RecipeInput。
 */
public class RecipeWrapper implements RecipeInput {

	protected final IItemHandler inv;

	public RecipeWrapper(IItemHandler inv) {
		this.inv = inv;
	}

	@Override
	public int size() {
		return inv.getSlots();
	}

	@Override
	public ItemStack getItem(int slot) {
		return inv.getStackInSlot(slot);
	}

}
