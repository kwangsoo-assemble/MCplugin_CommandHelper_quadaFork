/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package com.laytonsmith.core.functions;

import com.laytonsmith.PureUtilities.Common.StringUtils;
import com.laytonsmith.abstraction.MCAttributeModifier;
import com.laytonsmith.abstraction.MCItemMeta;
import com.laytonsmith.abstraction.MCItemStack;
import com.laytonsmith.abstraction.MCLeatherArmorMeta;
import com.laytonsmith.abstraction.MCPlayer;
import com.laytonsmith.abstraction.entities.MCTropicalFish;
import com.laytonsmith.abstraction.enums.MCAttribute;
import com.laytonsmith.abstraction.enums.MCAxolotlType;
import com.laytonsmith.abstraction.enums.MCDyeColor;
import com.laytonsmith.abstraction.enums.MCEntityType;
import com.laytonsmith.abstraction.enums.MCEquipmentSlot;
import com.laytonsmith.abstraction.enums.MCEquipmentSlotGroup;
import com.laytonsmith.abstraction.enums.MCFireworkType;
import com.laytonsmith.abstraction.enums.MCItemFlag;
import com.laytonsmith.abstraction.enums.MCPatternShape;
import com.laytonsmith.abstraction.enums.MCPotionType;
import com.laytonsmith.abstraction.enums.MCTagType;
import com.laytonsmith.abstraction.enums.MCTrimMaterial;
import com.laytonsmith.abstraction.enums.MCTrimPattern;
import com.laytonsmith.annotations.api;
import com.laytonsmith.annotations.seealso;
import com.laytonsmith.core.ArgumentValidation;
import com.laytonsmith.core.MSVersion;
import com.laytonsmith.core.ObjectGenerator;
import com.laytonsmith.core.Static;
import com.laytonsmith.core.constructs.CArray;
import com.laytonsmith.core.constructs.CBoolean;
import com.laytonsmith.core.constructs.CNull;
import com.laytonsmith.core.constructs.CVoid;
import com.laytonsmith.core.constructs.Target;
import com.laytonsmith.core.environments.CommandHelperEnvironment;
import com.laytonsmith.core.environments.Environment;
import com.laytonsmith.core.exceptions.CRE.CRECastException;
import com.laytonsmith.core.exceptions.CRE.CREFormatException;
import com.laytonsmith.core.exceptions.CRE.CRENotFoundException;
import com.laytonsmith.core.exceptions.CRE.CREPlayerOfflineException;
import com.laytonsmith.core.exceptions.CRE.CREThrowable;
import com.laytonsmith.core.exceptions.ConfigCompileException;
import com.laytonsmith.core.exceptions.ConfigRuntimeException;
import com.laytonsmith.core.natives.interfaces.Mixed;

import java.util.ArrayList;
import java.util.List;

/**
 *
 */
public class ItemMeta {

	public static String docs() {
		return "These functions manipulate an item's meta data. The items are modified in a player's inventory.";
	}

	@api(environments = {CommandHelperEnvironment.class})
	@seealso({set_itemmeta.class})
	public static class get_itemmeta extends AbstractFunction {

		@Override
		public Class<? extends CREThrowable>[] thrown() {
			return new Class[]{CREPlayerOfflineException.class, CRECastException.class};
		}

		@Override
		public boolean isRestricted() {
			return true;
		}

		@Override
		public Boolean runAsync() {
			return false;
		}

		@Override
		public Mixed exec(Target t, Environment environment, Mixed... args) throws ConfigRuntimeException {
			MCPlayer p;
			MCItemStack is;
			Mixed slot;
			if(args.length == 2) {
				p = Static.GetPlayer(args[0], t);
				slot = args[1];
			} else {
				p = environment.getEnv(CommandHelperEnvironment.class).GetPlayer();
				Static.AssertPlayerNonNull(p, t);
				slot = args[0];
			}
			is = p.getItemAt(slot instanceof CNull ? null : ArgumentValidation.getInt32(slot, t));
			return ObjectGenerator.GetGenerator().itemMeta(is, t);
		}

