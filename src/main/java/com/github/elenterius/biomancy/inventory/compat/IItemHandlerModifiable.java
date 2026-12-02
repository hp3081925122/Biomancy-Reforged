package com.github.elenterius.biomancy.inventory.compat;

import net.minecraft.world.item.ItemStack;

/**
 * 支持直接设置槽位物品的内部物品槽接口。
 */
public interface IItemHandlerModifiable extends IItemHandler {

	void setStackInSlot(int slot, ItemStack stack);

}
