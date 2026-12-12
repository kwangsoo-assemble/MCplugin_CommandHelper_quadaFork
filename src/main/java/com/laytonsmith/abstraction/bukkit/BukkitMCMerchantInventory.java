package com.laytonsmith.abstraction.bukkit;

import com.laytonsmith.abstraction.MCMerchantInventory;
import org.bukkit.inventory.MerchantInventory;

public class BukkitMCMerchantInventory extends BukkitMCInventory implements MCMerchantInventory {

	private final MerchantInventory mi;

	public BukkitMCMerchantInventory(MerchantInventory inventory) {
		super(inventory);
		mi = inventory;
	}

	@Override
	public int getSelectedRecipeIndex() {
		return mi.getSelectedRecipeIndex();
	}
}