		@Override
		public String getName() {
			return "get_itemmeta";
		}

		@Override
		public Integer[] numArgs() {
			return new Integer[]{1, 2};
		}

		@Override
		public String docs() {
			String docs = getBundledDocs();
			docs = docs.replace("%ITEM_FLAGS%", StringUtils.Join(MCItemFlag.values(), ", ", ", or ", " or "));
			docs = docs.replace("%POTION_TYPES%", StringUtils.Join(MCPotionType.values(), ", ", ", or ", " or "));
			docs = docs.replace("%DYE_COLORS%", StringUtils.Join(MCDyeColor.values(), ", ", ", or ", " or "));
			docs = docs.replace("%PATTERN_SHAPES%", StringUtils.Join(MCPatternShape.values(), ", ", ", or ", " or "));
			docs = docs.replace("%FISH_PATTERNS%", StringUtils.Join(MCTropicalFish.MCPattern.values(), ", ", ", or ", " or "));
			docs = docs.replace("%FIREWORK_TYPES%", StringUtils.Join(MCFireworkType.values(), ", ", ", or ", " or "));
			List<String> spawnable = new ArrayList<>();
			for(MCEntityType type : MCEntityType.values()) {
				if(type.isSpawnable()) {
					spawnable.add(type.name());
				}
			}
			docs = docs.replace("%ENTITY_TYPES%", StringUtils.Join(spawnable, ", ", ", or ", " or "));
			docs = docs.replace("%ATTRIBUTES%", StringUtils.Join(MCAttribute.values(), ", ", ", or ", " or "));
			docs = docs.replace("%OPERATIONS%", StringUtils.Join(MCAttributeModifier.Operation.values(), ", ", ", or ", " or "));
			docs = docs.replace("%SLOTS%", StringUtils.Join(MCEquipmentSlot.values(), ", ", ", or ", " or "));
			docs = docs.replace("%SLOTGROUPS%", StringUtils.Join(MCEquipmentSlotGroup.values(), ", ", ", or ", " or "));
			docs = docs.replace("%AXOLOTL_TYPES%", StringUtils.Join(MCAxolotlType.values(), ", ", ", or ", " or "));
			docs = docs.replace("%TRIM_PATTERNS%", StringUtils.Join(MCTrimPattern.values(), ", ", ", or ", " or "));
			docs = docs.replace("%TRIM_MATERIALS%", StringUtils.Join(MCTrimMaterial.values(), ", ", ", or ", " or "));
			docs = docs.replace("%TAG_TYPES%", StringUtils.Join(MCTagType.values(), ", ", ", or ", " or "));
			return docs;
		}

		@Override
		public MSVersion since() {
			return MSVersion.V3_3_1;
		}

		@Override
		public ExampleScript[] examples() throws ConfigCompileException {
			return new ExampleScript[]{
				new ExampleScript("Demonstrates generic meta for a tool in your main hand.",
					"msg(get_itemmeta(null))",
					"{lore: {Look at my sword, my sword is amazing}, tags: null, damage: 0,"
							+ " unbreakable: false, custom_name: AmazingSword}"),
				new ExampleScript("Demonstrates a written book (excluding generic meta)",
					"msg(get_itemmeta(null))",
					"{written_book_content: {author: PseudoKnight, generation: 0, pages: {Once upon a time...,"
							+ " <bold>The End.}, resolved: true, title: Short Story}}"),
				new ExampleScript("Demonstrates an EnchantedBook (excluding generic meta)",
					"msg(get_itemmeta(null))",
					"{stored_enchantments: {minecraft:flame: 1}}"),
				new ExampleScript("Demonstrates a custom firework (excluding generic meta)",
					"msg(get_itemmeta(null))",
					"{fireworks: {explosions: {{colors: {{b: 240, g: 240, r: 240}, {b: 44, g: 49, r: 179}},"
							+ " fade_colors: {}, has_trail: false, has_twinkle: true, shape: star},"
							+ " {colors: {{b: 255, g: 255, r: 255}}, fade_colors: {{b: 0, g: 0, r: 255}},"
							+ " has_trail: true, has_twinkle: false, shape: burst}}, flight_duration: 2}}")
			};
		}

	}

