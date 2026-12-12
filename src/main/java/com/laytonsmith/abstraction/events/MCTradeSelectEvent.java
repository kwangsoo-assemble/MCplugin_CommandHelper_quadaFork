package com.laytonsmith.abstraction.events;

import com.laytonsmith.abstraction.MCEntity;
import com.laytonsmith.abstraction.MCMerchant;

/**
 * Fired when a player selects a trade in a merchant window (Bukkit TradeSelectEvent).
 */
public interface MCTradeSelectEvent extends MCInventoryInteractEvent {

	/**
	 * @return The index of the selected trade in the merchant's trade list
	 */
	int getIndex();

	MCMerchant getMerchant();

	/**
	 * @return The villager or wandering trader, or null for a virtual merchant
	 */
	MCEntity getMerchantEntity();
}
