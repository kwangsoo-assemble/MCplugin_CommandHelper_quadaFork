package com.laytonsmith.abstraction.bukkit.components;

import com.laytonsmith.core.constructs.CArray;
import com.laytonsmith.core.constructs.CInt;
import com.laytonsmith.core.constructs.CString;
import com.laytonsmith.core.constructs.Target;
import com.laytonsmith.core.exceptions.CRE.CREFormatException;
import org.bukkit.Color;
import org.bukkit.DyeColor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Checks the item component codec table against the Paper API without a server: DataComponentTypes is inspected by
 * reflection and never initialized.
 */
public class ItemComponentsTest {

	private static final String TYPES = "io.papermc.paper.datacomponent.DataComponentTypes";

	/**
	 * Vanilla components left to an old key with the same name, or not carried under their vanilla name yet.
	 */
	private static final Set<String> LEFT_OUT = new HashSet<>(Arrays.asList(
			// the old key already has the vanilla name, in its own format
			"damage", "unbreakable", "rarity", "glider", "trim", "instrument", "equippable", "food", "lore",
			"recipes", "waxed",
			// text components, handled by the text step
			"custom_name", "written_book_content", "writable_book_content", "sign_text_front", "sign_text_back",
			// items, locations, profiles or potions inside: covered by old keys only
			"attribute_modifiers", "use_remainder", "charged_projectiles", "bundle_contents", "container",
			"potion_contents", "suspicious_stew_effects", "lodestone_tracker", "firework_explosion", "fireworks",
			"profile", "pot_decorations", "block_data", "container_loot", "sulfur_cube_content"));

	/**
	 * Old CommandHelper meta keys. A vanilla key must never have one of these names, or reading would change the
	 * format of an old key.
	 */
	private static final Set<String> OLD_KEYS = new HashSet<>(Arrays.asList("author", "backcolor", "backglowing",
			"backtext", "base", "basecolor", "beecount", "blockdata", "brewtime", "burntime", "color", "command",
			"cooktime", "cooldown", "customname", "damage", "delay", "display", "effect", "enchantability", "enchants",
			"equippable", "firework", "fishcolor", "fishpattern", "fishpatterncolor", "flags", "food", "fuel",
			"generation", "glider", "glint", "glowing", "instrument", "inventory", "item", "itemmodel", "items",
			"jukeboxsong", "lodestone", "lore", "mapid", "maxdamage", "maxdelay", "maxnearbyentities", "maxstacksize",
			"mindelay", "model", "modifiers", "noteblocksound", "ominousamplifier", "owner", "owneruuid", "pages",
			"patterns", "playerrange", "potions", "potiontype", "projectiles", "rarity", "recipes", "remainder",
			"repair", "sherds", "signtext", "spawncount", "spawnrange", "spawntype", "stored", "tags", "target",
			"texture", "title", "tooltipstyle", "trim", "unbreakable", "variant", "waxed"));

	private static Class<?> typesClass() throws ClassNotFoundException {
		return Class.forName(TYPES, false, ItemComponentsTest.class.getClassLoader());
	}

	private static Class<?> raw(Type type) {
		if(type instanceof Class<?> c) {
			return c;
		}
		if(type instanceof ParameterizedType p) {
			return (Class<?>) p.getRawType();
		}
		throw new AssertionError("Unexpected type " + type);
	}

	@Test
	public void everyCodecIsARealComponentWithTheSameValueType() throws Exception {
		Class<?> types = typesClass();
		assertFalse(ItemComponents.codecs().isEmpty());
		for(ItemComponentCodec<?> codec : ItemComponents.codecs()) {
			Field f;
			try {
				f = types.getField(codec.getFieldName());
			} catch (NoSuchFieldException ex) {
				fail("No DataComponentTypes." + codec.getFieldName() + " for codec " + codec.getName());
				return;
			}
			String kind = f.getType().getSimpleName();
			if(codec.isValued()) {
				assertEquals(codec.getName() + " has a value", "Valued", kind);
				Type arg = ((ParameterizedType) f.getGenericType()).getActualTypeArguments()[0];
				assertEquals(codec.getName() + " value type", raw(arg), codec.getValueClass());
			} else {
				assertEquals(codec.getName() + " has no value", "NonValued", kind);
			}
		}
	}