	@api(environments = {CommandHelperEnvironment.class})
	@seealso({get_itemmeta.class})
	public static class set_itemmeta extends AbstractFunction {

		@Override
		public Class<? extends CREThrowable>[] thrown() {
			return new Class[]{CREPlayerOfflineException.class, CREFormatException.class,
				CRECastException.class, CRENotFoundException.class};
		}

		@Override
		public boolean isRestricted() {
			return true;
		}

		@Override
		public Boolean runAsync() {
			return false;
		}

		@Override
		public Mixed exec(Target t, Environment environment, Mixed... args) throws ConfigRuntimeException {
			MCPlayer p;
			Mixed slot;
			Mixed meta;
			MCItemStack is;
			if(args.length == 3) {
				p = Static.GetPlayer(args[0], t);
				slot = args[1];
				meta = args[2];
			} else {
				p = environment.getEnv(CommandHelperEnvironment.class).GetPlayer();
				Static.AssertPlayerNonNull(p, t);
				slot = args[0];
				meta = args[1];
			}
			is = p.getItemAt(slot instanceof CNull ? null : ArgumentValidation.getInt32(slot, t));
			if(is == null) {
				throw new CRECastException("There is no item at slot " + slot, t);
			}
			is.setItemMeta(ObjectGenerator.GetGenerator().itemMeta(meta, is.getType(), t));
			ObjectGenerator.GetGenerator().itemComponents(is, meta, t);
			return CVoid.VOID;
		}

		@Override
		public String getName() {
			return "set_itemmeta";
		}

		@Override
		public Integer[] numArgs() {
			return new Integer[]{2, 3};
		}

		@Override
		public String docs() {
			return "void {[player,] slot, itemMetaArray} Applies the data from the given array to the item at the"
					+ " specified slot. Unused fields will use defaults. If null or an empty array is supplied, or if"
					+ " none of the given fields are applicable, the item will become default, as this function"
					+ " overwrites any existing data. See {{function|get_itemmeta}} for available fields."
					+ " Vanilla component fields (snake_case, e.g. custom_name) are applied after the other fields;"
					+ " a null vanilla field removes that component. Removed old fields (display, model, enchants,"
					+ " potions, pages, owner, inventory ...)"
					+ " throw a FormatException that names the vanilla field to use."
					+ " If the item does not yet exist, use {{function|set_pinv}} instead.";
		}

		@Override
		public MSVersion since() {
			return MSVersion.V3_3_1;
		}

