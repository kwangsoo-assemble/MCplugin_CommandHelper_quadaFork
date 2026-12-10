package com.laytonsmith.abstraction.enums;

import com.laytonsmith.PureUtilities.ClassLoading.DynamicEnum;
import com.laytonsmith.abstraction.MCEntity;
import com.laytonsmith.annotations.MDynamicEnum;
import com.laytonsmith.core.MSLog;
import com.laytonsmith.core.MSLog.Tags;
import com.laytonsmith.core.constructs.Target;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@MDynamicEnum("com.commandhelper.EntityType")
public abstract class MCEntityType<Concrete> extends DynamicEnum<MCEntityType.MCVanillaEntityType, Concrete> {

	protected static final Map<String, MCEntityType> MAP = new HashMap<>();
	protected static final Map<MCVanillaEntityType, MCEntityType> VANILLA_MAP = new HashMap<>();

	protected Class<? extends MCEntity> wrapperClass;

	public MCEntityType(MCVanillaEntityType abstractedType, Concrete concreteType) {
		super(abstractedType, concreteType);
	}

	/**
	 * Utility method for spawn_entity
	 *
	 * @return whether the implemented api can spawn this entity
	 */
	public abstract boolean isSpawnable();

	public abstract boolean isProjectile();

	@Override
	public MCVanillaEntityType getAbstracted() {
		return super.getAbstracted();
	}

	public Class<? extends MCEntity> getWrapperClass() {
		return wrapperClass;
	}

	/**
	 * Old CommandHelper entity type names whose spelling differs from the vanilla name. They are still accepted when
	 * a script gives an entity type, but entity types are always returned with the vanilla name.
	 */
	private static final Map<String, String> LEGACY_NAMES = Map.ofEntries(
			Map.entry("DROPPED_ITEM", "ITEM"),
			Map.entry("ENDER_CRYSTAL", "END_CRYSTAL"),
			Map.entry("ENDER_EYE", "EYE_OF_ENDER"),
			Map.entry("ENDER_SIGNAL", "EYE_OF_ENDER"),
			Map.entry("FIREWORK", "FIREWORK_ROCKET"),
			Map.entry("FISHING_HOOK", "FISHING_BOBBER"),
			Map.entry("LEASH_HITCH", "LEASH_KNOT"),
			Map.entry("LIGHTNING", "LIGHTNING_BOLT"),
			Map.entry("MINECART_CHEST", "CHEST_MINECART"),
			Map.entry("MINECART_COMMAND", "COMMAND_BLOCK_MINECART"),
			Map.entry("MINECART_FURNACE", "FURNACE_MINECART"),
			Map.entry("MINECART_HOPPER", "HOPPER_MINECART"),
			Map.entry("MINECART_MOB_SPAWNER", "SPAWNER_MINECART"),
			Map.entry("MINECART_TNT", "TNT_MINECART"),
			Map.entry("MUSHROOM_COW", "MOOSHROOM"),
			Map.entry("PRIMED_TNT", "TNT"),
			Map.entry("SNOWMAN", "SNOW_GOLEM"),
			Map.entry("THROWN_EXP_BOTTLE", "EXPERIENCE_BOTTLE"));

	/**
	 * @return The old CommandHelper names (key) and the vanilla names that replaced them (value)
	 */
	public static Map<String, String> legacyNames() {
		return LEGACY_NAMES;
	}

	/**
	 * Turns a script value into an entity type name: {@code snow_golem}, {@code minecraft:snow_golem},
	 * {@code SNOW_GOLEM} and the old name {@code SNOWMAN} all become {@code SNOW_GOLEM}.
	 */
	public static String normalizeName(String test) {
		if(test == null) {
			return null;
		}
		String name = test.trim();
		if(name.regionMatches(true, 0, "minecraft:", 0, 10)) {
			name = name.substring(10);
		}
		name = name.toUpperCase(Locale.ROOT);
		return LEGACY_NAMES.getOrDefault(name, name);
	}

