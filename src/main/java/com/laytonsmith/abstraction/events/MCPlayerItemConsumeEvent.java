package com.laytonsmith.abstraction.events;

import com.laytonsmith.abstraction.MCItemStack;
import com.laytonsmith.abstraction.enums.MCEquipmentSlot;

public interface MCPlayerItemConsumeEvent extends MCPlayerEvent {

	MCItemStack getItem();

	void setItem(MCItemStack item);

	MCEquipmentSlot getHand();

	/**
	 * @return The item left after consuming (bowl, bottle), or null for the default
	 */
	MCItemStack getReplacement();

	/**
	 * @param item The item to leave after consuming, or null for the default
	 */
	void setReplacement(MCItemStack item);

}
