package com.laytonsmith.abstraction.bukkit.components;

import com.destroystokyo.paper.profile.ProfileProperty;
import com.laytonsmith.abstraction.bukkit.BukkitText;
import com.laytonsmith.core.ObjectGenerator;
import com.laytonsmith.core.constructs.CArray;
import com.laytonsmith.core.constructs.CBoolean;
import com.laytonsmith.core.constructs.CInt;
import com.laytonsmith.core.constructs.CNull;
import com.laytonsmith.core.constructs.CString;
import com.laytonsmith.core.constructs.Target;
import com.laytonsmith.core.exceptions.CRE.CREFormatException;
import com.laytonsmith.core.natives.interfaces.Mixed;
import net.kyori.adventure.text.Component;
import org.bukkit.Color;
import org.bukkit.DyeColor;
import org.bukkit.FireworkEffect;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemRarity;
import org.bukkit.profile.PlayerTextures;
import org.junit.After;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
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
	 * Vanilla components left to a CommandHelper key with the same name and format.
	 */
	private static final Set<String> LEFT_OUT = new HashSet<>(Arrays.asList(
			"damage", "unbreakable", "glider", "instrument", "lore", "recipes", "waxed"));

	/**
	 * The CommandHelper meta keys that are still read and written (not vanilla component names). A vanilla key must
	 * never have one of these names, or reading would change the format of that key.
	 */
	private static final Set<String> META_KEYS = new HashSet<>(Arrays.asList("beecount", "brewtime", "burntime",
			"command", "cooktime", "customname", "damage", "delay", "fuel", "glider", "instrument", "item", "lore",
			"maxdelay", "maxnearbyentities", "mindelay", "playerrange", "recipes", "spawncount", "spawnrange",
			"spawntype", "tags", "unbreakable", "waxed"));

	/**
	 * The old keys removed in 3.3.5.5, to their vanilla key.
	 */
	private static final String[][] REMOVED_3355 = {
		{"modifiers", "attribute_modifiers"}, {"items", "bundle_contents"}, {"inventory", "container"},
		{"projectiles", "charged_projectiles"}, {"firework", "fireworks"}, {"effect", "firework_explosion"},
		{"potiontype", "potion_contents"}, {"potions", "potion_contents"}, {"color", "dyed_color"},
		{"owner", "profile"}, {"owneruuid", "profile"}, {"texture", "profile"}, {"title", "written_book_content"},
		{"author", "written_book_content"}, {"generation", "written_book_content"},
		{"pages", "written_book_content"}, {"target", "lodestone_tracker"}, {"lodestone", "lodestone_tracker"},
		{"sherds", "pot_decorations"}, {"remainder", "use_remainder"}, {"blockdata", "block_state"},
		{"signtext", "sign_text_front"}, {"glowing", "sign_text_front"}, {"backtext", "sign_text_back"},
		{"backglowing", "sign_text_back"}, {"backcolor", "sign_text_back"}};

	@After
	public void resetTextOutput() {
		BukkitText.setLegacyOutput(null);
	}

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
		Set<String> fields = new HashSet<>();
		for(ItemComponentCodec<?> codec : ItemComponents.codecs()) {
			fields.add(codec.getFieldName());
		}
		Set<String> missing = new TreeSet<>();
		for(Field f : typesClass().getFields()) {
			if(!Modifier.isStatic(f.getModifiers())) {
				continue;
			}
			if(!fields.contains(f.getName()) && !LEFT_OUT.contains(f.getName().toLowerCase())) {
				missing.add(f.getName().toLowerCase());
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
		assertEquals(49, removed.size());
		for(Map.Entry<String, String> e : removed.entrySet()) {
			assertNotNull(e.getKey() + " points at " + e.getValue() + ", which has no codec",
					ItemComponents.codec(e.getValue()));
			assertNull(e.getKey() + " is itself a codec", ItemComponents.codec(e.getKey()));
			assertFalse(e.getKey() + " is still a meta key", META_KEYS.contains(e.getKey()));
		}
		assertEquals(26, REMOVED_3355.length);
		for(String[] pair : REMOVED_3355) {
			assertEquals(pair[0], pair[1], ObjectGenerator.removedItemMetaKey(pair[0]));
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

	@Test
	public void newCodecsUseVanillaNamesAndPaperTypes() {
		String[] names = {"attribute_modifiers", "bundle_contents", "container", "charged_projectiles", "fireworks",
			"firework_explosion", "potion_contents", "suspicious_stew_effects", "profile", "written_book_content",
			"writable_book_content", "lodestone_tracker", "pot_decorations", "use_remainder", "block_state",
			"sign_text_front", "sign_text_back"};
		assertEquals(17, names.length);
		for(String name : names) {
			assertNotNull(name, ItemComponents.codec(name));
			assertTrue(name, ItemComponents.codec(name).isValued());
		}
		// Paper calls the block_state component BLOCK_DATA
		assertEquals("BLOCK_DATA", ItemComponents.codec("block_state").getFieldName());
		assertNull(ItemComponents.codec("block_data"));
		// only block_state is written through the item meta, so it is written before the others
		for(ItemComponentCodec<?> codec : ItemComponents.codecs()) {
			assertEquals(codec.getName(), codec.getName().equals("block_state"), codec.writesThroughItem());
		}
	}

	private static CArray rgb(int r, int g, int b) {
		Target t = Target.UNKNOWN;
		CArray c = CArray.GetAssociativeArray(t);
		c.set("r", new CInt(r, t), t);
		c.set("g", new CInt(g, t), t);
		c.set("b", new CInt(b, t), t);
		return c;
	}

	private static CArray list(Mixed... values) {
		CArray ret = new CArray(Target.UNKNOWN);
		for(Mixed m : values) {
			ret.push(m, Target.UNKNOWN);
		}
		return ret;
	}

	@Test
	public void fireworkExplosionWritesAndReadsTheSame() {
		Target t = Target.UNKNOWN;
		CArray in = CArray.GetAssociativeArray(t);
		in.set("shape", "star", t);
		in.set("colors", list(rgb(255, 0, 0), rgb(0, 128, 255)), t);
		in.set("fade_colors", list(rgb(1, 2, 3)), t);
		in.set("has_trail", CBoolean.TRUE, t);
		in.set("has_twinkle", CBoolean.FALSE, t);
		FireworkEffect e = ItemComponents.writeFireworkExplosion(in, "x", t);
		CArray out = (CArray) ItemComponents.readFireworkExplosion(e, t);
		assertEquals(in.val(), out.val());
		// read back again: the same effect
		assertEquals(e, ItemComponents.writeFireworkExplosion(out, "x", t));

		CArray old = CArray.GetAssociativeArray(t);
		old.set("type", "BALL_LARGE", t);
		old.set("fade", rgb(9, 9, 9), t);
		old.set("trail", CBoolean.TRUE, t);
		old.set("flicker", CBoolean.TRUE, t);
		CArray read = (CArray) ItemComponents.readFireworkExplosion(
				ItemComponents.writeFireworkExplosion(old, "x", t), t);
		assertEquals("large_ball", read.get("shape", t).val());
		assertEquals("true", read.get("has_twinkle", t).val());
		assertEquals("true", read.get("has_trail", t).val());
		// the Bukkit API needs a color: white when none is given
		assertEquals("255", ((CArray) ((CArray) read.get("colors", t)).get(0, t)).get("g", t).val());
		assertEquals("9", ((CArray) ((CArray) read.get("fade_colors", t)).get(0, t)).get("r", t).val());
	}

	@Test
	public void enumNamesAreVanillaAndTakeOldNames() {
		for(FireworkEffect.Type type : FireworkEffect.Type.values()) {
			assertEquals(type, ItemComponents.fireworkShape(ItemComponents.fireworkShapeName(type)));
			assertEquals(type, ItemComponents.fireworkShape(type.name()));
		}
		assertEquals("small_ball", ItemComponents.fireworkShapeName(FireworkEffect.Type.BALL));
		assertNull(ItemComponents.fireworkShape("square"));

		for(AttributeModifier.Operation op : AttributeModifier.Operation.values()) {
			assertEquals(op, ItemComponents.operation(ItemComponents.operationName(op)));
			assertEquals(op, ItemComponents.operation(op.name()));
		}
		assertEquals("add_value", ItemComponents.operationName(AttributeModifier.Operation.ADD_NUMBER));
		assertEquals("add_multiplied_total",
				ItemComponents.operationName(AttributeModifier.Operation.MULTIPLY_SCALAR_1));
		assertNull(ItemComponents.operation("divide"));

		for(String name : new String[]{"any", "mainhand", "offhand", "hand", "feet", "legs", "chest", "head",
			"armor", "body", "saddle"}) {
			EquipmentSlotGroup group = ItemComponents.slotGroup(name);
			assertNotNull(name, group);
			assertEquals(name, ItemComponents.slotGroupName(group));
		}
		assertEquals(EquipmentSlotGroup.ARMOR, ItemComponents.slotGroup("ARMOR"));
		assertEquals(EquipmentSlotGroup.MAINHAND, ItemComponents.slotGroup("WEAPON"));
		assertEquals(EquipmentSlotGroup.FEET, ItemComponents.slotGroup("boots"));
		assertNull(ItemComponents.slotGroup("tail"));

		assertEquals("wide", ItemComponents.skinModelName(PlayerTextures.SkinModel.CLASSIC));
		assertEquals("slim", ItemComponents.skinModelName(PlayerTextures.SkinModel.SLIM));
		for(PlayerTextures.SkinModel model : PlayerTextures.SkinModel.values()) {
			assertEquals(model, ItemComponents.skinModel(ItemComponents.skinModelName(model)));
			assertEquals(model, ItemComponents.skinModel(model.name()));
		}
		assertNull(ItemComponents.skinModel("tall"));
	}

	@Test
	public void bookGenerationIsANumberAndTakesNames() {
		Target t = Target.UNKNOWN;
		for(int i = 0; i < 4; i++) {
			assertEquals(i, ItemComponents.generation(new CInt(i, t), t));
		}
		assertEquals(0, ItemComponents.generation(new CString("ORIGINAL", t), t));
		assertEquals(1, ItemComponents.generation(new CString("COPY_OF_ORIGINAL", t), t));
		assertEquals(2, ItemComponents.generation(new CString("copy_of_copy", t), t));
		assertEquals(3, ItemComponents.generation(new CString("TATTERED", t), t));
		for(Mixed bad : new Mixed[]{new CInt(4, t), new CInt(-1, t), new CString("NEW", t)}) {
			try {
				ItemComponents.generation(bad, t);
				fail(bad.val());
			} catch (CREFormatException ex) {
				// expected
			}
		}
	}

	@Test
	public void containerSlotsWriteAndReadTheSame() {
		Target t = Target.UNKNOWN;
		CArray in = CArray.GetAssociativeArray(t);
		in.set(0, new CString("a", t), t);
		in.set(3, new CString("b", t), t);
		in.set(5, CNull.NULL, t);
		List<String> slots = ItemComponents.writeSlots(in, "x", 27, (m, tt) -> m.val(), () -> "", t);
		assertEquals(Arrays.asList("a", "", "", "b"), slots);
		CArray out = ItemComponents.readSlots(slots, String::isEmpty, (s, tt) -> new CString(s, tt), t);
		assertEquals(2, out.size());
		assertEquals("a", out.get("0", t).val());
		assertEquals("b", out.get("3", t).val());
		// a normal array is in slot order
		assertEquals(Arrays.asList("p", "q"), ItemComponents.writeSlots(list(new CString("p", t),
				new CString("q", t)), "x", 27, (m, tt) -> m.val(), () -> "", t));
		CArray bad = CArray.GetAssociativeArray(t);
		bad.set(27, new CString("c", t), t);
		CArray named = CArray.GetAssociativeArray(t);
		named.set("fuel", new CString("c", t), t);
		for(CArray a : new CArray[]{bad, named}) {
			try {
				ItemComponents.writeSlots(a, "x", 27, (m, tt) -> m.val(), () -> "", t);
				fail(a.val());
			} catch (CREFormatException ex) {
				// expected
			}
		}
	}

	@Test
	public void profilePropertiesWriteAndReadTheSame() {
		Target t = Target.UNKNOWN;
		List<ProfileProperty> props = Arrays.asList(new ProfileProperty("textures", "e3RleHR1cmVzOnt9fQ==", "sig"),
				new ProfileProperty("other", "v"));
		CArray read = ItemComponents.readProfileProperties(props, t);
		assertEquals(props, ItemComponents.writeProfileProperties(read, t));
		assertEquals("textures", ((CArray) read.get(0, t)).get("name", t).val());
		assertTrue(((CArray) read.get(1, t)).get("signature", t) instanceof CNull);
	}

	@Test
	public void blockStatesWriteAndReadTheSame() {
		Target t = Target.UNKNOWN;
		Map<String, String> states = new TreeMap<>();
		states.put("facing", "north");
		states.put("lit", "true");
		CArray read = ItemComponents.blockStateArray(states, t);
		assertEquals("north", read.get("facing", t).val());
		assertEquals("[facing=north,lit=true]", ItemComponents.blockStateString(read, t));
		CArray in = CArray.GetAssociativeArray(t);
		in.set("level", new CInt(3, t), t);
		in.set("waterlogged", CBoolean.FALSE, t);
		assertEquals("[level=3,waterlogged=false]", ItemComponents.blockStateString(in, t));
		assertEquals(0, ItemComponents.blockStateArray(null, t).size());
	}

	@Test
	public void signAndBookTextIsMiniMessage() {
		Target t = Target.UNKNOWN;
		BukkitText.setLegacyOutput(false);
		List<Component> lines = ItemComponents.signLines(list(new CString("<red>Hello", t), CNull.NULL), "x", t);
		assertEquals(4, lines.size());
		CArray out = ItemComponents.signMessages(lines, t);
		assertEquals("<red>Hello", out.get(0, t).val());
		assertEquals("", out.get(3, t).val());
		assertEquals(lines, ItemComponents.signLines(out, "x", t));
		// section codes are taken on writing
		String legacy = ItemComponents.signMessages(ItemComponents.signLines(list(new CString("\u00a7cHi", t)),
				"x", t), t).get(0, t).val();
		assertTrue(legacy, legacy.contains("red") && legacy.contains("Hi") && legacy.indexOf('\u00a7') < 0);
		try {
			ItemComponents.signLines(list(new CString("1", t), new CString("2", t), new CString("3", t),
					new CString("4", t), new CString("5", t)), "x", t);
			fail();
		} catch (CREFormatException ex) {
			// expected
		}
		List<Component> pages = ItemComponents.bookPages(list(new CString("<bold>Once", t)), t);
		assertEquals("<bold>Once", ItemComponents.signMessages(pages, t).get(0, t).val());
	}

	@Test
	public void potSidesAreInVanillaOrder() {
		Target t = Target.UNKNOWN;
		Mixed[] sides = ItemComponents.potSides(list(new CString("angler_pottery_sherd", t),
				new CString("minecraft:brick", t)), t);
		assertEquals(4, sides.length);
		assertEquals("angler_pottery_sherd", sides[0].val());
		assertEquals("minecraft:brick", sides[1].val());
		assertNull(sides[2]);
		assertNull(sides[3]);
		CArray named = CArray.GetAssociativeArray(t);
		named.set("front", new CString("skull_pottery_sherd", t), t);
		named.set("back", new CString("arms_up_pottery_sherd", t), t);
		sides = ItemComponents.potSides(named, t);
		assertEquals("arms_up_pottery_sherd", sides[0].val());
		assertNull(sides[1]);
		assertEquals("skull_pottery_sherd", sides[3].val());
		try {
			ItemComponents.potSides(list(new CString("a", t), new CString("b", t), new CString("c", t),
					new CString("d", t), new CString("e", t)), t);
			fail();
		} catch (CREFormatException ex) {
			// expected
		}
	}
}
