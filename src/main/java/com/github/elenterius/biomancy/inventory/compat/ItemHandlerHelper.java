package com.github.elenterius.biomancy.inventory.compat;

import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * 内部物品槽辅助计算工具。
 */
public final class ItemHandlerHelper {

	private ItemHandlerHelper() {}

	public static int calcRedstoneFromInventory(@Nullable IItemHandler inv) {
		if (inv == null || inv.getSlots() <= 0) {
			return 0;
		}
		int itemsFound = 0;
		float proportion = 0f;

		for (int j = 0; j < inv.getSlots(); j++) {
			ItemStack itemstack = inv.getStackInSlot(j);
			if (!itemstack.isEmpty()) {
				proportion += (float) itemstack.getCount() / (float) Math.min(inv.getSlotLimit(j), itemstack.getMaxStackSize());
				itemsFound++;
			}
		}

		proportion = proportion / (float) inv.getSlots();
		return Mth.floor(proportion * 14f) + (itemsFound > 0 ? 1 : 0);
	}

}
