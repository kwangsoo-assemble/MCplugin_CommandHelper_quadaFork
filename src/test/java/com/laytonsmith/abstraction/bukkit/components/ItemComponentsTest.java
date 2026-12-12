package com.laytonsmith.abstraction.bukkit.components;

import com.laytonsmith.core.ObjectGenerator;
import com.laytonsmith.core.constructs.CArray;
import com.laytonsmith.core.constructs.CBoolean;
import com.laytonsmith.core.constructs.CInt;
import com.laytonsmith.core.constructs.CString;
import com.laytonsmith.core.constructs.Target;
import com.laytonsmith.core.exceptions.CRE.CREFormatException;
import org.bukkit.Color;
import org.bukkit.DyeColor;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemRarity;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Checks the item component codec table against the Paper API without a server: DataComponentTypes is inspected by
 * reflection and never initialized.
 */
public class ItemComponentsTest {

	private static final String TYPES = "io.papermc.paper.datacomponent.DataComponentTypes";

	/**
	 * Vanilla components left to a CommandHelper key with the same name and format, or not carried under their
	 * vanilla name yet.
	 */
	private static final Set<String> LEFT_OUT = new HashSet<>(Arrays.asList(
			// the CommandHelper key already has the vanilla name and format
			"damage", "unbreakable", "glider", "instrument", "lore", "recipes", "waxed",
			// book and sign text, handled by their CommandHelper keys
			"written_book_content", "writable_book_content", "sign_text_front", "sign_text_back",
			// items, locations, profiles or potions inside: covered by CommandHelper keys only
			"attribute_modifiers", "use_remainder", "charged_projectiles", "bundle_contents", "container",
			"potion_contents", "suspicious_stew_effects", "lodestone_tracker", "firework_explosion", "fireworks",
			"profile", "pot_decorations", "block_data"));

	/**
	 * The CommandHelper meta keys that are still read and written (not vanilla component names). A vanilla key must
	 * never have one of these names, or reading would change the format of that key.
	 */
	private static final Set<String> META_KEYS = new HashSet<>(Arrays.asList("author", "backcolor", "backglowing",
			"backtext", "base", "beecount", "blockdata", "brewtime", "burntime", "color", "command", "cooktime",
			"customname", "damage", "delay", "effect", "firework", "fuel", "generation", "glider", "glowing",
			"instrument", "inventory", "item", "items", "lodestone", "lore", "maxdelay", "maxnearbyentities",
			"mindelay", "modifiers", "owner", "owneruuid", "pages", "playerrange", "potions", "potiontype",
			"projectiles", "recipes", "remainder", "sherds", "signtext", "spawncount", "spawnrange", "spawntype", "tags",
			"target", "texture", "title", "unbreakable", "waxed"));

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
	public void vanillaKeysNeverShadowMetaKeys() {
		for(ItemComponentCodec<?> codec : ItemComponents.codecs()) {
			assertFalse(codec.getName() + " is a meta key name", META_KEYS.contains(codec.getName()));
		}
	}

	@Test
	public void everyRemovedKeyHasAVanillaKey() {
		Map<String, String> removed = ObjectGenerator.removedItemMetaKeys();
		assertEquals(24, removed.size());
		Set<String> vanillaUsed = new HashSet<>();
		for(Map.Entry<String, String> e : removed.entrySet()) {
			assertNotNull(e.getKey() + " points at " + e.getValue() + ", which has no codec",
					ItemComponents.codec(e.getValue()));
			assertNull(e.getKey() + " is itself a codec", ItemComponents.codec(e.getKey()));
			assertTrue(e.getValue() + " is paired twice", vanillaUsed.add(e.getValue()));
			// "color" stays a meta key of potions, maps and signs; only dyeable armor lost it
			assertTrue(e.getKey() + " is still a meta key", e.getKey().equals("color")
					|| !META_KEYS.contains(e.getKey()));
		}
		assertEquals("custom_name", ObjectGenerator.removedItemMetaKey("display"));
		assertEquals("custom_model_data", ObjectGenerator.removedItemMetaKey("model"));
		assertEquals("tooltip_display", ObjectGenerator.removedItemMetaKey("flags"));
		assertEquals("dyed_color", ObjectGenerator.removedItemMetaKey("color"));
		assertNull(ObjectGenerator.removedItemMetaKey("lore"));
		assertNull(ObjectGenerator.removedItemMetaKey("customname"));
	}

	@Test
	public void rarityReadsLowercaseAndTakesAnyCase() {
		Target t = Target.UNKNOWN;
		assertEquals("epic", ItemComponents.readRarity(ItemRarity.EPIC, t).val());
		assertEquals("uncommon", ItemComponents.readRarity(ItemRarity.UNCOMMON, t).val());
		assertEquals(ItemRarity.EPIC, ComponentValues.enumValue(ItemRarity.class, new CString("EPIC", t), "x", t));
		assertEquals(ItemRarity.RARE, ComponentValues.enumValue(ItemRarity.class, new CString("rare", t), "x", t));
	}

	@Test
	public void equipmentSlotsTakeVanillaAndOldNames() {
		assertEquals("mainhand", ItemComponents.slotName(EquipmentSlot.HAND));
		assertEquals("offhand", ItemComponents.slotName(EquipmentSlot.OFF_HAND));
		assertEquals("chest", ItemComponents.slotName(EquipmentSlot.CHEST));
		for(EquipmentSlot slot : EquipmentSlot.values()) {
			assertEquals(slot, ItemComponents.equipmentSlot(ItemComponents.slotName(slot)));
			assertEquals(slot, ItemComponents.equipmentSlot(slot.name()));
		}
		assertEquals(EquipmentSlot.HAND, ItemComponents.equipmentSlot("WEAPON"));
		assertEquals(EquipmentSlot.OFF_HAND, ItemComponents.equipmentSlot("OFF_HAND"));
		assertEquals(EquipmentSlot.FEET, ItemComponents.equipmentSlot("Boots"));
		assertEquals(EquipmentSlot.LEGS, ItemComponents.equipmentSlot("LEGGINGS"));
		assertEquals(EquipmentSlot.CHEST, ItemComponents.equipmentSlot("chestplate"));
		assertEquals(EquipmentSlot.HEAD, ItemComponents.equipmentSlot("HELMET"));
		assertEquals(EquipmentSlot.BODY, ItemComponents.equipmentSlot("BODY"));
		assertEquals(EquipmentSlot.SADDLE, ItemComponents.equipmentSlot("saddle"));
		assertNull(ItemComponents.equipmentSlot("tail"));
	}

	@Test
	public void oldFieldNamesArePicked() {
		Target t = Target.UNKNOWN;
		CArray food = CArray.GetAssociativeArray(t);
		food.set("always", CBoolean.TRUE, t);
		assertEquals("always", ComponentValues.pick(food, "can_always_eat", "always"));
		food.set("can_always_eat", CBoolean.FALSE, t);
		assertEquals("can_always_eat", ComponentValues.pick(food, "can_always_eat", "always"));
		assertNull(ComponentValues.pick(food, "equip_sound", "sound"));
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
