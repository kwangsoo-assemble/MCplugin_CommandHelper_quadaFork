package com.laytonsmith.abstraction.bukkit.components;

import com.laytonsmith.abstraction.MCItemStack;
import com.laytonsmith.abstraction.bukkit.BukkitMCItemStack;
import com.laytonsmith.abstraction.bukkit.BukkitText;
import com.laytonsmith.core.ArgumentValidation;
import com.laytonsmith.core.ObjectGenerator;
import com.laytonsmith.core.constructs.CArray;
import com.laytonsmith.core.constructs.CInt;
import com.laytonsmith.core.constructs.CNull;
import com.laytonsmith.core.constructs.CString;
import com.laytonsmith.core.constructs.Target;
import com.laytonsmith.core.exceptions.CRE.CREFormatException;
import com.laytonsmith.core.natives.interfaces.Mixed;
import io.papermc.paper.block.BlockPredicate;
import io.papermc.paper.block.pot.PotPatternType;
import io.papermc.paper.datacomponent.DataComponentType;
import io.papermc.paper.datacomponent.item.AttackRange;
import io.papermc.paper.datacomponent.item.BannerPatternLayers;
import io.papermc.paper.datacomponent.item.BlocksAttacks;
import io.papermc.paper.datacomponent.item.Consumable;
import io.papermc.paper.datacomponent.item.CustomModelData;
import io.papermc.paper.datacomponent.item.DamageResistant;
import io.papermc.paper.datacomponent.item.DeathProtection;
import io.papermc.paper.datacomponent.item.DyedItemColor;
import io.papermc.paper.datacomponent.item.Enchantable;
import io.papermc.paper.datacomponent.item.Equippable;
import io.papermc.paper.datacomponent.item.FoodProperties;
import io.papermc.paper.datacomponent.item.ItemAdventurePredicate;
import io.papermc.paper.datacomponent.item.ItemArmorTrim;
import io.papermc.paper.datacomponent.item.ItemEnchantments;
import io.papermc.paper.datacomponent.item.JukeboxPlayable;
import io.papermc.paper.datacomponent.item.KineticWeapon;
import io.papermc.paper.datacomponent.item.MapDecorations;
import io.papermc.paper.datacomponent.item.MapId;
import io.papermc.paper.datacomponent.item.MobVisibility;
import io.papermc.paper.datacomponent.item.OminousBottleAmplifier;
import io.papermc.paper.datacomponent.item.PiercingWeapon;
import io.papermc.paper.datacomponent.item.Repairable;
import io.papermc.paper.datacomponent.item.SeededContainerLoot;
import io.papermc.paper.datacomponent.item.SulfurCubeContent;
import io.papermc.paper.datacomponent.item.SwingAnimation;
import io.papermc.paper.datacomponent.item.Tool;
import io.papermc.paper.datacomponent.item.TooltipDisplay;
import io.papermc.paper.datacomponent.item.UseCooldown;
import io.papermc.paper.datacomponent.item.UseEffects;
import io.papermc.paper.datacomponent.item.VillagerFood;
import io.papermc.paper.datacomponent.item.Weapon;
import io.papermc.paper.datacomponent.item.blocksattacks.DamageReduction;
import io.papermc.paper.datacomponent.item.blocksattacks.ItemDamageFunction;
import io.papermc.paper.datacomponent.item.consumable.ItemUseAnimation;
import io.papermc.paper.item.MapPostProcessing;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.set.RegistryKeySet;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.util.TriState;
import org.bukkit.Art;
import org.bukkit.Color;
import org.bukkit.DyeColor;
import org.bukkit.Keyed;
import org.bukkit.Sound;
import org.bukkit.block.banner.Pattern;
import org.bukkit.block.banner.PatternType;
import org.bukkit.damage.DamageType;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Axolotl;
import org.bukkit.entity.Cat;
import org.bukkit.entity.Chicken;
import org.bukkit.entity.Cow;
import org.bukkit.entity.Fox;
import org.bukkit.entity.Frog;
import org.bukkit.entity.Horse;
import org.bukkit.entity.Llama;
import org.bukkit.entity.MushroomCow;
import org.bukkit.entity.Parrot;
import org.bukkit.entity.Pig;
import org.bukkit.entity.Rabbit;
import org.bukkit.entity.Salmon;
import org.bukkit.entity.TropicalFish;
import org.bukkit.entity.Villager;
import org.bukkit.entity.Wolf;
import org.bukkit.entity.ZombieNautilus;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemRarity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;
import org.bukkit.map.MapCursor;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

import static com.laytonsmith.abstraction.bukkit.components.ComponentValues.bool;
import static com.laytonsmith.abstraction.bukkit.components.ComponentValues.get;
import static com.laytonsmith.abstraction.bukkit.components.ComponentValues.getBool;
import static com.laytonsmith.abstraction.bukkit.components.ComponentValues.getFloat;
import static com.laytonsmith.abstraction.bukkit.components.ComponentValues.getInt;
import static com.laytonsmith.abstraction.bukkit.components.ComponentValues.has;
import static com.laytonsmith.abstraction.bukkit.components.ComponentValues.integer;
import static com.laytonsmith.abstraction.bukkit.components.ComponentValues.key;
import static com.laytonsmith.abstraction.bukkit.components.ComponentValues.keySet;
import static com.laytonsmith.abstraction.bukkit.components.ComponentValues.list;
import static com.laytonsmith.abstraction.bukkit.components.ComponentValues.map;
import static com.laytonsmith.abstraction.bukkit.components.ComponentValues.num;
import static com.laytonsmith.abstraction.bukkit.components.ComponentValues.optSound;
import static com.laytonsmith.abstraction.bukkit.components.ComponentValues.pick;
import static com.laytonsmith.abstraction.bukkit.components.ComponentValues.toKeySet;
import static com.laytonsmith.abstraction.bukkit.components.ComponentValues.toSound;

/**
 * The table of vanilla data components that item arrays carry under their vanilla name, next to the CommandHelper
 * meta keys that have no vanilla counterpart here. Components whose vanilla name is a CommandHelper key with the same
 * format ({@code damage}, {@code unbreakable}, {@code glider}, {@code instrument}, {@code lore}, {@code recipes},
 * {@code waxed}) are left to that key. Old keys that held a component of this table under another name were removed:
 * see {@link com.laytonsmith.core.ObjectGenerator#removedItemMetaKey(String)}.
 */
public final class ItemComponents {

	private ItemComponents() {
	}

	private static final Map<String, ItemComponentCodec<?>> CODECS = new LinkedHashMap<>();

	private static void add(ItemComponentCodec<?> codec) {
		if(CODECS.put(codec.getName(), codec) != null) {
			throw new IllegalStateException("Duplicate item component codec " + codec.getName());
		}
	}

	// ---- codec shapes ----

