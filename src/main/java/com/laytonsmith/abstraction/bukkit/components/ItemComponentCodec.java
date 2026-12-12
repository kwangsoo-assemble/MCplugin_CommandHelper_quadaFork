package com.laytonsmith.abstraction.bukkit.components;

import com.laytonsmith.core.ArgumentValidation;
import com.laytonsmith.core.constructs.CBoolean;
import com.laytonsmith.core.constructs.CNull;
import com.laytonsmith.core.constructs.Target;
import com.laytonsmith.core.exceptions.CRE.CREFormatException;
import com.laytonsmith.core.exceptions.ConfigRuntimeException;
import com.laytonsmith.core.natives.interfaces.Mixed;
import io.papermc.paper.datacomponent.DataComponentType;
import io.papermc.paper.datacomponent.DataComponentTypes;
import org.bukkit.inventory.ItemStack;

import java.util.Locale;

/**
 * Reads and writes one vanilla data component of an item as a CommandHelper value. The component is found by its
 * vanilla name in {@link DataComponentTypes} (so the name and the component can never disagree), and only resolved
 * when first used: the codec table can be loaded without a server.
 *
 * @param <T> The value type of the component (unused for components without a value)
 */
public final class ItemComponentCodec<T> {

	public interface Reader<T> {
		Mixed read(T value, Target t);
	}

	public interface Writer<T> {
		T write(Mixed value, Target t);
	}

	/**
	 * Reads a component through the item itself, for a component whose value the Paper API cannot read.
	 */
	public interface StackReader {
		Mixed read(ItemStack is, Target t);
	}

	/**
	 * Writes a component through the item itself, for a component whose value the Paper API cannot build.
	 */
	public interface StackWriter {
		void write(ItemStack is, Mixed value, Target t);
	}

	private final String name;
	private final String fieldName;
	private final Class<?> valueClass;
	private final Reader<T> reader;
	private final Writer<T> writer;
	private final StackReader stackReader;
	private final StackWriter stackWriter;
	private volatile DataComponentType type;

	/**
	 * A component with a value.
	 *
	 * @param name The vanilla name, e.g. {@code cat_variant}
	 * @param valueClass The value class the component holds, checked by a unit test against
	 * {@link DataComponentTypes}
	 */
	ItemComponentCodec(String name, Class<?> valueClass, Reader<T> reader, Writer<T> writer) {
		this.name = name;
		this.fieldName = name.toUpperCase(Locale.ROOT);
		this.valueClass = valueClass;
		this.reader = reader;
		this.writer = writer;
		this.stackReader = null;
		this.stackWriter = null;
	}

	/**
	 * A component with a value that is read and written through the item, held in {@link DataComponentTypes} under a
	 * field name that may differ from the vanilla name ({@code block_state} is {@code BLOCK_DATA}).
	 */
	ItemComponentCodec(String name, String fieldName, Class<?> valueClass, StackReader reader, StackWriter writer) {
		this.name = name;
		this.fieldName = fieldName;
		this.valueClass = valueClass;
		this.reader = null;
		this.writer = null;
		this.stackReader = reader;
		this.stackWriter = writer;
	}

	/**
	 * A component without a value (a flag such as {@code intangible_projectile}): true when present.
	 */
	ItemComponentCodec(String name) {
		this(name, null, null, null);
	}

	public String getName() {
		return name;
	}

	/**
	 * @return The class of the component value, or null for a component without a value
	 */
	public Class<?> getValueClass() {
		return valueClass;
	}

	public boolean isValued() {
		return valueClass != null;
	}

	/**
	 * True when the component is written through the item meta (and so writes the whole item back): such components
	 * are written before the others.
	 */
	public boolean writesThroughItem() {
		return stackWriter != null;
	}

	/**
	 * The name of the field in {@link DataComponentTypes} that holds this component.
	 */
	public String getFieldName() {
		return fieldName;
	}

	public DataComponentType getType() {
		DataComponentType ret = type;
		if(ret == null) {
			try {
				ret = (DataComponentType) DataComponentTypes.class.getField(getFieldName()).get(null);
			} catch (ReflectiveOperationException ex) {
				throw new IllegalStateException("No data component named " + name, ex);
			}
			type = ret;
		}
		return ret;
	}

	/**
	 * True when the item's own data differs from its item type for this component (set, or removed).
	 */
	public boolean isOverridden(ItemStack is) {
		return is.isDataOverridden(getType());
	}

	/**
	 * @return The value, or null when the item does not have the component
	 */
	@SuppressWarnings("unchecked")
	public Mixed read(ItemStack is, Target t) {
		DataComponentType type = getType();
		if(!is.hasData(type)) {
			return CNull.NULL;
		}
		if(!isValued()) {
			return CBoolean.TRUE;
		}
		if(stackReader != null) {
			return stackReader.read(is, t);
		}
		T value = is.getData((DataComponentType.Valued<T>) type);
		if(value == null) {
			return CNull.NULL;
		}
		return reader.read(value, t);
	}

	/**
	 * Sets the component from a script value. Null removes the component, also when the item type has it by
	 * default. A component without a value is set with true and removed with false.
	 */
	@SuppressWarnings("unchecked")
	public void write(ItemStack is, Mixed value, Target t) {
		DataComponentType type = getType();
		if(value == null || value instanceof CNull) {
			remove(is);
			return;
		}
		if(!isValued()) {
			if(ArgumentValidation.getBooleanObject(value, t)) {
				is.setData((DataComponentType.NonValued) type);
			} else {
				remove(is);
			}
			return;
		}
		if(stackWriter != null) {
			try {
				stackWriter.write(is, value, t);
			} catch (ConfigRuntimeException ex) {
				throw ex;
			} catch (IllegalArgumentException | IllegalStateException | ClassCastException ex) {
				throw new CREFormatException("Invalid value for " + name + ": " + ex.getMessage(), t);
			}
			return;
		}
		T v;
		try {
			v = writer.write(value, t);
		} catch (ConfigRuntimeException ex) {
			throw ex;
		} catch (IllegalArgumentException | IllegalStateException | ClassCastException ex) {
			throw new CREFormatException("Invalid value for " + name + ": " + ex.getMessage(), t);
		}
		try {
			is.setData((DataComponentType.Valued<T>) type, v);
		} catch (IllegalArgumentException | IllegalStateException ex) {
			throw new CREFormatException("Invalid value for " + name + ": " + ex.getMessage(), t);
		}
	}

	/**
	 * Removes the component: back to the item type's default first, and if the type has one, removed from the item.
	 */
	public void remove(ItemStack is) {
		DataComponentType type = getType();
		is.resetData(type);
		if(is.hasData(type)) {
			is.unsetData(type);
		}
	}
}
