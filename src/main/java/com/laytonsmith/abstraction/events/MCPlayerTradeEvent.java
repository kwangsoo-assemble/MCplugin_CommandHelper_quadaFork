package com.laytonsmith.abstraction.events;

import com.laytonsmith.abstraction.MCEntity;
import com.laytonsmith.abstraction.MCMerchant;
import com.laytonsmith.abstraction.MCMerchantRecipe;

/**
 * Fired when a player completes a trade with a villager or wandering trader (Paper PlayerTradeEvent).
 */
public interface MCPlayerTradeEvent extends MCPlayerEvent {

	MCMerchant getMerchant();

	/**
	 * @return The villager or wandering trader that is traded with
	 */
	MCEntity getMerchantEntity();

	MCMerchantRecipe getTrade();

	boolean isRewardingExp();

	void setRewardExp(boolean rewardExp);
}