	/**
	 * A value from a registry that packs or plugins can add: full key out, any key form in.
	 */
	private static <T extends Keyed> void registryValue(String name, Class<T> cls, Supplier<RegistryKey<T>> registry) {
		add(new ItemComponentCodec<T>(name, cls, ComponentValues::key,
				(v, t) -> ComponentValues.registryValue(registry.get(), v, name, t)));
	}

	/**
	 * A fixed value that the server keeps in a registry (villager type ...): uppercase name out, any form in.
	 */
	private static <T extends Keyed> void fixedRegistryValue(String name, Class<T> cls,
			Supplier<RegistryKey<T>> registry) {
		add(new ItemComponentCodec<T>(name, cls, ComponentValues::fixedKey,
				(v, t) -> ComponentValues.registryValue(registry.get(), v, name, t)));
	}

	private static <E extends Enum<E>> void enumValue(String name, Class<E> cls) {
		add(new ItemComponentCodec<E>(name, cls, (v, t) -> new CString(v.name(), t),
				(v, t) -> ComponentValues.enumValue(cls, v, name, t)));
	}

	private static void intValue(String name) {
		add(new ItemComponentCodec<Integer>(name, Integer.class, (v, t) -> new CInt(v, t),
				(v, t) -> ArgumentValidation.getInt32(v, t)));
	}

	private static void floatValue(String name) {
		add(new ItemComponentCodec<Float>(name, Float.class, ComponentValues::num,
				(v, t) -> ArgumentValidation.getDouble32(v, t)));
	}

	private static void keyValue(String name) {
		add(new ItemComponentCodec<Key>(name, Key.class, ComponentValues::key,
				(v, t) -> ComponentValues.toKey(v, name, t)));
	}

	private static <T> void value(String name, Class<?> cls, ItemComponentCodec.Reader<T> reader,
			ItemComponentCodec.Writer<T> writer) {
		add(new ItemComponentCodec<T>(name, cls, reader, writer));
	}