	@Test
	public void everyComponentIsCoveredOrListedAsLeftOut() throws Exception {
		Set<String> missing = new TreeSet<>();
		for(Field f : typesClass().getFields()) {
			if(!Modifier.isStatic(f.getModifiers())) {
				continue;
			}
			String name = f.getName().toLowerCase();
			if(ItemComponents.codec(name) == null && !LEFT_OUT.contains(name)) {
				missing.add(name);
			}
		}
		assertTrue("Components neither in the codec table nor left out: " + missing, missing.isEmpty());
		for(String name : LEFT_OUT) {
			assertTrue(name + " is listed as left out but has a codec", ItemComponents.codec(name) == null);
		}
	}

	@Test
	public void vanillaKeysNeverShadowOldKeys() {
		Set<String> oldKeysUsed = new HashSet<>();
		for(ItemComponentCodec<?> codec : ItemComponents.codecs()) {
			assertFalse(codec.getName() + " is an old key name", OLD_KEYS.contains(codec.getName()));
			String oldKey = codec.getOldKey();
			if(oldKey != null) {
				assertTrue(codec.getName() + " points at unknown old key " + oldKey, OLD_KEYS.contains(oldKey));
				assertTrue(oldKey + " is paired twice", oldKeysUsed.add(oldKey));
			}
		}
		assertEquals("enchants", ItemComponents.codec("enchantments").getOldKey());
		assertEquals("model", ItemComponents.codec("custom_model_data").getOldKey());
	}

	@Test
	public void numbersReadWithoutFloatNoise() {
		assertEquals("0.1", ComponentValues.num(0.1f, Target.UNKNOWN).val());
		assertEquals("1.6", ComponentValues.num(1.6f, Target.UNKNOWN).val());
		assertEquals("3.0", ComponentValues.num(3f, Target.UNKNOWN).val());
	}

	@Test
	public void fixedValuesAcceptAnyCase() {
		Target t = Target.UNKNOWN;
		assertEquals(DyeColor.LIGHT_BLUE, ComponentValues.enumValue(DyeColor.class, new CString("light_blue", t),
				"x", t));
		assertEquals(DyeColor.RED, ComponentValues.enumValue(DyeColor.class, new CString("minecraft:red", t),
				"x", t));
		try {
			ComponentValues.enumValue(DyeColor.class, new CString("not_a_color", t), "x", t);
			fail();
		} catch (CREFormatException ex) {
			// expected
		}
	}

	@Test
	public void colors() {
		Target t = Target.UNKNOWN;
		CArray c = CArray.GetAssociativeArray(t);
		c.set("r", new CInt(255, t), t);
		c.set("g", new CInt(128, t), t);
		c.set("b", new CInt(0, t), t);
		assertEquals(Color.fromRGB(255, 128, 0), ComponentValues.toColor(c, "x", t));
		assertEquals(Color.fromRGB(0x112233), ComponentValues.toColor(new CInt(0x112233, t), "x", t));
		CArray read = (CArray) ComponentValues.color(Color.fromRGB(1, 2, 3), t);
		assertEquals("2", read.get("g", t).val());
	}

	@Test
	public void resourceKeysDefaultToMinecraft() {
		Target t = Target.UNKNOWN;
		assertEquals("minecraft:diamond", ComponentValues.toKey(new CString("diamond", t), "x", t).asString());
		assertEquals("mypack:sword/fire", ComponentValues.toKey(new CString("mypack:sword/fire", t), "x", t)
				.asString());
		assertNotNull(ItemComponents.codec("item_model"));
	}
}
