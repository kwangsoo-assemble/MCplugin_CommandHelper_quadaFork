package com.laytonsmith.abstraction;

import java.util.Locale;
import java.util.regex.Pattern;

public interface MCNamespacedKey extends AbstractionObject {

	/**
	 * Turns a user given key into the "namespace:path" form.
	 * The key is lowercased, and a key without a namespace gets "minecraft".
	 * Returns null if the result is not a valid key
	 * (namespace: a-z 0-9 . _ - · path: a-z 0-9 . _ - /).
	 * @param key the user given key
	 * @return the normalized key, or null if it is not valid
	 */
	static String normalize(String key) {
		if(key == null) {
			return null;
		}
		String k = key.trim().toLowerCase(Locale.ROOT);
		int colon = k.indexOf(':');
		String namespace = colon < 0 ? "minecraft" : k.substring(0, colon);
		String path = colon < 0 ? k : k.substring(colon + 1);
		if(!KeyPatterns.NAMESPACE.matcher(namespace).matches() || !KeyPatterns.PATH.matcher(path).matches()) {
			return null;
		}
		return namespace + ":" + path;
	}

	final class KeyPatterns {
		private static final Pattern NAMESPACE = Pattern.compile("[a-z0-9._-]+");
		private static final Pattern PATH = Pattern.compile("[a-z0-9._/-]+");

		private KeyPatterns() {
		}
	}
}