		@Override
		public ExampleScript[] examples() throws ConfigCompileException {
			return new ExampleScript[]{
				new ExampleScript("Demonstrates removing all meta", "set_itemmeta(null, null)",
				"This will make the item in your hand completely ordinary"),
				new ExampleScript("Demonstrates a generic item with meta",
				"set_itemmeta(null, array(custom_name: 'Amazing Sword', lore: array('Look at my sword', 'my sword is amazing')))",
				"The item in your hands is now amazing, but has no other meta."),
				new ExampleScript("Demonstrates a written book",
				"set_itemmeta(null, array(written_book_content: array(author: 'Writer', title: 'Epic Story',"
						+ " pages: array('Once upon a time', '<bold>The end.'))))",
				"This will write a very short story in a book"),
				new ExampleScript("Demonstrates an EnchantedBook",
				"set_itemmeta(null, array(stored_enchantments: array(sharpness: 25, 'unbreaking': 3)))",
				"This enchanted book now contains Unbreaking 3 and Sharpness 25"),
				new ExampleScript("Demonstrates coloring leather armor",
				"set_itemmeta(102, array(dyed_color: array(r: 50, b: 150, g: 100)))",
				"This will make your leather chestplate blue-ish"),
				new ExampleScript("Demonstrates a player head",
				"set_itemmeta(103, array(profile: array(id: puuid(), name: player())))",
				"This puts your skin on the player head you are wearing"),
				new ExampleScript("Demonstrates making a custom potion",
				"set_itemmeta(5, array(custom_name: 'Potion of Frog Leaping', potion_contents: array("
						+ "custom_color: array(r: 0, g: 200, b: 50), custom_effects: array(array(id: 'jump_boost',"
						+ " amplifier: 4, duration: 1800, ambient: true, show_particles: false, show_icon: true)))))",
				"Turns the potion in slot 5 into a green Potion of Leaping V with no potion particles."),
				new ExampleScript("Demonstrates hiding a potion effect",
				"@meta = get_itemmeta(4);"
						+ "@meta['tooltip_display'] = array(hidden_components: array('minecraft:potion_contents'));"
						+ "set_itemmeta(4, @meta);",
				"Hides the potion effects in the tooltip of the item in slot 4."),
				new ExampleScript("Demonstrates making a custom banner",
				"set_itemmeta(0, array(banner_patterns: array(array(pattern: 'skull', color: 'BLACK'))))",
				"This banner will now have a black skull."),
				new ExampleScript("Demonstrates making a custom firework",
				"set_itemmeta(null, array(fireworks: array(flight_duration: 1, explosions: array(array("
				+ "shape: 'creeper', colors: array(array(r: 0, g: 255, b: 0)))))));",
				"This firework will now store a green creeper face effect.")
			};
		}

	}

	@api(environments = {CommandHelperEnvironment.class})
	public static class get_armor_color extends AbstractFunction {

		@Override
		public Class<? extends CREThrowable>[] thrown() {
			return new Class[]{CRECastException.class, CREPlayerOfflineException.class};
		}

		@Override
		public boolean isRestricted() {
			return true;
		}

		@Override
		public Boolean runAsync() {
			return false;
		}

		@Override
		public Mixed exec(Target t, Environment environment, Mixed... args) throws ConfigRuntimeException {
			MCPlayer p = environment.getEnv(CommandHelperEnvironment.class).GetPlayer();
			int slot;
			if(args.length == 2) {
				p = Static.GetPlayer(args[0], t);
				slot = ArgumentValidation.getInt32(args[1], t);
			} else {
				slot = ArgumentValidation.getInt32(args[0], t);
			}
			Static.AssertPlayerNonNull(p, t);
			MCItemStack is = p.getItemAt(slot);
			if(is == null) {
				throw new CRECastException("There is no item at slot " + slot, t);
			}
			MCItemMeta im = is.getItemMeta();
			if(im instanceof MCLeatherArmorMeta) {
				return ObjectGenerator.GetGenerator().color(((MCLeatherArmorMeta) im).getColor(), t);
			} else {
				throw new CRECastException("The item at slot " + slot + " is not leather armor.", t);
			}
		}

		@Override
		public String getName() {
			return "get_armor_color";
		}

		@Override
		public Integer[] numArgs() {
			return new Integer[]{1, 2};
		}

		@Override
		public String docs() {
			return "colorArray {[player], inventorySlot} Returns a color array for the color of the leather armor at"
					+ " the given slot. A CastException is thrown if this is not leather armor at that slot. The color"
					+ " array returned will look like: array(r: 0, g: 0, b: 0)";
		}

		@Override
		public MSVersion since() {
			return MSVersion.V3_3_1;
		}

	}

	@api(environments = {CommandHelperEnvironment.class})
	public static class set_armor_color extends AbstractFunction {

