package com.laytonsmith.abstraction.enums;

import java.util.Locale;

/**
 * World heightmap types, named exactly like Bukkit's HeightMap.
 */
public enum MCHeightMap {
	MOTION_BLOCKING,
	MOTION_BLOCKING_NO_LEAVES,
	OCEAN_FLOOR,
	OCEAN_FLOOR_WG,
	WORLD_SURFACE,
	WORLD_SURFACE_WG;

	/**
	 * Finds a heightmap by name, ignoring case and surrounding spaces.
	 * @param name the heightmap name
	 * @return the heightmap
	 * @throws IllegalArgumentException if no heightmap has that name
	 */
	public static MCHeightMap fromName(String name) {
		return MCHeightMap.valueOf(name.trim().toUpperCase(Locale.ROOT));
	}
}
