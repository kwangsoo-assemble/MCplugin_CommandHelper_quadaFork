package com.laytonsmith.abstraction.events;

import com.laytonsmith.abstraction.MCHumanEntity;

public interface MCInventoryOpenEvent extends MCInventoryEvent {

	MCHumanEntity getPlayer();

	/**
	 * Sets the title the window opens with, without changing the inventory itself.
	 *
	 * @param title The title, or null to keep the inventory's own title
	 */
	void setTitleOverride(String title);
}
