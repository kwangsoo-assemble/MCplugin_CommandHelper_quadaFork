package com.laytonsmith.abstraction.bukkit.entityspec;

import com.laytonsmith.abstraction.bukkit.BukkitMCLocation;
import com.laytonsmith.abstraction.bukkit.BukkitMCWorld;
import com.laytonsmith.abstraction.bukkit.BukkitRegistryKeys;
import com.laytonsmith.core.ArgumentValidation;
import com.laytonsmith.core.ObjectGenerator;
import com.laytonsmith.core.constructs.CBoolean;
import com.laytonsmith.core.constructs.CDouble;
import com.laytonsmith.core.constructs.CInt;
import com.laytonsmith.core.constructs.CNull;
import com.laytonsmith.core.constructs.CString;
import com.laytonsmith.core.constructs.Target;
import com.laytonsmith.core.exceptions.CRE.CREFormatException;
import com.laytonsmith.core.natives.interfaces.Mixed;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.Keyed;
import org.bukkit.Location;
import org.bukkit.entity.Entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.ObjDoubleConsumer;
import java.util.function.ObjIntConsumer;
import java.util.function.ObjLongConsumer;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;
import java.util.function.ToLongFunction;

/**
 * The vanilla-name keys of {@code entity_spec} for one kind of entity (a Paper entity interface). Each key has a
 * reader (entity to script value) and, unless it is read only, a writer (script value to entity).
 *
 * <p>Value forms: values that data packs, resource packs or plugins can add (mob and sound variants, paintings) are
 * returned as the full key ({@code minecraft:tabby}) and accepted as {@code tabby}, {@code minecraft:tabby},
 * {@code mypack:spotted} or an old uppercase name. Fixed enums are uppercase.</p>
 *
 * @param <E> The Paper entity interface
 */
public final class EntitySpecCodec<E extends Entity> {

	/**
	 * Reads one key from an entity.
	 *
	 * @param <E> The Paper entity interface
	 */
	public interface Reader<E> {

		Mixed read(E entity, Target t);
	}

	/**
	 * Writes one key to an entity.
	 *
	 * @param <E> The Paper entity interface
	 */
	public interface Writer<E> {

		void write(E entity, Mixed value, Target t);
	}

	/**
	 * One key.
	 *
	 * @param <E> The Paper entity interface
	 */
	public static final class Field<E> {

		private final String key;
		private final Reader<E> reader;
		private final Writer<E> writer;

		Field(String key, Reader<E> reader, Writer<E> writer) {
			this.key = key;
			this.reader = reader;
			this.writer = writer;
		}

		public String key() {
			return key;
		}

		public Reader<E> reader() {
			return reader;
		}

		/**
		 * @return The writer, or null if the key is read only
		 */
		public Writer<E> writer() {
			return writer;
		}
	}

	private final Class<E> type;
	private final List<Field<E>> fields = new ArrayList<>();

	private EntitySpecCodec(Class<E> type) {
		this.type = type;
	}

	public static <E extends Entity> EntitySpecCodec<E> of(Class<E> type) {
		return new EntitySpecCodec<>(type);
	}

	public Class<E> type() {
		return type;
	}

	public List<Field<E>> fields() {
		return Collections.unmodifiableList(fields);
	}

	public boolean appliesTo(Entity entity) {
		return type.isInstance(entity);
	}

	@SuppressWarnings("unchecked")
	public E cast(Entity entity) {
		return (E) entity;
	}

	public EntitySpecCodec<E> field(String key, Reader<E> reader, Writer<E> writer) {
		if(!key.equals(key.toLowerCase(Locale.ROOT))) {
			throw new IllegalArgumentException("entity_spec keys are lowercase: " + key);
		}
		for(Field<E> f : fields) {
			if(f.key.equals(key)) {
				throw new IllegalArgumentException("Duplicate entity_spec key " + key + " for " + type.getSimpleName());
			}
		}
		fields.add(new Field<>(key, reader, writer));
		return this;
	}

	public EntitySpecCodec<E> readOnly(String key, Reader<E> reader) {
		return field(key, reader, null);
	}

	public EntitySpecCodec<E> bool(String key, Predicate<E> get, BiConsumer<E, Boolean> set) {
		return field(key, (e, t) -> CBoolean.get(get.test(e)),
				set == null ? null : (e, v, t) -> set.accept(e, ArgumentValidation.getBoolean(v, t)));
	}