		@Override
		public Class<? extends CREThrowable>[] thrown() {
			return new Class[]{CRECastException.class, CREPlayerOfflineException.class, CREFormatException.class};
		}

		@Override
		public boolean isRestricted() {
			return true;
		}

		@Override
		public Boolean runAsync() {
			return false;
		}

		@Override
		public Mixed exec(Target t, Environment environment, Mixed... args) throws ConfigRuntimeException {
			MCPlayer p = environment.getEnv(CommandHelperEnvironment.class).GetPlayer();
			int slot;
			CArray color;
			if(args.length == 3) {
				p = Static.GetPlayer(args[0], t);
				slot = ArgumentValidation.getInt32(args[1], t);
				if(args[2].isInstanceOf(CArray.TYPE)) {
					color = (CArray) args[2];
				} else {
					throw new CREFormatException("Expected an array but received " + args[2] + " instead.", t);
				}
			} else {
				slot = ArgumentValidation.getInt32(args[0], t);
				if(args[1].isInstanceOf(CArray.TYPE)) {
					color = (CArray) args[1];
				} else {
					throw new CREFormatException("Expected an array but received " + args[1] + " instead.", t);
				}
			}
			Static.AssertPlayerNonNull(p, t);
			MCItemStack is = p.getItemAt(slot);
			if(is == null) {
				throw new CRECastException("There is no item at slot " + slot, t);
			}
			MCItemMeta im = is.getItemMeta();
			if(im instanceof MCLeatherArmorMeta) {
				((MCLeatherArmorMeta) im).setColor(ObjectGenerator.GetGenerator().color(color, t));
				is.setItemMeta(im);
			} else {
				throw new CRECastException("The item at slot " + slot + " is not leather armor", t);
			}
			return CVoid.VOID;
		}

		@Override
		public String getName() {
			return "set_armor_color";
		}

		@Override
		public Integer[] numArgs() {
			return new Integer[]{2, 3};
		}

		@Override
		public String docs() {
			return "void {[player], slot, colorArray} Sets the color of the leather armor at the given slot. colorArray"
					+ " should be an array that matches one of the formats: array(r: 0, g: 0, b: 0)"
					+ " array(red: 0, green: 0, blue: 0)"
					+ " array(0, 0, 0)";
		}

		@Override
		public MSVersion since() {
			return MSVersion.V3_3_1;
		}

	}

	@api(environments = {CommandHelperEnvironment.class})
	public static class is_leather_armor extends AbstractFunction {

		@Override
		public Class<? extends CREThrowable>[] thrown() {
			return new Class[]{CRECastException.class, CREPlayerOfflineException.class};
		}

		@Override
		public boolean isRestricted() {
			return true;
		}

		@Override
		public Boolean runAsync() {
			return false;
		}

		@Override
		public Mixed exec(Target t, Environment environment, Mixed... args) throws ConfigRuntimeException {
			MCPlayer p;
			Mixed slot;
			if(args.length == 2) {
				p = Static.GetPlayer(args[0], t);
				slot = args[1];
			} else {
				p = environment.getEnv(CommandHelperEnvironment.class).GetPlayer();
				Static.AssertPlayerNonNull(p, t);
				slot = args[0];
			}
			MCItemStack is = p.getItemAt(slot instanceof CNull ? null : ArgumentValidation.getInt32(slot, t));
			if(is == null) {
				return CBoolean.FALSE;
			}
			return CBoolean.get(is.getItemMeta() instanceof MCLeatherArmorMeta);
		}

		@Override
		public String getName() {
			return "is_leather_armor";
		}

		@Override
		public Integer[] numArgs() {
			return new Integer[]{1, 2};
		}

		@Override
		public String docs() {
			return "boolean {[player], itemSlot} Returns true if the item at the given slot is a piece of leather"
					+ " armor, that is, if dying it is allowed.";
		}

		@Override
		public MSVersion since() {
			return MSVersion.V3_3_1;
		}

	}
}
