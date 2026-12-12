package com.laytonsmith.abstraction;

import com.laytonsmith.core.functions.Minecraft;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class MCNamespacedKeyTest {

	@Test
	public void normalize() {
		assertEquals("minecraft:buttons", MCNamespacedKey.normalize("buttons"));
		assertEquals("minecraft:buttons", MCNamespacedKey.normalize("Minecraft:Buttons"));
		assertEquals("mypack:skill/dash", MCNamespacedKey.normalize("mypack:skill/dash"));
		assertEquals("my_pack:a.b-c", MCNamespacedKey.normalize(" my_pack:a.b-c "));
		assertNull(MCNamespacedKey.normalize(null));
		assertNull(MCNamespacedKey.normalize(""));
		assertNull(MCNamespacedKey.normalize("ns:"));
		assertNull(MCNamespacedKey.normalize(":path"));
		assertNull(MCNamespacedKey.normalize("bad key"));
		assertNull(MCNamespacedKey.normalize("a:b:c"));
		assertNull(MCNamespacedKey.normalize("ns/x:path"));
	}

	@Test
	public void tagKey() {
		assertEquals("minecraft:buttons", Minecraft.NormalizeTagKey("buttons"));
		assertEquals("minecraft:buttons", Minecraft.NormalizeTagKey("#minecraft:buttons"));
		assertEquals("minecraft:wooden_pressure_plates", Minecraft.NormalizeTagKey("#WOODEN_PRESSURE_PLATES"));
		assertNull(Minecraft.NormalizeTagKey("#"));
		assertNull(Minecraft.NormalizeTagKey("not a tag"));
	}
}
