package com.laytonsmith.abstraction.enums;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

public class MCHeightMapTest {

	@Test
	public void namesMatchBukkit() throws ClassNotFoundException {
		// do not initialize the enum: it is only looked at by name
		Class<?> bukkit = Class.forName("org.bukkit.HeightMap", false, MCHeightMapTest.class.getClassLoader());
		List<String> bukkitNames = new ArrayList<>();
		for(Field f : bukkit.getDeclaredFields()) {
			if(f.isEnumConstant()) {
				bukkitNames.add(f.getName());
			}
		}
		List<String> ours = new ArrayList<>();
		for(MCHeightMap h : MCHeightMap.values()) {
			ours.add(h.name());
		}
		assertEquals(bukkitNames, ours);
	}

	@Test
	public void fromName() {
		assertEquals(MCHeightMap.MOTION_BLOCKING_NO_LEAVES, MCHeightMap.fromName("motion_blocking_no_leaves"));
		assertEquals(MCHeightMap.WORLD_SURFACE, MCHeightMap.fromName(" World_Surface "));
		try {
			MCHeightMap.fromName("TOP");
			fail();
		} catch (IllegalArgumentException ex) {
			// expected
		}
	}
}