	static {
		// (1) mob and sound variants that data packs can add
		registryValue("cat_variant", Cat.Type.class, () -> RegistryKey.CAT_VARIANT);
		registryValue("cat_sound_variant", Cat.SoundVariant.class, () -> RegistryKey.CAT_SOUND_VARIANT);
		registryValue("chicken_variant", Chicken.Variant.class, () -> RegistryKey.CHICKEN_VARIANT);
		registryValue("chicken_sound_variant", Chicken.SoundVariant.class, () -> RegistryKey.CHICKEN_SOUND_VARIANT);
		registryValue("cow_variant", Cow.Variant.class, () -> RegistryKey.COW_VARIANT);
		registryValue("cow_sound_variant", Cow.SoundVariant.class, () -> RegistryKey.COW_SOUND_VARIANT);
		registryValue("pig_variant", Pig.Variant.class, () -> RegistryKey.PIG_VARIANT);
		registryValue("pig_sound_variant", Pig.SoundVariant.class, () -> RegistryKey.PIG_SOUND_VARIANT);
		registryValue("wolf_variant", Wolf.Variant.class, () -> RegistryKey.WOLF_VARIANT);
		registryValue("wolf_sound_variant", Wolf.SoundVariant.class, () -> RegistryKey.WOLF_SOUND_VARIANT);
		registryValue("frog_variant", Frog.Variant.class, () -> RegistryKey.FROG_VARIANT);
		registryValue("zombie_nautilus_variant", ZombieNautilus.Variant.class,
				() -> RegistryKey.ZOMBIE_NAUTILUS_VARIANT);
		registryValue("painting_variant", Art.class, () -> RegistryKey.PAINTING_VARIANT);
		// (1) fixed variants
		fixedRegistryValue("villager_variant", Villager.Type.class, () -> RegistryKey.VILLAGER_TYPE);
		enumValue("axolotl_variant", Axolotl.Variant.class);
		enumValue("fox_variant", Fox.Type.class);
		enumValue("horse_variant", Horse.Color.class);
		enumValue("llama_variant", Llama.Color.class);
		enumValue("mooshroom_variant", MushroomCow.Variant.class);
		enumValue("parrot_variant", Parrot.Variant.class);
		enumValue("rabbit_variant", Rabbit.Type.class);
		enumValue("salmon_size", Salmon.Variant.class);
		enumValue("tropical_fish_pattern", TropicalFish.Pattern.class);
		// (1) collars and colors
		enumValue("cat_collar", DyeColor.class);
		enumValue("wolf_collar", DyeColor.class);
		enumValue("sheep_color", DyeColor.class);
		enumValue("shulker_color", DyeColor.class);
		enumValue("tropical_fish_base_color", DyeColor.class);
		enumValue("tropical_fish_pattern_color", DyeColor.class);
		enumValue("cushion_color", DyeColor.class);
		enumValue("base_color", DyeColor.class);
		enumValue("dye", DyeColor.class);

		// (2) registry and tag values
		registryValue("damage_type", DamageType.class, () -> RegistryKey.DAMAGE_TYPE);
		value("damage_resistant", DamageResistant.class,
				(DamageResistant v, Target t) -> keySet(v.types(), t),
				(v, t) -> DamageResistant.damageResistant(
						toKeySet(RegistryKey.DAMAGE_TYPE, field(v, "types"), "damage_resistant", t)));
		value("repairable", Repairable.class,
				(Repairable v, Target t) -> keySet(v.types(), t),
				(v, t) -> Repairable.repairable(toKeySet(RegistryKey.ITEM, field(v, "items"), "repairable", t)));
		value("tool", Tool.class, ItemComponents::readTool, ItemComponents::writeTool);
		value("can_break", ItemAdventurePredicate.class, ItemComponents::readPredicate,
				(v, t) -> writePredicate(v, "can_break", t));
		value("can_place_on", ItemAdventurePredicate.class, ItemComponents::readPredicate,
				(v, t) -> writePredicate(v, "can_place_on", t));
		value("provides_banner_patterns", RegistryKeySet.class,
				(RegistryKeySet<PatternType> v, Target t) -> keySet(v, t),
				(v, t) -> toKeySet(RegistryKey.BANNER_PATTERN, v, "provides_banner_patterns", t));
		registryValue("provides_trim_material", TrimMaterial.class, () -> RegistryKey.TRIM_MATERIAL);
		registryValue("provides_pottery_pattern", PotPatternType.class, () -> RegistryKey.DECORATED_POT_PATTERN);
		value("break_sound", Sound.class, ComponentValues::sound, (v, t) -> toSound(v, "break_sound", t));
		value("consumable", Consumable.class, ItemComponents::readConsumable, ItemComponents::writeConsumable);
		value("death_protection", DeathProtection.class,
				(DeathProtection v, Target t) -> {
					CArray ret = CArray.GetAssociativeArray(t);
					ret.set("death_effects", ComponentValues.consumeEffects(v.deathEffects(), t), t);
					return ret;
				},
				(v, t) -> {
					CArray a = map(v, "death_protection", t);
					return DeathProtection.deathProtection(has(a, "death_effects")
							? ComponentValues.toConsumeEffects(a.get("death_effects", t), "death_protection", t)
							: new ArrayList<>());
				});
		value("blocks_attacks", BlocksAttacks.class, ItemComponents::readBlocksAttacks,
				ItemComponents::writeBlocksAttacks);
		value("enchantments", ItemEnchantments.class, ItemComponents::readEnchantments,
				(v, t) -> writeEnchantments(v, "enchantments", t));
		value("stored_enchantments", ItemEnchantments.class, ItemComponents::readEnchantments,
				(v, t) -> writeEnchantments(v, "stored_enchantments", t));
		value("banner_patterns", BannerPatternLayers.class, ItemComponents::readBannerPatterns,
				ItemComponents::writeBannerPatterns);
		value("jukebox_playable", JukeboxPlayable.class,
				(JukeboxPlayable v, Target t) -> key(v.jukeboxSong(), t),
				(v, t) -> JukeboxPlayable.jukeboxPlayable(ComponentValues.registryValue(RegistryKey.JUKEBOX_SONG,
						v, "jukebox_playable", t)).build());

		// (3) the rest
		value("item_name", Component.class, (Component v, Target t) -> new CString(BukkitText.out(v), t),
				(v, t) -> BukkitText.in(v.val()));
		value("custom_name", Component.class, (Component v, Target t) -> new CString(BukkitText.out(v), t),
				(v, t) -> BukkitText.in(v.val()));
		value("rarity", ItemRarity.class, ItemComponents::readRarity,
				(v, t) -> ComponentValues.enumValue(ItemRarity.class, v, "rarity", t));
		value("trim", ItemArmorTrim.class, ItemComponents::readTrim, ItemComponents::writeTrim);
		value("food", FoodProperties.class, ItemComponents::readFood, ItemComponents::writeFood);
		value("equippable", Equippable.class, ItemComponents::readEquippable, ItemComponents::writeEquippable);
		value("container_loot", SeededContainerLoot.class, ItemComponents::readContainerLoot,
				ItemComponents::writeContainerLoot);
		value("sulfur_cube_content", SulfurCubeContent.class, ItemComponents::readSulfurCubeContent,
				ItemComponents::writeSulfurCubeContent);
		keyValue("item_model");
		keyValue("tooltip_style");
		keyValue("note_block_sound");
		intValue("max_stack_size");
		intValue("max_damage");
		intValue("repair_cost");
		value("enchantment_glint_override", Boolean.class, (Boolean v, Target t) -> bool(v),
				(v, t) -> ArgumentValidation.getBooleanObject(v, t));
		add(new ItemComponentCodec<Void>("intangible_projectile"));
		value("enchantable", Enchantable.class, (Enchantable v, Target t) -> integer(v.value(), t),
				(v, t) -> Enchantable.enchantable(ArgumentValidation.getInt32(field(v, "value"), t)));
		value("villager_food", VillagerFood.class, (VillagerFood v, Target t) -> integer(v.nutrition(), t),
				(v, t) -> VillagerFood.villagerFood(ArgumentValidation.getInt32(field(v, "nutrition"), t)));
		value("ominous_bottle_amplifier", OminousBottleAmplifier.class,
				(OminousBottleAmplifier v, Target t) -> integer(v.amplifier(), t),
				(v, t) -> OminousBottleAmplifier.amplifier(ArgumentValidation.getInt32(v, t)));
		floatValue("minimum_attack_charge");
		floatValue("potion_duration_scale");
		value("dyed_color", DyedItemColor.class, (DyedItemColor v, Target t) -> ComponentValues.color(v.color(), t),
				(v, t) -> DyedItemColor.dyedItemColor(ComponentValues.toColor(v, "dyed_color", t)));
		value("weapon", Weapon.class,
				(Weapon v, Target t) -> {
					CArray ret = CArray.GetAssociativeArray(t);
					ret.set("item_damage_per_attack", integer(v.itemDamagePerAttack(), t), t);
					ret.set("disable_blocking_for_seconds", num(v.disableBlockingForSeconds(), t), t);
					return ret;
				},
				(v, t) -> {
					CArray a = map(v, "weapon", t);
					Weapon.Builder b = Weapon.weapon();
					if(has(a, "item_damage_per_attack")) {
						b.itemDamagePerAttack(getInt(a, "item_damage_per_attack", 1, t));
					}
					if(has(a, "disable_blocking_for_seconds")) {
						b.disableBlockingForSeconds(getFloat(a, "disable_blocking_for_seconds", 0f, t));
					}
					return b.build();
				});
		value("attack_range", AttackRange.class, ItemComponents::readAttackRange, ItemComponents::writeAttackRange);
		value("piercing_weapon", PiercingWeapon.class, ItemComponents::readPiercing, ItemComponents::writePiercing);
		value("kinetic_weapon", KineticWeapon.class, ItemComponents::readKinetic, ItemComponents::writeKinetic);
		value("attack_animation", SwingAnimation.class, ItemComponents::readSwing,
				(v, t) -> writeSwing(v, "attack_animation", t));
		value("interact_animation", SwingAnimation.class, ItemComponents::readSwing,
				(v, t) -> writeSwing(v, "interact_animation", t));
		value("use_effects", UseEffects.class,
				(UseEffects v, Target t) -> {
					CArray ret = CArray.GetAssociativeArray(t);
					ret.set("can_sprint", bool(v.canSprint()), t);
					ret.set("interact_vibrations", bool(v.interactVibrations()), t);
					ret.set("speed_multiplier", num(v.speedMultiplier(), t), t);
					return ret;
				},
				(v, t) -> {
					CArray a = map(v, "use_effects", t);
					UseEffects.Builder b = UseEffects.useEffects();
					if(has(a, "can_sprint")) {
						b.canSprint(getBool(a, "can_sprint", false, t));
					}
					if(has(a, "interact_vibrations")) {
						b.interactVibrations(getBool(a, "interact_vibrations", true, t));
					}
					if(has(a, "speed_multiplier")) {
						b.speedMultiplier(getFloat(a, "speed_multiplier", 0.2f, t));
					}
					return b.build();
				});
		value("use_cooldown", UseCooldown.class,
				(UseCooldown v, Target t) -> {
					CArray ret = CArray.GetAssociativeArray(t);
					ret.set("seconds", num(v.seconds(), t), t);
					ret.set("cooldown_group", key(v.cooldownGroup(), t), t);
					return ret;
				},
				(v, t) -> {
					CArray a = map(v, "use_cooldown", t);
					UseCooldown.Builder b = UseCooldown.useCooldown(ArgumentValidation.getDouble32(
							get(a, "seconds", "use_cooldown", t), t));
					if(has(a, "cooldown_group")) {
						b.cooldownGroup(ComponentValues.toKey(a.get("cooldown_group", t), "use_cooldown", t));
					}
					return b.build();
				});
		value("map_id", MapId.class, (MapId v, Target t) -> integer(v.id(), t),
				(v, t) -> MapId.mapId(ArgumentValidation.getInt32(v, t)));
		enumValue("map_post_processing", MapPostProcessing.class);
		value("map_decorations", MapDecorations.class, ItemComponents::readMapDecorations,
				ItemComponents::writeMapDecorations);
		value("mob_visibility", MobVisibility.class,
				(MobVisibility v, Target t) -> {
					CArray ret = CArray.GetAssociativeArray(t);
					ret.set("targeting_entity_types", keySet(v.targetingEntityTypes(), t), t);
					ret.set("visibility", num(v.visibility(), t), t);
					return ret;
				},
				(v, t) -> {
					CArray a = map(v, "mob_visibility", t);
					return MobVisibility.mobVisibility(toKeySet(RegistryKey.ENTITY_TYPE,
							get(a, "targeting_entity_types", "mob_visibility", t), "mob_visibility", t),
							getFloat(a, "visibility", 1f, t));
				});

		// (4) the two with their own shape
		value("custom_model_data", CustomModelData.class, ItemComponents::readCustomModelData,
				ItemComponents::writeCustomModelData);
		value("tooltip_display", TooltipDisplay.class, ItemComponents::readTooltipDisplay,
				ItemComponents::writeTooltipDisplay);
	}

