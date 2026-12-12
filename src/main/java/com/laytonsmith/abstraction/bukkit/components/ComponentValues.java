package com.laytonsmith.abstraction.bukkit.components;

import com.laytonsmith.abstraction.bukkit.BukkitRegistryKeys;
import com.laytonsmith.core.ArgumentValidation;
import com.laytonsmith.core.constructs.CArray;
import com.laytonsmith.core.constructs.CBoolean;
import com.laytonsmith.core.constructs.CDouble;
import com.laytonsmith.core.constructs.CInt;
import com.laytonsmith.core.constructs.CNull;
import com.laytonsmith.core.constructs.CString;
import com.laytonsmith.core.constructs.Target;
import com.laytonsmith.core.exceptions.CRE.CREFormatException;
import com.laytonsmith.core.natives.interfaces.Mixed;
import io.papermc.paper.datacomponent.item.consumable.ConsumeEffect;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.set.RegistryKeySet;
import io.papermc.paper.registry.set.RegistrySet;
import io.papermc.paper.registry.tag.Tag;
import io.papermc.paper.registry.tag.TagKey;
import net.kyori.adventure.key.Key;
import org.bukkit.Color;
import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Conversions between CommandHelper values and the values held by Paper data components.
 * <ul>
 * <li>Values that data packs, resource packs or plugins can add are returned as full keys ({@code minecraft:tabby})
 * and accepted as {@code tabby}, {@code minecraft:tabby}, {@code mypack:x} or an old uppercase name.</li>
 * <li>A place that takes a set of registry values takes a tag ({@code #minecraft:is_fire}), a single key or an array
 * of keys.</li>
 * <li>Fixed values (enums) are uppercase names.</li>
 * </ul>
 */
public final class ComponentValues {

	private ComponentValues() {
	}

	// ---- reading ----

	public static Mixed str(String s, Target t) {
		return s == null ? CNull.NULL : new CString(s, t);
	}

	public static Mixed num(float f, Target t) {
		// go through the float's own decimal form, so 0.1f reads as 0.1 and not 0.10000000149011612
		return new CDouble(Double.parseDouble(Float.toString(f)), t);
	}

	public static Mixed num(double d, Target t) {
		return new CDouble(d, t);
	}

	public static Mixed integer(long i, Target t) {
		return new CInt(i, t);
	}

	public static Mixed bool(boolean b) {
		return CBoolean.get(b);
	}

	public static Mixed key(Keyed value, Target t) {
		return value == null ? CNull.NULL : new CString(value.getKey().asString(), t);
	}

	public static Mixed key(Key value, Target t) {
		return value == null ? CNull.NULL : new CString(value.asString(), t);
	}

	/**
	 * A fixed value that is a registry entry in the server (villager type, map decoration type ...), returned like an
	 * enum: the uppercase path of its key.
	 */
	public static Mixed fixedKey(Keyed value, Target t) {
		if(value == null) {
			return CNull.NULL;
		}
		NamespacedKey key = value.getKey();
		return new CString(BukkitRegistryKeys.legacyName(key), t);
	}

	public static Mixed sound(Sound sound, Target t) {
		if(sound == null) {
			return CNull.NULL;
		}
		// a sound that only exists in a resource pack is held inline and has no registry key
		return new CString(((net.kyori.adventure.sound.Sound.Type) sound).key().asString(), t);
	}

	public static Mixed keySet(RegistryKeySet<?> set, Target t) {
		if(set == null) {
			return CNull.NULL;
		}
		if(set instanceof Tag<?> tag) {
			return new CString("#" + tag.tagKey().key().asString(), t);
		}
		CArray ret = new CArray(t);
		for(TypedKey<?> key : set.values()) {
			ret.push(new CString(key.key().asString(), t), t);
		}
		return ret;
	}

	public static Mixed color(Color c, Target t) {
		if(c == null) {
			return CNull.NULL;
		}
		CArray ret = CArray.GetAssociativeArray(t);
		ret.set("r", new CInt(c.getRed(), t), t);
		ret.set("g", new CInt(c.getGreen(), t), t);
		ret.set("b", new CInt(c.getBlue(), t), t);
		return ret;
	}

	public static Mixed potionEffect(PotionEffect e, Target t) {
		CArray ret = CArray.GetAssociativeArray(t);
		ret.set("id", fixedKey(e.getType(), t), t);
		ret.set("amplifier", new CInt(e.getAmplifier(), t), t);
		ret.set("duration", new CInt(e.getDuration(), t), t);
		ret.set("ambient", CBoolean.get(e.isAmbient()), t);
		ret.set("show_particles", CBoolean.get(e.hasParticles()), t);
		ret.set("show_icon", CBoolean.get(e.hasIcon()), t);
		return ret;
	}

	public static Mixed consumeEffects(List<ConsumeEffect> effects, Target t) {
		CArray ret = new CArray(t);
		for(ConsumeEffect e : effects) {
			CArray a = CArray.GetAssociativeArray(t);
			if(e instanceof ConsumeEffect.ApplyStatusEffects apply) {
				a.set("type", "apply_effects", t);
				CArray list = new CArray(t);
				for(PotionEffect pe : apply.effects()) {
					list.push(potionEffect(pe, t), t);
				}
				a.set("effects", list, t);
				a.set("probability", num(apply.probability(), t), t);
			} else if(e instanceof ConsumeEffect.RemoveStatusEffects remove) {
				a.set("type", "remove_effects", t);
				a.set("effects", keySet(remove.removeEffects(), t), t);
			} else if(e instanceof ConsumeEffect.ClearAllStatusEffects) {
				a.set("type", "clear_all_effects", t);
			} else if(e instanceof ConsumeEffect.TeleportRandomly tp) {
				a.set("type", "teleport_randomly", t);
				a.set("diameter", num(tp.diameter(), t), t);
				a.set("directional_particles", CBoolean.get(tp.directionalParticles()), t);
			} else if(e instanceof ConsumeEffect.PlaySound ps) {
				a.set("type", "play_sound", t);
				a.set("sound", sound(ps.sound(), t), t);
			} else {
				continue;
			}
			ret.push(a, t);
		}
		return ret;
	}

	// ---- writing ----

	public static CArray map(Mixed v, String what, Target t) {
		if(!(v instanceof CArray a) || !a.isAssociative() && a.size() > 0) {
			throw new CREFormatException("Expected an associative array for " + what + ", but got " + v.val(), t);
		}
		return a;
	}

	public static List<Mixed> list(Mixed v, String what, Target t) {
		if(!(v instanceof CArray a) || a.isAssociative()) {
			throw new CREFormatException("Expected a normal array for " + what + ", but got " + v.val(), t);
		}
		return a.asList();
	}

	public static boolean has(CArray a, String field) {
		return a.containsKey(field) && !(a.get(field, Target.UNKNOWN) instanceof CNull);
	}

	/**
	 * The field to read from an array that may still use an old name for it: the vanilla name if given, else the old
	 * name if given, else null.
	 */
	public static String pick(CArray a, String field, String oldField) {
		if(has(a, field)) {
			return field;
		}
		return has(a, oldField) ? oldField : null;
	}

	public static Mixed get(CArray a, String field, String what, Target t) {
		if(!has(a, field)) {
			throw new CREFormatException("Missing field \"" + field + "\" in " + what, t);
		}
		return a.get(field, t);
	}

	public static float getFloat(CArray a, String field, float def, Target t) {
		return has(a, field) ? ArgumentValidation.getDouble32(a.get(field, t), t) : def;
	}

	public static int getInt(CArray a, String field, int def, Target t) {
		return has(a, field) ? ArgumentValidation.getInt32(a.get(field, t), t) : def;
	}

	public static boolean getBool(CArray a, String field, boolean def, Target t) {
		return has(a, field) ? ArgumentValidation.getBooleanObject(a.get(field, t), t) : def;
	}

	/**
	 * A resource location ({@code item_model}, {@code tooltip_style}, equipment assets ...). {@code foo} means
	 * {@code minecraft:foo}.
	 */
	public static Key toKey(Mixed v, String what, Target t) {
		NamespacedKey key = BukkitRegistryKeys.parse(v.val());
		if(key == null) {
			throw new CREFormatException("Invalid key for " + what + ": " + v.val(), t);
		}
		return key;
	}

	public static <T extends Keyed> T registryValue(RegistryKey<T> registry, Mixed v, String what, Target t) {
		T ret = BukkitRegistryKeys.lookup(registry, v.val());
		if(ret == null) {
			throw new CREFormatException("Unknown " + what + ": " + v.val(), t);
		}
		return ret;
	}

	public static <E extends Enum<E>> E enumValue(Class<E> type, Mixed v, String what, Target t) {
		String name = v.val().trim().toUpperCase(Locale.ROOT);
		int colon = name.indexOf(':');
		if(colon >= 0) {
			name = name.substring(colon + 1);
		}
		try {
			return Enum.valueOf(type, name);
		} catch (IllegalArgumentException ex) {
			throw new CREFormatException("Unknown " + what + ": " + v.val(), t);
		}
	}

	/**
	 * A sound event key. A key that is not in the sound registry (a sound only defined in a resource pack's
	 * sounds.json) is used inline.
	 */
	public static Sound toSound(Mixed v, String what, Target t) {
		Sound s = BukkitRegistryKeys.lookup(RegistryKey.SOUND_EVENT, v.val());
		if(s != null) {
			return s;
		}
		return Sound.create(toKey(v, what, t), null);
	}

	public static Sound optSound(CArray a, String field, String what, Target t) {
		return has(a, field) ? toSound(a.get(field, t), what + "." + field, t) : null;
	}

	/**
	 * A set of registry values: a tag {@code #minecraft:is_fire}, a single key, or an array of keys.
	 */
	public static <T extends Keyed> RegistryKeySet<T> toKeySet(RegistryKey<T> registry, Mixed v, String what, Target t) {
		if(v instanceof CArray a) {
			List<TypedKey<T>> keys = new ArrayList<>();
			for(Mixed m : list(a, what, t)) {
				keys.add(typedKey(registry, m, what, t));
			}
			return RegistrySet.keySet(registry, keys);
		}
		String s = v.val().trim();
		if(s.startsWith("#")) {
			NamespacedKey key = BukkitRegistryKeys.parse(s.substring(1));
			if(key == null) {
				throw new CREFormatException("Invalid tag for " + what + ": " + s, t);
			}
			TagKey<T> tagKey = TagKey.create(registry, key);
			Registry<T> r = BukkitRegistryKeys.registry(registry);
			if(!r.hasTag(tagKey)) {
				throw new CREFormatException("Unknown tag for " + what + ": " + s, t);
			}
			return r.getTag(tagKey);
		}
		List<TypedKey<T>> keys = new ArrayList<>();
		keys.add(typedKey(registry, v, what, t));
		return RegistrySet.keySet(registry, keys);
	}

	private static <T extends Keyed> TypedKey<T> typedKey(RegistryKey<T> registry, Mixed v, String what, Target t) {
		T value = registryValue(registry, v, what, t);
		return TypedKey.create(registry, value.getKey());
	}

	public static Color toColor(Mixed v, String what, Target t) {
		if(v instanceof CArray a) {
			if(a.isAssociative()) {
				return Color.fromRGB(getInt(a, "r", 0, t), getInt(a, "g", 0, t), getInt(a, "b", 0, t));
			}
			if(a.size() == 3) {
				return Color.fromRGB(ArgumentValidation.getInt32(a.get(0, t), t),
						ArgumentValidation.getInt32(a.get(1, t), t), ArgumentValidation.getInt32(a.get(2, t), t));
			}
		} else if(v instanceof CInt) {
			return Color.fromRGB(ArgumentValidation.getInt32(v, t) & 0xFFFFFF);
		}
		throw new CREFormatException("Expected a color array {r, g, b} for " + what + ", but got " + v.val(), t);
	}

	public static PotionEffect toPotionEffect(Mixed v, String what, Target t) {
		CArray a = map(v, what, t);
		PotionEffectType type = registryValue(RegistryKey.MOB_EFFECT, get(a, "id", what, t), what + ".id", t);
		return new PotionEffect(type, getInt(a, "duration", 1, t), getInt(a, "amplifier", 0, t),
				getBool(a, "ambient", false, t), getBool(a, "show_particles", true, t),
				getBool(a, "show_icon", true, t));
	}

	public static List<ConsumeEffect> toConsumeEffects(Mixed v, String what, Target t) {
		List<ConsumeEffect> ret = new ArrayList<>();
		for(Mixed m : list(v, what, t)) {
			CArray a = map(m, what, t);
			String type = get(a, "type", what, t).val().toLowerCase(Locale.ROOT);
			if(type.startsWith("minecraft:")) {
				type = type.substring("minecraft:".length());
			}
			switch(type) {
				case "apply_effects": {
					List<PotionEffect> effects = new ArrayList<>();
					if(has(a, "effects")) {
						for(Mixed e : list(a.get("effects", t), what + ".effects", t)) {
							effects.add(toPotionEffect(e, what + ".effects", t));
						}
					}
					ret.add(ConsumeEffect.applyStatusEffects(effects, getFloat(a, "probability", 1f, t)));
					break;
				}
				case "remove_effects":
					ret.add(ConsumeEffect.removeEffects(toKeySet(RegistryKey.MOB_EFFECT,
							get(a, "effects", what, t), what + ".effects", t)));
					break;
				case "clear_all_effects":
					ret.add(ConsumeEffect.clearAllStatusEffects());
					break;
				case "teleport_randomly":
					ret.add(ConsumeEffect.teleportRandomlyEffect(getFloat(a, "diameter", 16f, t),
							getBool(a, "directional_particles", false, t)));
					break;
				case "play_sound":
					ret.add(ConsumeEffect.playSoundConsumeEffect(toSound(get(a, "sound", what, t),
							what + ".sound", t)));
					break;
				default:
					throw new CREFormatException("Unknown consume effect type in " + what + ": " + type, t);
			}
		}
		return ret;
	}
}
