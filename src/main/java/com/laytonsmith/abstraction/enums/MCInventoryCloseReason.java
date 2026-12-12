package com.laytonsmith.abstraction.enums;

import com.laytonsmith.annotations.MEnum;

@MEnum("com.commandhelper.InventoryCloseReason")
public enum MCInventoryCloseReason {
	UNKNOWN,
	TELEPORT,
	CANT_USE,
	UNLOADED,
	OPEN_NEW,
	PLAYER,
	DISCONNECT,
	DEATH,
	PLUGIN
}