	// ---- table access ----

	public static Collection<ItemComponentCodec<?>> codecs() {
		return Collections.unmodifiableCollection(CODECS.values());
	}

	public static ItemComponentCodec<?> codec(String name) {
		return CODECS.get(name);
	}

	/**
	 * The vanilla components the item sets or removes compared to its item type, by vanilla name. A removed
	 * component reads as null. Components the item type has by default are not included.
	 */
	public static CArray read(ItemStack is, Target t) {
		CArray ret = CArray.GetAssociativeArray(t);
		if(is == null || is.isEmpty()) {
			return ret;
		}
		for(ItemComponentCodec<?> codec : CODECS.values()) {
			try {
				if(codec.isOverridden(is)) {
					ret.set(codec.getName(), codec.read(is, t), t);
				}
			} catch (RuntimeException ex) {
				// a value this table cannot represent must not break reading the rest of the item
			}
		}
		return ret;
	}

	/**
	 * Applies the vanilla component keys found in a meta array, after the other meta keys were applied. Keys that are
	 * not vanilla components are ignored (they are CommandHelper keys).
	 */
	public static void write(ItemStack is, CArray meta, Target t) {
		if(is == null || is.isEmpty() || meta == null || !meta.isAssociative()) {
			return;
		}
		for(ItemComponentCodec<?> codec : CODECS.values()) {
			String name = codec.getName();
			if(meta.containsKey(name)) {
				codec.write(is, meta.get(name, t), t);
			}
		}
	}

	/**
	 * A component with a single field takes the bare value, or an array with that field.
	 */
	private static Mixed field(Mixed v, String field) {
		if(v instanceof CArray a && a.isAssociative() && a.containsKey(field)) {
			return a.get(field, Target.UNKNOWN);
		}
		return v;
	}

	// ---- (2) ----

	private static Mixed readTool(Tool v, Target t) {
		CArray ret = CArray.GetAssociativeArray(t);
		ret.set("default_mining_speed", num(v.defaultMiningSpeed(), t), t);
		ret.set("damage_per_block", integer(v.damagePerBlock(), t), t);
		ret.set("can_destroy_blocks_in_creative", bool(v.canDestroyBlocksInCreative()), t);
		CArray rules = new CArray(t);
		for(Tool.Rule r : v.rules()) {
			CArray rule = CArray.GetAssociativeArray(t);
			rule.set("blocks", keySet(r.blocks(), t), t);
			rule.set("speed", r.speed() == null ? CNull.NULL : num(r.speed(), t), t);
			Boolean drops = r.correctForDrops() == null ? null : r.correctForDrops().toBoolean();
			rule.set("correct_for_drops", drops == null ? CNull.NULL : bool(drops), t);
			rules.push(rule, t);
		}
		ret.set("rules", rules, t);
		return ret;
	}

	private static Tool writeTool(Mixed v, Target t) {
		CArray a = map(v, "tool", t);
		Tool.Builder b = Tool.tool();
		if(has(a, "default_mining_speed")) {
			b.defaultMiningSpeed(getFloat(a, "default_mining_speed", 1f, t));
		}
		if(has(a, "damage_per_block")) {
			b.damagePerBlock(getInt(a, "damage_per_block", 1, t));
		}
		if(has(a, "can_destroy_blocks_in_creative")) {
			b.canDestroyBlocksInCreative(getBool(a, "can_destroy_blocks_in_creative", true, t));
		}
		if(has(a, "rules")) {
			for(Mixed m : list(a.get("rules", t), "tool.rules", t)) {
				CArray r = map(m, "tool.rules", t);
				Float speed = has(r, "speed") ? getFloat(r, "speed", 1f, t) : null;
				TriState drops = has(r, "correct_for_drops")
						? TriState.byBoolean(getBool(r, "correct_for_drops", false, t)) : TriState.NOT_SET;
				b.addRule(Tool.rule(toKeySet(RegistryKey.BLOCK, get(r, "blocks", "tool.rules", t), "tool.rules", t),
						speed, drops));
			}
		}
		return b.build();
	}

	private static Mixed readPredicate(ItemAdventurePredicate v, Target t) {
		CArray ret = new CArray(t);
		for(BlockPredicate p : v.predicates()) {
			CArray a = CArray.GetAssociativeArray(t);
			a.set("blocks", keySet(p.blocks(), t), t);
			ret.push(a, t);
		}
		return ret;
	}

	/**
	 * A list of block predicates {@code [{blocks: '#minecraft:logs'}]}. A single predicate array or a bare blocks
	 * value (tag, key, or array of keys) is also taken.
	 */
	private static ItemAdventurePredicate writePredicate(Mixed v, String what, Target t) {
		List<Mixed> entries = new ArrayList<>();
		if(v instanceof CArray a && !a.isAssociative() && a.size() > 0 && a.get(0, t) instanceof CArray) {
			entries.addAll(a.asList());
		} else {
			entries.add(v);
		}
		List<BlockPredicate> predicates = new ArrayList<>();
		for(Mixed e : entries) {
			BlockPredicate.Builder b = BlockPredicate.predicate();
			if(e instanceof CArray a && a.isAssociative()) {
				if(has(a, "blocks")) {
					b.blocks(toKeySet(RegistryKey.BLOCK, a.get("blocks", t), what, t));
				}
			} else {
				b.blocks(toKeySet(RegistryKey.BLOCK, e, what, t));
			}
			predicates.add(b.build());
		}
		return ItemAdventurePredicate.itemAdventurePredicate(predicates);
	}