	public static MCEntityType valueOf(String test) throws IllegalArgumentException {
		MCEntityType ret = test == null ? null : MAP.get(test);
		if(ret == null && test != null) {
			test = normalizeName(test);
			ret = MAP.get(test);
		}
		if(ret == null) {
			switch(String.valueOf(test)) {
				case "TIPPED_ARROW":
					MSLog.GetLogger().e(MSLog.Tags.GENERAL,
							"TIPPED_ARROW entity type was removed in 1.14. Converted to ARROW.",
							Target.UNKNOWN);
					return MAP.get("ARROW");
				case "LINGERING_POTION":
					MSLog.GetLogger().e(MSLog.Tags.GENERAL,
							"LINGERING_POTION entity type was removed from 1.14 to 1.21.4. Converted to SPLASH_POTION.",
							Target.UNKNOWN);
					return MAP.get("SPLASH_POTION");
				case "PIG_ZOMBIE":
					MSLog.GetLogger().e(MSLog.Tags.GENERAL,
							"PIG_ZOMBIE entity type was renamed in 1.16. Converted to ZOMBIFIED_PIGLIN.",
							Target.UNKNOWN);
					return MAP.get("ZOMBIFIED_PIGLIN");
				case "BOAT":
					MSLog.GetLogger().e(Tags.GENERAL,
							"BOAT entity type was split by wood types in 1.21.3. Converted to OAK_BOAT.",
							Target.UNKNOWN);
					return MAP.get("OAK_BOAT");
				case "CHEST_BOAT":
					MSLog.GetLogger().e(Tags.GENERAL,
							"CHEST_BOAT entity type was split by wood types in 1.21.3. Converted to OAK_CHEST_BOAT.",
							Target.UNKNOWN);
					return MAP.get("OAK_CHEST_BOAT");
			}
			throw new IllegalArgumentException("Unknown entity type: " + test);
		}
		return ret;
	}

	public static MCEntityType valueOfVanillaType(MCVanillaEntityType type) {
		return VANILLA_MAP.get(type);
	}

	/**
	 * @return Names of available entity types
	 */
	public static Set<String> types() {
		if(MAP.isEmpty()) { // docs mode
			Set<String> dummy = new HashSet<>();
			for(final MCVanillaEntityType t : MCVanillaEntityType.values()) {
				if(t.existsIn(MCVersion.CURRENT)) {
					dummy.add(t.name());
				}
			}
			return dummy;
		}
		return MAP.keySet();
	}

	/**
	 * @return Our own EntityType list
	 */
	public static List<MCEntityType> values() {
		if(MAP.isEmpty()) { // docs mode
			ArrayList<MCEntityType> dummy = new ArrayList<>();
			for(final MCVanillaEntityType t : MCVanillaEntityType.values()) {
				if(!t.existsIn(MCVersion.CURRENT)) {
					continue;
				}
				dummy.add(new MCEntityType<>(t, null) {
					@Override
					public String name() {
						return t.name();
					}

					@Override
					public boolean isSpawnable() {
						return t.isSpawnable();
					}

					@Override
					public boolean isProjectile() {
						return false;
					}
				});
			}
			return dummy;
		}
		return new ArrayList<>(MAP.values());
	}

	public enum MCVanillaEntityType {
		ALLAY(true, MCVersion.MC1_19),
		AREA_EFFECT_CLOUD,
		ARMADILLO(true, MCVersion.MC1_20_6),
		ARMOR_STAND,
		ARROW,
		AXOLOTL(true, MCVersion.MC1_17),
		BAT,
		BEE(true, MCVersion.MC1_15),
		BLAZE,
		BLOCK_DISPLAY(true, MCVersion.MC1_19_4),

