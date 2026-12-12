package com.laytonsmith.abstraction.events;

import com.laytonsmith.abstraction.MCHumanEntity;
import com.laytonsmith.abstraction.enums.MCInventoryCloseReason;

public interface MCInventoryCloseEvent extends MCInventoryEvent {

	MCHumanEntity getPlayer();

	MCInventoryCloseReason getReason();
}