	private static Mixed readConsumable(Consumable v, Target t) {
		CArray ret = CArray.GetAssociativeArray(t);
		ret.set("consume_seconds", num(v.consumeSeconds(), t), t);
		ret.set("animation", new CString(v.animation().name(), t), t);
		ret.set("sound", ComponentValues.sound(v.sound(), t), t);
		ret.set("has_consume_particles", bool(v.hasConsumeParticles()), t);
		ret.set("on_consume_effects", ComponentValues.consumeEffects(v.consumeEffects(), t), t);
		return ret;
	}

	private static Consumable writeConsumable(Mixed v, Target t) {
		CArray a = map(v, "consumable", t);
		Consumable.Builder b = Consumable.consumable();
		if(has(a, "consume_seconds")) {
			b.consumeSeconds(getFloat(a, "consume_seconds", 1.6f, t));
		}
		if(has(a, "animation")) {
			b.animation(ComponentValues.enumValue(ItemUseAnimation.class, a.get("animation", t),
					"consumable.animation", t));
		}
		Sound s = optSound(a, "sound", "consumable", t);
		if(s != null) {
			b.sound(s);
		}
		if(has(a, "has_consume_particles")) {
			b.hasConsumeParticles(getBool(a, "has_consume_particles", true, t));
		}
		if(has(a, "on_consume_effects")) {
			b.effects(ComponentValues.toConsumeEffects(a.get("on_consume_effects", t), "consumable", t));
		}
		return b.build();
	}

	private static Mixed readBlocksAttacks(BlocksAttacks v, Target t) {
		CArray ret = CArray.GetAssociativeArray(t);
		ret.set("block_delay_seconds", num(v.blockDelaySeconds(), t), t);
		ret.set("disable_cooldown_scale", num(v.disableCooldownScale(), t), t);
		CArray reductions = new CArray(t);
		for(DamageReduction r : v.damageReductions()) {
			CArray a = CArray.GetAssociativeArray(t);
			a.set("type", keySet(r.type(), t), t);
			a.set("horizontal_blocking_angle", num(r.horizontalBlockingAngle(), t), t);
			a.set("base", num(r.base(), t), t);
			a.set("factor", num(r.factor(), t), t);
			reductions.push(a, t);
		}
		ret.set("damage_reductions", reductions, t);
		ItemDamageFunction f = v.itemDamage();
		if(f != null) {
			CArray a = CArray.GetAssociativeArray(t);
			a.set("threshold", num(f.threshold(), t), t);
			a.set("base", num(f.base(), t), t);
			a.set("factor", num(f.factor(), t), t);
			ret.set("item_damage", a, t);
		}
		ret.set("bypassed_by", keySet(v.bypassedBy(), t), t);
		ret.set("block_sound", ComponentValues.sound(v.blockSound(), t), t);
		ret.set("disabled_sound", ComponentValues.sound(v.disableSound(), t), t);
		return ret;
	}

	private static BlocksAttacks writeBlocksAttacks(Mixed v, Target t) {
		CArray a = map(v, "blocks_attacks", t);
		BlocksAttacks.Builder b = BlocksAttacks.blocksAttacks();
		if(has(a, "block_delay_seconds")) {
			b.blockDelaySeconds(getFloat(a, "block_delay_seconds", 0f, t));
		}
		if(has(a, "disable_cooldown_scale")) {
			b.disableCooldownScale(getFloat(a, "disable_cooldown_scale", 1f, t));
		}
		if(has(a, "damage_reductions")) {
			List<DamageReduction> reductions = new ArrayList<>();
			for(Mixed m : list(a.get("damage_reductions", t), "blocks_attacks.damage_reductions", t)) {
				CArray r = map(m, "blocks_attacks.damage_reductions", t);
				DamageReduction.Builder rb = DamageReduction.damageReduction();
				if(has(r, "type")) {
					rb.type(toKeySet(RegistryKey.DAMAGE_TYPE, r.get("type", t), "blocks_attacks.damage_reductions", t));
				}
				if(has(r, "horizontal_blocking_angle")) {
					rb.horizontalBlockingAngle(getFloat(r, "horizontal_blocking_angle", 90f, t));
				}
				if(has(r, "base")) {
					rb.base(getFloat(r, "base", 0f, t));
				}
				if(has(r, "factor")) {
					rb.factor(getFloat(r, "factor", 1f, t));
				}
				reductions.add(rb.build());
			}
			b.damageReductions(reductions);
		}
		if(has(a, "item_damage")) {
			CArray f = map(a.get("item_damage", t), "blocks_attacks.item_damage", t);
			ItemDamageFunction.Builder fb = ItemDamageFunction.itemDamageFunction();
			if(has(f, "threshold")) {
				fb.threshold(getFloat(f, "threshold", 0f, t));
			}
			if(has(f, "base")) {
				fb.base(getFloat(f, "base", 0f, t));
			}
			if(has(f, "factor")) {
				fb.factor(getFloat(f, "factor", 1f, t));
			}
			b.itemDamage(fb.build());
		}
		if(has(a, "bypassed_by")) {
			b.bypassedBy(toKeySet(RegistryKey.DAMAGE_TYPE, a.get("bypassed_by", t), "blocks_attacks.bypassed_by", t));
		}
		Sound s = optSound(a, "block_sound", "blocks_attacks", t);
		if(s != null) {
			b.blockSound(s);
		}
		s = optSound(a, "disabled_sound", "blocks_attacks", t);
		if(s != null) {
			b.disableSound(s);
		}
		return b.build();
	}

	private static Mixed readEnchantments(ItemEnchantments v, Target t) {
		CArray ret = CArray.GetAssociativeArray(t);
		for(Map.Entry<Enchantment, Integer> e : v.enchantments().entrySet()) {
			ret.set(e.getKey().getKey().asString(), new CInt(e.getValue(), t), t);
		}
		return ret;
	}

	private static ItemEnchantments writeEnchantments(Mixed v, String what, Target t) {
		CArray a = map(v, what, t);
		ItemEnchantments.Builder b = ItemEnchantments.itemEnchantments();
		for(String k : a.stringKeySet()) {
			Enchantment e = ComponentValues.registryValue(RegistryKey.ENCHANTMENT, new CString(k, t),
					what + " enchantment", t);
			b.add(e, ArgumentValidation.getInt32(a.get(k, t), t));
		}
		return b.build();
	}

	private static Mixed readBannerPatterns(BannerPatternLayers v, Target t) {
		CArray ret = new CArray(t);
		for(Pattern p : v.patterns()) {
			CArray a = CArray.GetAssociativeArray(t);
			a.set("pattern", key(p.getPattern(), t), t);
			a.set("color", new CString(p.getColor().name(), t), t);
			ret.push(a, t);
		}
		return ret;
	}

