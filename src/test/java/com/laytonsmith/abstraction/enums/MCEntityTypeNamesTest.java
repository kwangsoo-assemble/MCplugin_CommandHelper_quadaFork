package com.laytonsmith.abstraction.enums;

import com.laytonsmith.abstraction.enums.MCEntityType.MCVanillaEntityType;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class MCEntityTypeNamesTest {

	private static Class<?> bukkitEntityType() throws ClassNotFoundException {
		// do not initialize the enum: it is only looked at by name
		return Class.forName("org.bukkit.entity.EntityType", false, MCEntityTypeNamesTest.class.getClassLoader());
	}

	@Test
	public void acceptsOldVanillaAndLowercaseNames() {
		assertEquals("SNOW_GOLEM", MCEntityType.normalizeName("SNOWMAN"));
		assertEquals("SNOW_GOLEM", MCEntityType.normalizeName("snow_golem"));
		assertEquals("SNOW_GOLEM", MCEntityType.normalizeName("minecraft:snow_golem"));
		assertEquals("SNOW_GOLEM", MCEntityType.normalizeName(" Snowman "));
		assertEquals("ITEM", MCEntityType.normalizeName("dropped_item"));
		assertEquals("SPAWNER_MINECART", MCEntityType.normalizeName("MINECART_MOB_SPAWNER"));
		assertEquals("EYE_OF_ENDER", MCEntityType.normalizeName("ENDER_SIGNAL"));
		assertEquals("ZOMBIE", MCEntityType.normalizeName("zombie"));
		assertEquals(MCVanillaEntityType.SNOW_GOLEM, MCVanillaEntityType.fromName("SNOWMAN"));
		assertEquals(MCVanillaEntityType.MOOSHROOM, MCVanillaEntityType.fromName("mushroom_cow"));
		assertEquals(MCVanillaEntityType.TNT, MCVanillaEntityType.fromName("PRIMED_TNT"));
		assertEquals(MCVanillaEntityType.OAK_BOAT, MCVanillaEntityType.fromName("oak_boat"));
		try {
			MCVanillaEntityType.fromName("NOT_A_MOB");
			fail();
		} catch (IllegalArgumentException ex) {
			// expected
		}
	}

	@Test
	public void legacyNamesPointAtRealTypes() {
		for(Map.Entry<String, String> e : MCEntityType.legacyNames().entrySet()) {
			MCVanillaEntityType.valueOf(e.getValue());
			boolean isConstant = true;
			try {
				MCVanillaEntityType.valueOf(e.getKey());
			} catch (IllegalArgumentException ex) {
				isConstant = false;
			}
			assertTrue("old name is still a constant: " + e.getKey(), !isConstant);
		}
	}

	@Test
	public void oldBukkitNames() {
		assertEquals("SNOWMAN", MCVanillaEntityType.SNOW_GOLEM.oldBukkitName());
		assertEquals("ENDER_SIGNAL", MCVanillaEntityType.EYE_OF_ENDER.oldBukkitName());
		assertEquals("DROPPED_ITEM", MCVanillaEntityType.ITEM.oldBukkitName());
		assertEquals("MINECART_MOB_SPAWNER", MCVanillaEntityType.SPAWNER_MINECART.oldBukkitName());
		assertEquals("PIG", MCVanillaEntityType.PIG.oldBukkitName());
	}

	/**
	 * On 26.4 every CommandHelper entity type is a Paper EntityType of the same name, and every Paper EntityType has a
	 * CommandHelper type (so none of them end up UNKNOWN).
	 */
	@Test
	public void namesMatchPaper() throws Exception {
		Class<?> et = bukkitEntityType();
		List<String> missingInPaper = new ArrayList<>();
		for(MCVanillaEntityType v : MCVanillaEntityType.values()) {
			if(v == MCVanillaEntityType.UNKNOWN || !v.existsIn(MCVersion.MC26_4)) {
				continue;
			}
			try {
				et.getField(v.name());
			} catch (NoSuchFieldException ex) {
				missingInPaper.add(v.name());
			}
		}
		assertEquals("CommandHelper types that Paper 26.4 does not have", new ArrayList<String>(), missingInPaper);
		List<String> missingInCH = new ArrayList<>();
		for(Field f : et.getFields()) {
			if(!f.isEnumConstant() || f.getName().equals("UNKNOWN")) {
				continue;
			}
			try {
				if(!MCVanillaEntityType.valueOf(f.getName()).existsIn(MCVersion.MC26_4)) {
					missingInCH.add(f.getName());
				}
			} catch (IllegalArgumentException ex) {
				missingInCH.add(f.getName());
			}
		}
		assertEquals("Paper 26.4 types that CommandHelper does not have", new ArrayList<String>(), missingInCH);
	}
}
