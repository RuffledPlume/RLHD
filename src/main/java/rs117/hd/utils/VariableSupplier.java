package rs117.hd.utils;

import java.time.LocalDateTime;
import java.util.Map;

@FunctionalInterface
public interface VariableSupplier {
	VariableSupplier TIME = name -> {
		LocalDateTime now = LocalDateTime.now();
		switch (name.toUpperCase()) {
			case "DATE": return now.getYear() * 10000 + now.getMonthValue() * 100 + now.getDayOfMonth();
			case "TIME": return now.getHour() * 100 + now.getMinute();
			case "YEAR": return now.getYear();
			case "MONTH": return now.getMonthValue();
			case "DAY": return now.getDayOfMonth();
			case "DAY_OF_YEAR": return now.getDayOfYear();
			case "DAY_OF_WEEK": return now.getDayOfWeek().getValue();
			default: return null;
		}
	};

	Object get(String name);

	default float getFloat(String name) {
		Object var = get(name);
		if(var instanceof Integer)
			return ((Integer)var).floatValue();
		return (int) var;
	}

	default int getInt(String name) {
		Object var = get(name);
		if(var instanceof Float)
			return ((Float)var).intValue();
		return (int) var;
	}

	default boolean getBoolean(String name) {
		return (Boolean) get(name);
	}

	default Object get(Enum<?> key) { return get(key.name()); }
	default int getInt(Enum<?> key) { return getInt(key.name()); }
	default float getFloat(Enum<?> key) { return getFloat(key.name()); }
	default boolean getBoolean(Enum<?> key) { return getBoolean(key.name()); }

	default VariableSupplier proxy(VariableSupplier proxy) {
		return new ProxyVariableSupplier(this, proxy);
	}

	default VariableSupplier aliases(Map<String, Object> aliases) {
		return proxy(aliases::get);
	}

	final class ProxyVariableSupplier implements VariableSupplier {
		private final VariableSupplier base;
		private final VariableSupplier proxy;

		ProxyVariableSupplier(VariableSupplier base, VariableSupplier proxy) {
			this.base = base;
			this.proxy = proxy;
		}

		@Override
		public Object get(String name) {
			var value = proxy.get(name);
			if (value == null)
				return base.get(name);
			if (value instanceof String)
				return base.get((String) value);
			return value;
		}

		@Override
		public float getFloat(String name) {
			var value = proxy.get(name);
			if (value == null)
				return base.getFloat(name);
			if (value instanceof String)
				return base.getFloat((String) value);
			return (Float) value;
		}

		@Override
		public int getInt(String name) {
			var value = proxy.get(name);
			if (value == null)
				return base.getInt(name);
			if (value instanceof String)
				return base.getInt((String) value);
			return (Integer) value;
		}

		@Override
		public boolean getBoolean(String name) {
			var value = proxy.get(name);
			if (value == null)
				return base.getBoolean(name);
			if (value instanceof String)
				return base.getBoolean((String) value);
			return (Boolean) value;
		}
	}
}