	private static BannerPatternLayers writeBannerPatterns(Mixed v, Target t) {
		List<Pattern> patterns = new ArrayList<>();
		for(Mixed m : list(v, "banner_patterns", t)) {
			CArray a = map(m, "banner_patterns", t);
			PatternType type = ComponentValues.registryValue(RegistryKey.BANNER_PATTERN,
					get(a, "pattern", "banner_patterns", t), "banner_patterns.pattern", t);
			DyeColor color = ComponentValues.enumValue(DyeColor.class, get(a, "color", "banner_patterns", t),
					"banner_patterns.color", t);
			patterns.add(new Pattern(color, type));
		}
		return BannerPatternLayers.bannerPatternLayers(patterns);
	}

	// ---- (3) ----

	private static Mixed readAttackRange(AttackRange v, Target t) {
		CArray ret = CArray.GetAssociativeArray(t);
		ret.set("min_reach", num(v.minReach(), t), t);
		ret.set("max_reach", num(v.maxReach(), t), t);
		ret.set("min_creative_reach", num(v.minCreativeReach(), t), t);
		ret.set("max_creative_reach", num(v.maxCreativeReach(), t), t);
		ret.set("hitbox_margin", num(v.hitboxMargin(), t), t);
		ret.set("mob_factor", num(v.mobFactor(), t), t);
		return ret;
	}

	private static AttackRange writeAttackRange(Mixed v, Target t) {
		CArray a = map(v, "attack_range", t);
		AttackRange.Builder b = AttackRange.attackRange();
		if(has(a, "min_reach")) {
			b.minReach(getFloat(a, "min_reach", 0f, t));
		}
		if(has(a, "max_reach")) {
			b.maxReach(getFloat(a, "max_reach", 3f, t));
		}
		if(has(a, "min_creative_reach")) {
			b.minCreativeReach(getFloat(a, "min_creative_reach", 0f, t));
		}
		if(has(a, "max_creative_reach")) {
			b.maxCreativeReach(getFloat(a, "max_creative_reach", 5f, t));
		}
		if(has(a, "hitbox_margin")) {
			b.hitboxMargin(getFloat(a, "hitbox_margin", 0.3f, t));
		}
		if(has(a, "mob_factor")) {
			b.mobFactor(getFloat(a, "mob_factor", 1f, t));
		}
		return b.build();
	}

	private static Mixed readPiercing(PiercingWeapon v, Target t) {
		CArray ret = CArray.GetAssociativeArray(t);
		ret.set("deals_knockback", bool(v.dealsKnockback()), t);
		ret.set("dismounts", bool(v.dismounts()), t);
		ret.set("sound", ComponentValues.sound(v.sound(), t), t);
		ret.set("hit_sound", ComponentValues.sound(v.hitSound(), t), t);
		return ret;
	}

	private static PiercingWeapon writePiercing(Mixed v, Target t) {
		CArray a = map(v, "piercing_weapon", t);
		PiercingWeapon.Builder b = PiercingWeapon.piercingWeapon();
		if(has(a, "deals_knockback")) {
			b.dealsKnockback(getBool(a, "deals_knockback", true, t));
		}
		if(has(a, "dismounts")) {
			b.dismounts(getBool(a, "dismounts", false, t));
		}
		Sound s = optSound(a, "sound", "piercing_weapon", t);
		if(s != null) {
			b.sound(s);
		}
		s = optSound(a, "hit_sound", "piercing_weapon", t);
		if(s != null) {
			b.hitSound(s);
		}
		return b.build();
	}

	private static Mixed readCondition(KineticWeapon.Condition c, Target t) {
		if(c == null) {
			return CNull.NULL;
		}
		CArray ret = CArray.GetAssociativeArray(t);
		ret.set("max_duration_ticks", integer(c.maxDurationTicks(), t), t);
		ret.set("min_speed", num(c.minSpeed(), t), t);
		ret.set("min_relative_speed", num(c.minRelativeSpeed(), t), t);
		return ret;
	}

	private static KineticWeapon.Condition writeCondition(Mixed v, String what, Target t) {
		CArray a = map(v, what, t);
		return KineticWeapon.condition(getInt(a, "max_duration_ticks", 0, t), getFloat(a, "min_speed", 0f, t),
				getFloat(a, "min_relative_speed", 0f, t));
	}

	private static Mixed readKinetic(KineticWeapon v, Target t) {
		CArray ret = CArray.GetAssociativeArray(t);
		ret.set("contact_cooldown_ticks", integer(v.contactCooldownTicks(), t), t);
		ret.set("delay_ticks", integer(v.delayTicks(), t), t);
		ret.set("dismount_conditions", readCondition(v.dismountConditions(), t), t);
		ret.set("knockback_conditions", readCondition(v.knockbackConditions(), t), t);
		ret.set("damage_conditions", readCondition(v.damageConditions(), t), t);
		ret.set("forward_movement", num(v.forwardMovement(), t), t);
		ret.set("damage_multiplier", num(v.damageMultiplier(), t), t);
		ret.set("sound", ComponentValues.sound(v.sound(), t), t);
		ret.set("hit_sound", ComponentValues.sound(v.hitSound(), t), t);
		return ret;
	}

	private static KineticWeapon writeKinetic(Mixed v, Target t) {
		CArray a = map(v, "kinetic_weapon", t);
		KineticWeapon.Builder b = KineticWeapon.kineticWeapon();
		if(has(a, "contact_cooldown_ticks")) {
			b.contactCooldownTicks(getInt(a, "contact_cooldown_ticks", 10, t));
		}
		if(has(a, "delay_ticks")) {
			b.delayTicks(getInt(a, "delay_ticks", 0, t));
		}
		if(has(a, "dismount_conditions")) {
			b.dismountConditions(writeCondition(a.get("dismount_conditions", t), "kinetic_weapon", t));
		}
		if(has(a, "knockback_conditions")) {
			b.knockbackConditions(writeCondition(a.get("knockback_conditions", t), "kinetic_weapon", t));
		}
		if(has(a, "damage_conditions")) {
			b.damageConditions(writeCondition(a.get("damage_conditions", t), "kinetic_weapon", t));
		}
		if(has(a, "forward_movement")) {
			b.forwardMovement(getFloat(a, "forward_movement", 0f, t));
		}
		if(has(a, "damage_multiplier")) {
			b.damageMultiplier(getFloat(a, "damage_multiplier", 1f, t));
		}
		Sound s = optSound(a, "sound", "kinetic_weapon", t);
		if(s != null) {
			b.sound(s);
		}
		s = optSound(a, "hit_sound", "kinetic_weapon", t);
		if(s != null) {
			b.hitSound(s);
		}
		return b.build();
	}

	private static Mixed readSwing(SwingAnimation v, Target t) {
		CArray ret = CArray.GetAssociativeArray(t);
		ret.set("type", new CString(v.type().name(), t), t);
		ret.set("duration", integer(v.duration(), t), t);
		return ret;
	}

