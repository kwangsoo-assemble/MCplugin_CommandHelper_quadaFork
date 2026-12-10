package com.laytonsmith.abstraction.bukkit;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.tag.TagKey;
import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;

import java.util.Collection;
import java.util.Locale;
import java.util.function.Function;

/**
 * Registry values that data packs, resource packs or plugins can add (enchantments, trims, banner patterns, mob and
 * sound variants, damage types, sound events ...). Scripts may give them as {@code tabby}, {@code minecraft:tabby},
 * {@code mypack:spotted}, or as an old uppercase enum name ({@code TABBY}, {@code MYPACK__SPOTTED}). They are returned
 * as the full key ({@code minecraft:tabby}).
 */
public final class BukkitRegistryKeys {

	private BukkitRegistryKeys() {
	}

	/**
	 * The name used in the uppercase enum tables. A value from a namespace other than minecraft becomes
	 * {@code NS__NAME}, so a pack value can never shadow a vanilla one with the same path.
	 */
	public static String legacyName(NamespacedKey key) {
		if(key == null) {
			return null;
		}
		String name = key.getKey().toUpperCase(Locale.ROOT);
		if(NamespacedKey.MINECRAFT.equals(key.getNamespace())) {
			return name;
		}
		return key.getNamespace().toUpperCase(Locale.ROOT) + "__" + name;
	}

	/**
	 * Parses a script value into a key. Accepts {@code tabby}, {@code minecraft:tabby}, {@code mypack:spotted},
	 * {@code TABBY} and {@code MYPACK__SPOTTED}. A leading {@code #} is not allowed here (see {@link #tag}).
	 *
	 * @return The key, or null if the value cannot be a key
	 */
	public static NamespacedKey parse(String value) {
		if(value == null) {
			return null;
		}
		String v = value.trim();
		if(v.isEmpty() || v.startsWith("#")) {
			return null;
		}
		int sep = v.indexOf("__");
		if(v.indexOf(':') < 0 && sep > 0) {
			v = v.substring(0, sep) + ":" + v.substring(sep + 2);
		}
		return NamespacedKey.fromString(v.toLowerCase(Locale.ROOT));
	}

	public static <T extends Keyed> Registry<T> registry(RegistryKey<T> registry) {
		return RegistryAccess.registryAccess().getRegistry(registry);
	}

	/**
	 * Looks a script value up in a registry.
	 *
	 * @return The value, or null if there is none
	 */
	public static <T extends Keyed> T lookup(RegistryKey<T> registry, String value) {
		NamespacedKey key = parse(value);
		if(key == null) {
			return null;
		}
		return registry(registry).get(key);
	}

	/**
	 * Like {@link #lookup(RegistryKey, String)}, but falls back to an old CommandHelper enum name whose spelling
	 * differs from the vanilla key.
	 */
	public static <T extends Keyed> T lookup(RegistryKey<T> registry, String value, Function<String, T> legacy) {
		T ret = lookup(registry, value);
		if(ret == null && value != null && legacy != null) {
			try {
				ret = legacy.apply(value.trim().toUpperCase(Locale.ROOT));
			} catch (IllegalArgumentException ex) {
				ret = null;
			}
		}
		return ret;
	}

	/**
	 * The values of a tag, given as {@code #minecraft:swords} (the {@code #} is optional).
	 *
	 * @return The values, or null if the registry has no such tag
	 */
	public static <T extends Keyed> Collection<T> tag(RegistryKey<T> registry, String value) {
		if(value == null) {
			return null;
		}
		String v = value.trim();
		NamespacedKey key = parse(v.startsWith("#") ? v.substring(1) : v);
		if(key == null) {
			return null;
		}
		TagKey<T> tagKey = TagKey.create(registry, key);
		Registry<T> r = registry(registry);
		if(!r.hasTag(tagKey)) {
			return null;
		}
		return r.getTagValues(tagKey);
	}

	/**
	 * The full key of a value, as returned to scripts ({@code minecraft:tabby}).
	 */
	public static String key(Keyed value) {
		if(value == null) {
			return null;
		}
		return value.getKey().asString();
	}

	/**
	 * The full key of a parsed value ({@code minecraft:tabby}), or null.
	 */
	public static String key(String value) {
		NamespacedKey key = parse(value);
		return key == null ? null : key.asString();
	}
}