	public EntitySpecCodec<E> integer(String key, ToIntFunction<E> get, ObjIntConsumer<E> set) {
		return field(key, (e, t) -> new CInt(get.applyAsInt(e), t),
				set == null ? null : (e, v, t) -> set.accept(e, ArgumentValidation.getInt32(v, t)));
	}

	public EntitySpecCodec<E> longInt(String key, ToLongFunction<E> get, ObjLongConsumer<E> set) {
		return field(key, (e, t) -> new CInt(get.applyAsLong(e), t),
				set == null ? null : (e, v, t) -> set.accept(e, ArgumentValidation.getInt(v, t)));
	}

	public EntitySpecCodec<E> decimal(String key, ToDoubleFunction<E> get, ObjDoubleConsumer<E> set) {
		return field(key, (e, t) -> new CDouble(get.applyAsDouble(e), t),
				set == null ? null : (e, v, t) -> set.accept(e, ArgumentValidation.getDouble(v, t)));
	}

	/**
	 * A fixed enum (cannot be extended by packs): uppercase name.
	 */
	public <T extends Enum<T>> EntitySpecCodec<E> constant(String key, Class<T> cls, Function<E, T> get,
			BiConsumer<E, T> set) {
		return field(key, (e, t) -> {
			T value = get.apply(e);
			return value == null ? CNull.NULL : new CString(value.name(), t);
		}, set == null ? null : (e, v, t) -> set.accept(e, parseConstant(key, cls, v, t)));
	}

	/**
	 * A registry value that packs or plugins can add: returned as the full key ({@code minecraft:tabby}).
	 */
	public <T extends Keyed> EntitySpecCodec<E> registry(String key, RegistryKey<T> registry, Function<E, T> get,
			BiConsumer<E, T> set) {
		return field(key, (e, t) -> {
			T value = get.apply(e);
			return value == null ? CNull.NULL : new CString(BukkitRegistryKeys.key(value), t);
		}, set == null ? null : (e, v, t) -> set.accept(e, parseRegistry(key, registry, v, t)));
	}

	/**
	 * A registry value under an old CommandHelper key that returned uppercase enum names: returned as the uppercase
	 * name ({@code TABBY}), or {@code NS__NAME} for a value from a pack ({@code MYPACK__SPOTTED}). Every form is
	 * accepted, like {@link #registry}.
	 */
	public <T extends Keyed> EntitySpecCodec<E> legacyRegistry(String key, RegistryKey<T> registry,
			Function<E, T> get, BiConsumer<E, T> set) {
		return field(key, (e, t) -> {
			T value = get.apply(e);
			return value == null ? CNull.NULL : new CString(BukkitRegistryKeys.legacyName(value.getKey()), t);
		}, set == null ? null : (e, v, t) -> set.accept(e, parseRegistry(key, registry, v, t)));
	}

	/**
	 * A location: a location array, or null.
	 */
	public EntitySpecCodec<E> location(String key, Function<E, Location> get, BiConsumer<E, Location> set) {
		return field(key, (e, t) -> {
			Location l = get.apply(e);
			return l == null ? CNull.NULL : ObjectGenerator.GetGenerator().location(new BukkitMCLocation(l), false);
		}, set == null ? null : (e, v, t) -> set.accept(e, parseLocation(e, v, t)));
	}

	static <T extends Enum<T>> T parseConstant(String key, Class<T> cls, Mixed value, Target t) {
		String name = value.val().trim();
		if(name.regionMatches(true, 0, "minecraft:", 0, 10)) {
			name = name.substring(10);
		}
		try {
			return Enum.valueOf(cls, name.toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException ex) {
			List<String> names = new ArrayList<>();
			for(T c : cls.getEnumConstants()) {
				names.add(c.name());
			}
			throw new CREFormatException("Invalid " + key + ": " + value.val() + " (can be " + String.join(", ", names)
					+ ")", t);
		}
	}

	static <T extends Keyed> T parseRegistry(String key, RegistryKey<T> registry, Mixed value, Target t) {
		T ret = BukkitRegistryKeys.lookup(registry, value.val());
		if(ret == null) {
			throw new CREFormatException("Invalid " + key + ": " + value.val() + " (no such value in the "
					+ registry.key().asString() + " registry)", t);
		}
		return ret;
	}

	static Location parseLocation(Entity e, Mixed value, Target t) {
		if(value instanceof CNull) {
			return null;
		}
		return (Location) ObjectGenerator.GetGenerator().location(value, new BukkitMCWorld(e.getWorld()), t)
				.getHandle();
	}
}