	private static SwingAnimation writeSwing(Mixed v, String what, Target t) {
		CArray a = map(v, what, t);
		SwingAnimation.Builder b = SwingAnimation.swingAnimation();
		if(has(a, "type")) {
			b.type(ComponentValues.enumValue(SwingAnimation.Animation.class, a.get("type", t), what + ".type", t));
		}
		if(has(a, "duration")) {
			b.duration(getInt(a, "duration", 6, t));
		}
		return b.build();
	}

	private static Mixed readMapDecorations(MapDecorations v, Target t) {
		CArray ret = CArray.GetAssociativeArray(t);
		for(Map.Entry<String, MapDecorations.DecorationEntry> e : v.decorations().entrySet()) {
			MapDecorations.DecorationEntry d = e.getValue();
			CArray a = CArray.GetAssociativeArray(t);
			a.set("type", ComponentValues.fixedKey(d.type(), t), t);
			a.set("x", num(d.x(), t), t);
			a.set("z", num(d.z(), t), t);
			a.set("rotation", num(d.rotation(), t), t);
			ret.set(e.getKey(), a, t);
		}
		return ret;
	}

	private static MapDecorations writeMapDecorations(Mixed v, Target t) {
		CArray a = map(v, "map_decorations", t);
		MapDecorations.Builder b = MapDecorations.mapDecorations();
		for(String id : a.stringKeySet()) {
			CArray d = map(a.get(id, t), "map_decorations", t);
			MapCursor.Type type = ComponentValues.registryValue(RegistryKey.MAP_DECORATION_TYPE,
					get(d, "type", "map_decorations", t), "map_decorations.type", t);
			b.put(id, MapDecorations.decorationEntry(type,
					has(d, "x") ? ArgumentValidation.getDouble(d.get("x", t), t) : 0,
					has(d, "z") ? ArgumentValidation.getDouble(d.get("z", t), t) : 0,
					getFloat(d, "rotation", 0f, t)));
		}
		return b.build();
	}

	static Mixed readRarity(ItemRarity v, Target t) {
		return new CString(v.name().toLowerCase(Locale.ROOT), t);
	}

	private static Mixed readTrim(ItemArmorTrim v, Target t) {
		ArmorTrim trim = v.armorTrim();
		CArray ret = CArray.GetAssociativeArray(t);
		ret.set("material", key(trim.getMaterial(), t), t);
		ret.set("pattern", key(trim.getPattern(), t), t);
		return ret;
	}

	/**
	 * {material, pattern} as keys ({@code minecraft:iron}, {@code coast}) or old uppercase names ({@code IRON}).
	 */
	private static ItemArmorTrim writeTrim(Mixed v, Target t) {
		CArray a = map(v, "trim", t);
		TrimMaterial material = ComponentValues.registryValue(RegistryKey.TRIM_MATERIAL,
				get(a, "material", "trim", t), "trim.material", t);
		TrimPattern pattern = ComponentValues.registryValue(RegistryKey.TRIM_PATTERN,
				get(a, "pattern", "trim", t), "trim.pattern", t);
		return ItemArmorTrim.itemArmorTrim(new ArmorTrim(material, pattern)).build();
	}

	private static Mixed readFood(FoodProperties v, Target t) {
		CArray ret = CArray.GetAssociativeArray(t);
		ret.set("nutrition", integer(v.nutrition(), t), t);
		ret.set("saturation", num(v.saturation(), t), t);
		ret.set("can_always_eat", bool(v.canAlwaysEat()), t);
		return ret;
	}

	/**
	 * {nutrition, saturation, can_always_eat}. The old field name {@code always} is taken too.
	 */
	private static FoodProperties writeFood(Mixed v, Target t) {
		CArray a = map(v, "food", t);
		FoodProperties.Builder b = FoodProperties.food();
		if(has(a, "nutrition")) {
			b.nutrition(getInt(a, "nutrition", 0, t));
		}
		if(has(a, "saturation")) {
			b.saturation(getFloat(a, "saturation", 0f, t));
		}
		String f = pick(a, "can_always_eat", "always");
		if(f != null) {
			b.canAlwaysEat(getBool(a, f, false, t));
		}
		return b.build();
	}

	/**
	 * The vanilla name of an equipment slot: mainhand, offhand, head, chest, legs, feet, body or saddle.
	 */
	static String slotName(EquipmentSlot slot) {
		switch(slot) {
			case HAND:
				return "mainhand";
			case OFF_HAND:
				return "offhand";
			default:
				return slot.name().toLowerCase(Locale.ROOT);
		}
	}

	/**
	 * An equipment slot by its vanilla name, its Bukkit name or its old CommandHelper name (WEAPON, OFF_HAND, BOOTS,
	 * LEGGINGS, CHESTPLATE, HELMET, BODY, SADDLE), in any case.
	 *
	 * @return The slot, or null if there is none with that name
	 */
	static EquipmentSlot equipmentSlot(String name) {
		switch(name.trim().toLowerCase(Locale.ROOT)) {
			case "mainhand":
			case "hand":
			case "weapon":
				return EquipmentSlot.HAND;
			case "offhand":
			case "off_hand":
				return EquipmentSlot.OFF_HAND;
			case "head":
			case "helmet":
				return EquipmentSlot.HEAD;
			case "chest":
			case "chestplate":
				return EquipmentSlot.CHEST;
			case "legs":
			case "leggings":
				return EquipmentSlot.LEGS;
			case "feet":
			case "boots":
				return EquipmentSlot.FEET;
			case "body":
				return EquipmentSlot.BODY;
			case "saddle":
				return EquipmentSlot.SADDLE;
			default:
				return null;
		}
	}

	private static Mixed readEquippable(Equippable v, Target t) {
		CArray ret = CArray.GetAssociativeArray(t);
		ret.set("slot", new CString(slotName(v.slot()), t), t);
		ret.set("equip_sound", ComponentValues.sound(v.equipSound(), t), t);
		ret.set("asset_id", key(v.assetId(), t), t);
		ret.set("camera_overlay", key(v.cameraOverlay(), t), t);
		ret.set("allowed_entities", keySet(v.allowedEntities(), t), t);
		ret.set("dispensable", bool(v.dispensable()), t);
		ret.set("swappable", bool(v.swappable()), t);
		ret.set("damage_on_hurt", bool(v.damageOnHurt()), t);
		ret.set("equip_on_interact", bool(v.equipOnInteract()), t);
		ret.set("can_be_sheared", bool(v.canBeSheared()), t);
		ret.set("shearing_sound", ComponentValues.sound(v.shearSound(), t), t);
		return ret;
	}

