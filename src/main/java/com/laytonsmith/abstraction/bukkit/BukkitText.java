package com.laytonsmith.abstraction.bukkit;

import com.laytonsmith.core.Prefs;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;

import java.util.ArrayList;
import java.util.List;

/**
 * The single place where MethodScript text (MiniMessage, optionally mixed with legacy section codes) is turned into
 * Adventure components and back. All Bukkit wrappers go through here, so the abstraction layer keeps passing plain
 * Strings and nothing outside abstraction/bukkit references Adventure (json-api runs without a server classpath).
 */
public final class BukkitText {

	private BukkitText() {
	}

	private static final MiniMessage STANDARD = MiniMessage.miniMessage();

	/**
	 * The plugin that registers QuadaAdvancedText tags ({@code <effect:…>}, {@code <shadow_type:…>}, {@code <dye:…>},
	 * {@code <scale:…>}, {@code <offset:…>}, {@code <qat:…>}) as a {@link TagResolver} service.
	 */
	private static final String QAT_PLUGIN = "QuadaAdvancedText";

	/**
	 * Standard tags plus QAT tags once that plugin has registered them. Looked up on use rather than at class load,
	 * because CommandHelper may enable before the QAT plugin; until it is found, only the standard tags are known.
	 */
	private static volatile MiniMessage withQat = null;

	private static MiniMessage mini() {
		MiniMessage m = withQat;
		if(m != null) {
			return m;
		}
		TagResolver qat = findQat();
		if(qat == null) {
			return STANDARD;
		}
		m = MiniMessage.builder().tags(TagResolver.resolver(TagResolver.standard(), qat)).build();
		withQat = m;
		return m;
	}

	private static TagResolver findQat() {
		if(Bukkit.getServer() == null) {
			return null; // json-api and unit tests run without a server
		}
		// other plugins may register TagResolver services too, so take only the QAT one
		for(RegisteredServiceProvider<TagResolver> r : Bukkit.getServicesManager().getRegistrations(TagResolver.class)) {
			if(QAT_PLUGIN.equals(r.getPlugin().getName())) {
				return r.getProvider();
			}
		}
		return null;
	}
	private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacySection();
	private static final PlainTextComponentSerializer PLAIN = PlainTextComponentSerializer.plainText();

	private static final String[] COLORS = {"black", "dark_blue", "dark_green", "dark_aqua", "dark_red", "dark_purple",
		"gold", "gray", "dark_gray", "blue", "green", "aqua", "red", "light_purple", "yellow", "white"};

	/**
	 * Overrides the {@code text-output} preference when not null. For tests only.
	 */
	private static volatile Boolean legacyOverride = null;

	public static void setLegacyOutput(Boolean legacy) {
		legacyOverride = legacy;
	}

	/**
	 * True when {@code text-output = legacy}: text read from the server is returned as section-code strings instead of
	 * MiniMessage. Meant only for migrating scripts: hex colors fall back to the nearest legacy color, and sprites,
	 * heads and translations collapse to plain text.
	 */
	public static boolean isLegacyOutput() {
		Boolean o = legacyOverride;
		if(o != null) {
			return o;
		}
		try {
			return "legacy".equalsIgnoreCase(Prefs.TextOutput());
		} catch (RuntimeException ex) {
			// preferences not loaded yet
			return false;
		}
	}

	/**
	 * Converts legacy section codes to MiniMessage tags character by character. MiniMessage refuses strings that
	 * contain section codes, and the Adventure legacy serializer would escape any tags mixed into the same string,
	 * so this has to happen before parsing.
	 * A color code becomes {@code <reset><!italic><color>} because in legacy text a color also turns off bold, italic,
	 * etc. Italic is turned off explicitly, as the old Bukkit string methods did, so legacy item names and lore are
	 * not shown in italics.
	 */
	public static String legacyToTags(String s) {
		if(s == null || s.indexOf('§') < 0) {
			return s;
		}
		StringBuilder b = new StringBuilder(s.length() + 16);
		int len = s.length();
		for(int i = 0; i < len; i++) {
			char c = s.charAt(i);
			if(c != '§') {
				b.append(c);
				continue;
			}
			if(i + 1 >= len) {
				break; // a trailing section sign renders as nothing
			}
			char k = Character.toLowerCase(s.charAt(i + 1));
			if(k == 'x' && i + 13 < len && isHexRun(s, i + 2)) {
				b.append("<reset><!italic><#");
				for(int j = 0; j < 6; j++) {
					b.append(s.charAt(i + 3 + j * 2));
				}
				b.append('>');
				i += 13;
				continue;
			}
			int color = "0123456789abcdef".indexOf(k);
			if(color >= 0) {
				b.append("<reset><!italic><").append(COLORS[color]).append('>');
			} else {
				switch(k) {
					case 'k' -> b.append("<obfuscated>");
					case 'l' -> b.append("<bold>");
					case 'm' -> b.append("<strikethrough>");
					case 'n' -> b.append("<underlined>");
					case 'o' -> b.append("<italic>");
					case 'r' -> b.append("<reset><!italic>");
					default -> {
						// unknown code: the client drops both characters
					}
				}
			}
			i++;
		}
		return b.toString();
	}

	private static boolean isHexRun(String s, int from) {
		// §x§R§R§G§G§B§B — from points at the § before the first digit
		for(int j = 0; j < 6; j++) {
			int p = from + j * 2;
			if(s.charAt(p) != '§' || Character.digit(s.charAt(p + 1), 16) < 0) {
				return false;
			}
		}
		return true;
	}

	/**
	 * MethodScript text to a component. Null stays null.
	 */
	public static Component in(String text) {
		if(text == null) {
			return null;
		}
		if(text.isEmpty()) {
			return Component.empty();
		}
		return mini().deserialize(legacyToTags(text));
	}

	public static List<Component> in(List<String> lines) {
		if(lines == null) {
			return null;
		}
		List<Component> ret = new ArrayList<>(lines.size());
		for(String l : lines) {
			ret.add(in(l));
		}
		return ret;
	}

	/**
	 * A component to MethodScript text. Null stays null. Text typed by players is safe to pass through here:
	 * the serializer escapes any {@code <} found in literal text, so tags a player typed do not come back to life
	 * when the script sends the string on.
	 */
	public static String out(Component c) {
		if(c == null) {
			return null;
		}
		if(isLegacyOutput()) {
			return LEGACY.serialize(c);
		}
		return mini().serialize(c);
	}

	public static List<String> out(List<Component> lines) {
		if(lines == null) {
			return null;
		}
		List<String> ret = new ArrayList<>(lines.size());
		for(Component l : lines) {
			ret.add(out(l));
		}
		return ret;
	}

	/**
	 * Escapes MiniMessage tags so the text is shown literally.
	 */
	public static String escape(String text) {
		if(text == null) {
			return null;
		}
		return mini().escapeTags(text);
	}

	/**
	 * Plain text with every tag and section code removed (translations show their key or fallback).
	 */
	public static String plain(String text) {
		if(text == null) {
			return null;
		}
		return PLAIN.serialize(in(text));
	}

	/**
	 * Plain text of a component.
	 */
	public static String plain(Component c) {
		if(c == null) {
			return null;
		}
		return PLAIN.serialize(c);
	}
}