		// Boat types
		BOAT(true, MCVersion.MC1_0, MCVersion.MC1_21_1),
		CHEST_BOAT(true, MCVersion.MC1_19, MCVersion.MC1_21_1),
		ACACIA_BOAT(true, MCVersion.MC1_21_3),
		ACACIA_CHEST_BOAT(true, MCVersion.MC1_21_3),
		BAMBOO_RAFT(true, MCVersion.MC1_21_3),
		BAMBOO_CHEST_RAFT(true, MCVersion.MC1_21_3),
		BIRCH_BOAT(true, MCVersion.MC1_21_3),
		BIRCH_CHEST_BOAT(true, MCVersion.MC1_21_3),
		CHERRY_BOAT(true, MCVersion.MC1_21_3),
		CHERRY_CHEST_BOAT(true, MCVersion.MC1_21_3),
		DARK_OAK_BOAT(true, MCVersion.MC1_21_3),
		DARK_OAK_CHEST_BOAT(true, MCVersion.MC1_21_3),
		JUNGLE_BOAT(true, MCVersion.MC1_21_3),
		JUNGLE_CHEST_BOAT(true, MCVersion.MC1_21_3),
		MANGROVE_BOAT(true, MCVersion.MC1_21_3),
		MANGROVE_CHEST_BOAT(true, MCVersion.MC1_21_3),
		OAK_BOAT(true, MCVersion.MC1_21_3),
		OAK_CHEST_BOAT(true, MCVersion.MC1_21_3),
		PALE_OAK_BOAT(true, MCVersion.MC1_21_3),
		PALE_OAK_CHEST_BOAT(true, MCVersion.MC1_21_3),
		POPLAR_BOAT(true, MCVersion.MC26_3),
		POPLAR_CHEST_BOAT(true, MCVersion.MC26_3),
		SPRUCE_BOAT(true, MCVersion.MC1_21_3),
		SPRUCE_CHEST_BOAT(true, MCVersion.MC1_21_3),

		BOGGED(true, MCVersion.MC1_20_6),
		BREEZE(true, MCVersion.MC1_20_4),
		BREEZE_WIND_CHARGE(true, MCVersion.MC1_20_6),
		CAMEL(true, MCVersion.MC1_19_3),
		CAMEL_HUSK(true, MCVersion.MC1_21_11),
		CAT(true, MCVersion.MC1_14),
		CAVE_SPIDER,
		CHICKEN,
		COD,
		COPPER_GOLEM(true, MCVersion.MC1_21_9),
		COW,
		CREAKING(true, MCVersion.MC1_21_3),
		CREEPER,
		CUSHION(true, MCVersion.MC26_3),
		DOLPHIN,
		DRAGON_FIREBALL,
		ITEM,
		DROWNED,
		DONKEY,
		EGG,
		ELDER_GUARDIAN,
		ENDERMAN,
		ENDERMITE,
		END_CRYSTAL,
		ENDER_DRAGON,
		EYE_OF_ENDER,
		ENDER_PEARL,
		EVOKER,
		EVOKER_FANGS,
		EXPERIENCE_ORB,
		FALLING_BLOCK,
		FIREBALL,
		FIREWORK_ROCKET,
		FISHING_BOBBER(false),
		FOX(true, MCVersion.MC1_14),
		FROG(true, MCVersion.MC1_19),
		FROSTBITE(true, MCVersion.MC26_4),
		GHAST,
		GIANT,
		GLOW_ITEM_FRAME(true, MCVersion.MC1_17),
		GLOW_SQUID(true, MCVersion.MC1_17),
		GOAT(true, MCVersion.MC1_17),
		GUARDIAN,
		HAPPY_GHAST(true, MCVersion.MC1_21_6),
		HOGLIN(true, MCVersion.MC1_16),
		HORSE,
		HUSK,
		ICE_BALL(true, MCVersion.MC26_4),
		ILLUSIONER,
		INTERACTION(true, MCVersion.MC1_19_4),
		IRON_GOLEM,
		ITEM_DISPLAY(true, MCVersion.MC1_19_4),
		ITEM_FRAME,
		LLAMA,
		LLAMA_SPIT,
		LEASH_KNOT,
		LIGHTNING_BOLT,
		LINGERING_POTION(true, MCVersion.MC1_21_5),
		MAGMA_CUBE,
		MANNEQUIN(true, MCVersion.MC1_21_9),
		MARKER(true, MCVersion.MC1_17),
		MINECART,
		CHEST_MINECART,
		COMMAND_BLOCK_MINECART,
		FURNACE_MINECART,
		HOPPER_MINECART,
		SPAWNER_MINECART,
		TNT_MINECART,
		MULE,
		MOOSHROOM,
		NAUTILUS(true, MCVersion.MC1_21_11),
		OCELOT,
		OMINOUS_ITEM_SPAWNER(true, MCVersion.MC1_20_6),
		PAINTING,
		PANDA(true, MCVersion.MC1_14),
		PARCHED(true, MCVersion.MC1_21_11),
		PARROT,
		PHANTOM,
		PIG,
		PIGLIN(true, MCVersion.MC1_16),
		PIGLIN_BRUTE(true, MCVersion.MC1_16_X),
		PILLAGER(true, MCVersion.MC1_14),
		PLAYER(false),
		POLAR_BEAR,
		TNT,
		PUFFERFISH,
		RABBIT,
		RAVAGER(true, MCVersion.MC1_14),
		SALMON,
		SHEEP,
		SILVERFISH,
		SKELETON,
		SHULKER,
		SHULKER_BULLET,
		SKELETON_HORSE,
		SLIME,
		SMALL_FIREBALL,
		SNIFFER(true, MCVersion.MC1_19_4),
		SNOWBALL,
		SNOW_GOLEM,
		SQUID,
		SPECTRAL_ARROW,
		SPIDER,
		SPLASH_POTION,
		STRAY,
		STRIDER(true, MCVersion.MC1_16),
		SULFUR_CUBE(true, MCVersion.MC26_2),
		TADPOLE(true, MCVersion.MC1_19),
		TEXT_DISPLAY(true, MCVersion.MC1_19_4),
		EXPERIENCE_BOTTLE,
		TRADER_LLAMA(true, MCVersion.MC1_14),
		TRIDENT,
		TROPICAL_FISH,
		TURTLE,
		VEX,
		VILLAGER,
		VINDICATOR,
		WANDERING_TRADER(true, MCVersion.MC1_14),
		WARDEN(true, MCVersion.MC1_19),
		WIND_CHARGE(true, MCVersion.MC1_20_4),
		WITCH,
		WITHER,
		WITHER_SKELETON,
		WITHER_SKULL,
		WOLF,
		ZOGLIN(true, MCVersion.MC1_16),
		ZOMBIE,
		ZOMBIE_HORSE,
		ZOMBIE_NAUTILUS(true, MCVersion.MC1_21_11),
		ZOMBIE_VILLAGER,
		ZOMBIFIED_PIGLIN(true, MCVersion.MC1_16),
		/**
		 * An unknown entity without an Entity Class
		 */
		UNKNOWN(false);

