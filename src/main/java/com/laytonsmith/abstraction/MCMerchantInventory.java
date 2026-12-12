package com.laytonsmith.abstraction;

public interface MCMerchantInventory extends MCInventory {

	/**
	 * @return the index (0-based) of the trade selected in the merchant GUI
	 */
	int getSelectedRecipeIndex();
}
