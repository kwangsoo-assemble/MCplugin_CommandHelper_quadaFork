package com.laytonsmith.abstraction.bukkit;

import org.bukkit.NamespacedKey;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class BukkitRegistryKeysTest {

	@Test
	public void parseAcceptsEveryForm() {
		assertEquals("minecraft:tabby", BukkitRegistryKeys.parse("tabby").asString());
		assertEquals("minecraft:tabby", BukkitRegistryKeys.parse("TABBY").asString());
		assertEquals("minecraft:tabby", BukkitRegistryKeys.parse("minecraft:tabby").asString());
		assertEquals("mypack:spotted", BukkitRegistryKeys.parse("mypack:spotted").asString());
		assertEquals("mypack:spotted", BukkitRegistryKeys.parse("MYPACK__SPOTTED").asString());
		assertEquals("mypack:boss/roar", BukkitRegistryKeys.parse("mypack:boss/roar").asString());
	}

	@Test
	public void parseRejects() {
		assertNull(BukkitRegistryKeys.parse(null));
		assertNull(BukkitRegistryKeys.parse(""));
		assertNull(BukkitRegistryKeys.parse("#minecraft:swords"));
		assertNull(BukkitRegistryKeys.parse("a b"));
	}

	@Test
	public void legacyNameKeepsPacksApart() {
		assertEquals("SHARPNESS", BukkitRegistryKeys.legacyName(NamespacedKey.minecraft("sharpness")));
		assertEquals("MYPACK__SHARPNESS", BukkitRegistryKeys.legacyName(new NamespacedKey("mypack", "sharpness")));
		assertEquals("minecraft:sharpness", BukkitRegistryKeys.key("SHARPNESS"));
		assertEquals("mypack:sharpness", BukkitRegistryKeys.key(BukkitRegistryKeys.legacyName(
				new NamespacedKey("mypack", "sharpness"))));
	}
}