	/**
	 * The vanilla fields, with a slot. The old field names (sound, asset, overlay, entities, damageable,
	 * interactable) and old slot names are taken too. Fields left out keep the Paper builder default.
	 */
	private static Equippable writeEquippable(Mixed v, Target t) {
		CArray a = map(v, "equippable", t);
		Mixed slotValue = get(a, "slot", "equippable", t);
		EquipmentSlot slot = equipmentSlot(slotValue.val());
		if(slot == null) {
			throw new CREFormatException("Unknown equippable.slot: " + slotValue.val(), t);
		}
		Equippable.Builder b = Equippable.equippable(slot);
		String f = pick(a, "equip_sound", "sound");
		if(f != null) {
			b.equipSound(toSound(a.get(f, t), "equippable." + f, t));
		}
		f = pick(a, "asset_id", "asset");
		if(f != null) {
			b.assetId(ComponentValues.toKey(a.get(f, t), "equippable." + f, t));
		}
		f = pick(a, "camera_overlay", "overlay");
		if(f != null) {
			b.cameraOverlay(ComponentValues.toKey(a.get(f, t), "equippable." + f, t));
		}
		f = pick(a, "allowed_entities", "entities");
		if(f != null) {
			b.allowedEntities(toKeySet(RegistryKey.ENTITY_TYPE, a.get(f, t), "equippable." + f, t));
		}
		if(has(a, "dispensable")) {
			b.dispensable(getBool(a, "dispensable", true, t));
		}
		if(has(a, "swappable")) {
			b.swappable(getBool(a, "swappable", true, t));
		}
		f = pick(a, "damage_on_hurt", "damageable");
		if(f != null) {
			b.damageOnHurt(getBool(a, f, true, t));
		}
		f = pick(a, "equip_on_interact", "interactable");
		if(f != null) {
			b.equipOnInteract(getBool(a, f, false, t));
		}
		if(has(a, "can_be_sheared")) {
			b.canBeSheared(getBool(a, "can_be_sheared", false, t));
		}
		Sound s = optSound(a, "shearing_sound", "equippable", t);
		if(s != null) {
			b.shearSound(s);
		}
		return b.build();
	}

	private static Mixed readContainerLoot(SeededContainerLoot v, Target t) {
		CArray ret = CArray.GetAssociativeArray(t);
		ret.set("loot_table", key(v.lootTable(), t), t);
		ret.set("seed", integer(v.seed(), t), t);
		return ret;
	}

	/**
	 * {loot_table: key, seed: int}, or a bare loot table key (seed 0).
	 */
	private static SeededContainerLoot writeContainerLoot(Mixed v, Target t) {
		if(!(v instanceof CArray)) {
			return SeededContainerLoot.seededContainerLoot(ComponentValues.toKey(v, "container_loot", t), 0L);
		}
		CArray a = map(v, "container_loot", t);
		Key table = ComponentValues.toKey(get(a, "loot_table", "container_loot", t), "container_loot.loot_table", t);
		long seed = has(a, "seed") ? ArgumentValidation.getInt(a.get("seed", t), t) : 0L;
		return SeededContainerLoot.seededContainerLoot(table, seed);
	}

	private static Mixed readSulfurCubeContent(SulfurCubeContent v, Target t) {
		CArray ret = CArray.GetAssociativeArray(t);
		ItemStack item = v.absorbedItem();
		ret.set("item", item == null || item.isEmpty() ? CNull.NULL
				: ObjectGenerator.GetGenerator().item(new BukkitMCItemStack(item), t), t);
		return ret;
	}

	/**
	 * {item: item array}, or a bare item array.
	 */
	private static SulfurCubeContent writeSulfurCubeContent(Mixed v, Target t) {
		Mixed m = field(v, "item");
		ItemStack item = null;
		if(!(m instanceof CNull)) {
			MCItemStack is = ObjectGenerator.GetGenerator().item(m, t);
			item = is == null ? null : (ItemStack) is.getHandle();
		}
		return SulfurCubeContent.sulfurCubeContent(item == null ? ItemStack.empty() : item);
	}

	// ---- (4) ----

	private static Mixed readCustomModelData(CustomModelData v, Target t) {
		CArray ret = CArray.GetAssociativeArray(t);
		CArray floats = new CArray(t);
		for(Float f : v.floats()) {
			floats.push(num(f, t), t);
		}
		CArray flags = new CArray(t);
		for(Boolean f : v.flags()) {
			flags.push(bool(f), t);
		}
		CArray strings = new CArray(t);
		for(String s : v.strings()) {
			strings.push(new CString(s, t), t);
		}
		CArray colors = new CArray(t);
		for(Color c : v.colors()) {
			colors.push(ComponentValues.color(c, t), t);
		}
		ret.set("floats", floats, t);
		ret.set("flags", flags, t);
		ret.set("strings", strings, t);
		ret.set("colors", colors, t);
		return ret;
	}

	private static CustomModelData writeCustomModelData(Mixed v, Target t) {
		CArray a = map(v, "custom_model_data", t);
		CustomModelData.Builder b = CustomModelData.customModelData();
		if(has(a, "floats")) {
			for(Mixed m : list(a.get("floats", t), "custom_model_data.floats", t)) {
				b.addFloat(ArgumentValidation.getDouble32(m, t));
			}
		}
		if(has(a, "flags")) {
			for(Mixed m : list(a.get("flags", t), "custom_model_data.flags", t)) {
				b.addFlag(ArgumentValidation.getBooleanObject(m, t));
			}
		}
		if(has(a, "strings")) {
			for(Mixed m : list(a.get("strings", t), "custom_model_data.strings", t)) {
				b.addString(m.val());
			}
		}
		if(has(a, "colors")) {
			for(Mixed m : list(a.get("colors", t), "custom_model_data.colors", t)) {
				b.addColor(ComponentValues.toColor(m, "custom_model_data.colors", t));
			}
		}
		return b.build();
	}

	private static Mixed readTooltipDisplay(TooltipDisplay v, Target t) {
		CArray ret = CArray.GetAssociativeArray(t);
		ret.set("hide_tooltip", bool(v.hideTooltip()), t);
		CArray hidden = new CArray(t);
		List<String> names = new ArrayList<>();
		for(DataComponentType type : v.hiddenComponents()) {
			names.add(type.getKey().asString());
		}
		Collections.sort(names);
		for(String n : names) {
			hidden.push(new CString(n, t), t);
		}
		ret.set("hidden_components", hidden, t);
		return ret;
	}

	private static TooltipDisplay writeTooltipDisplay(Mixed v, Target t) {
		CArray a = map(v, "tooltip_display", t);
		TooltipDisplay.Builder b = TooltipDisplay.tooltipDisplay();
		if(has(a, "hide_tooltip")) {
			b.hideTooltip(getBool(a, "hide_tooltip", false, t));
		}
		if(has(a, "hidden_components")) {
			Set<DataComponentType> hidden = new HashSet<>();
			for(Mixed m : list(a.get("hidden_components", t), "tooltip_display.hidden_components", t)) {
				hidden.add(ComponentValues.registryValue(RegistryKey.DATA_COMPONENT_TYPE, m,
						"tooltip_display.hidden_components", t));
			}
			b.hiddenComponents(hidden);
		}
		return b.build();
	}
}