		private final boolean canSpawn;
		private final MCVersion from;
		private final MCVersion to;

		MCVanillaEntityType() {
			this.canSpawn = true;
			this.from = MCVersion.MC1_0;
			this.to = MCVersion.FUTURE;
		}

		/**
		 * @param spawnable true if the entity is spawnable
		 */
		MCVanillaEntityType(boolean spawnable) {
			this.canSpawn = spawnable;
			this.from = MCVersion.MC1_0;
			this.to = MCVersion.FUTURE;
		}

		/**
		 * @param spawnable true if the entity is spawnable
		 * @param added the version this entity was added
		 */
		MCVanillaEntityType(boolean spawnable, MCVersion added) {
			this.canSpawn = spawnable;
			this.from = added;
			this.to = MCVersion.FUTURE;
		}

		/**
		 * @param spawnable true if the entity is spawnable
		 * @param added the version this entity was added
		 * @param removed the version this entity was removed or renamed
		 */
		MCVanillaEntityType(boolean spawnable, MCVersion added, MCVersion removed) {
			this.canSpawn = spawnable;
			this.from = added;
			this.to = removed;
		}

		// This is here only for site-based documentation of some functions
		public boolean isSpawnable() {
			return this.canSpawn;
		}

		public boolean existsIn(MCVersion version) {
			return version.gte(from) && version.lte(to);
		}

		/**
		 * Like {@link #valueOf(String)}, but also accepts lowercase names, a {@code minecraft:} prefix and the old
		 * CommandHelper names ({@code SNOWMAN} for {@code SNOW_GOLEM}).
		 *
		 * @throws IllegalArgumentException if there is no such entity type
		 */
		public static MCVanillaEntityType fromName(String name) throws IllegalArgumentException {
			if(name == null) {
				throw new IllegalArgumentException("Unknown entity type: null");
			}
			return valueOf(normalizeName(name));
		}

		/**
		 * @return The name Bukkit used for this type before 1.20.5, when it still used the old names
		 */
		public String oldBukkitName() {
			if(this == EYE_OF_ENDER) {
				return "ENDER_SIGNAL";
			}
			for(Map.Entry<String, String> e : LEGACY_NAMES.entrySet()) {
				if(e.getValue().equals(name()) && !e.getKey().equals("ENDER_EYE")) {
					return e.getKey();
				}
			}
			return name();
		}
	}
}
