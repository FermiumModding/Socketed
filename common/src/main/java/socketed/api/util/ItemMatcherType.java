package socketed.api.util;

import socketed.platform.Services;
import net.minecraft.world.item.Item;
import net.minecraft.resources.ResourceLocation;
import org.apache.logging.log4j.Level;
import socketed.SocketedCommon;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.function.Predicate;
import java.util.regex.Pattern;

/**
 * Item matching system based on EnchantmentControl
 */
public enum ItemMatcherType {

	/**
	 * Matches items by exact item id, such as minecraft:stick
	 */
	ITEMID {
		@Override
		public Predicate<Item> createMatcher(String values) {
			Set<String> itemIds = splitValues(values);
			return item -> {
				ResourceLocation location = Services.PLATFORM.getItemId(item);
				return location != null && itemIds.contains(location.toString());
			};
		}
	},

	/**
	 * Matches all items from the given mod ids, such as minecraft
	 */
	MODID {
		@Override
		public Predicate<Item> createMatcher(String values) {
			Set<String> modIds = splitValues(values);
			return item -> {
				ResourceLocation location = Services.PLATFORM.getItemId(item);
				return location != null && modIds.contains(location.getNamespace());
			};
		}
	},

	/**
	 * Matches items that are an instance of the given classes, such as net.minecraft.world.item.SwordItem
	 */
	CLASS {
		@Override
		public Predicate<Item> createMatcher(String values) {
			Set<Class<?>> classes = new HashSet<>();
			for(String className : splitValues(values)) {
				try {
					classes.add(Class.forName(className, false, ItemMatcherType.class.getClassLoader()));
				}
				catch(ClassNotFoundException | LinkageError e) {
					SocketedCommon.LOGGER.log(Level.WARN, "Could not find class for Socketable Item Type: " + className);
				}
			}
			if(classes.isEmpty()) throw new IllegalArgumentException("no valid classes found");
			return item -> classes.stream().anyMatch(clazz -> clazz.isInstance(item));
		}
	},

	/**
	 * Matches item ids against a single regex, multiple values are not split as regexes can contain commas
	 */
	REGEX {
		@Override
		public Predicate<Item> createMatcher(String values) {
			if(values.trim().isEmpty()) throw new IllegalArgumentException("no values provided");
			Pattern pattern = Pattern.compile(values.trim());
			return item -> {
				ResourceLocation location = Services.PLATFORM.getItemId(item);
				return location != null && pattern.matcher(location.toString()).matches();
			};
		}
	};

	/**
	 * @param values comma separated values for this matcher, or a single regex for REGEX
	 * @throws IllegalArgumentException if the values are not valid for this matcher
	 */
	public abstract Predicate<Item> createMatcher(String values);

	/**
	 * @param entry a matcher entry formatted as MATCHER;values, or a plain item id
	 * @throws IllegalArgumentException if the entry is not valid
	 */
	public static Predicate<Item> parseEntry(String entry) {
		if(entry == null || entry.trim().isEmpty()) throw new IllegalArgumentException("empty entry");
		String[] split = entry.trim().split(";", 2);
		if(split.length == 1) return ITEMID.createMatcher(split[0]);
		return ItemMatcherType.valueOf(split[0].trim().toUpperCase(Locale.ROOT)).createMatcher(split[1]);
	}

	private static Set<String> splitValues(String values) {
		Set<String> set = new HashSet<>();
		Arrays.stream(values.split(",")).map(String::trim).filter(value -> !value.isEmpty()).forEach(set::add);
		if(set.isEmpty()) throw new IllegalArgumentException("no values provided");
		return set;
	}
}