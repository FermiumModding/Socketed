package socketed.common.config;

import socketed.platform.Services;
import net.minecraft.world.item.Item;
import net.minecraft.resources.ResourceLocation;
import socketed.SocketedCommon;

import java.util.HashMap;
import java.util.Map;

public class AddSocketsConfig {
	
	public static final Map<String, Integer> forcedItemTypeRolls = new HashMap<>();
	
	private static Map<String, Integer> socketRollCountByItemType = null;
	private static Map<Item, Float> socketRollChanceByItem = null;
	
	public static int getSocketRollCount(String itemTypeString) {
		if(itemTypeString == null) return 0;
		if(AddSocketsConfig.socketRollCountByItemType == null) AddSocketsConfig.socketRollCountByItemType = parseRollCounts();
		return AddSocketsConfig.socketRollCountByItemType.getOrDefault(itemTypeString, 0);
	}

	public static float getSocketRollChance(Item item) {
		if(item == null) return -1.0F;
		if(AddSocketsConfig.socketRollChanceByItem == null) AddSocketsConfig.socketRollChanceByItem = parseRollChances();
		return AddSocketsConfig.socketRollChanceByItem.getOrDefault(item, -1.0F);
	}
	
	private static HashMap<String, Integer> parseRollCounts() {
		HashMap<String, Integer> map = new HashMap<>();
		for(String s : SocketedConfig.socketRollCounts()) {
			String[] split = s.split(",");
			try {
				if(split.length == 2) {
					map.put(split[0].trim(), Integer.parseInt(split[1].trim()));
				}
				else SocketedCommon.LOGGER.warn("Socket roll count config doesn't have correct format {}", s);
			}
			catch(NumberFormatException exception) {
				SocketedCommon.LOGGER.warn("Socket roll count config can't parse roll count {}", s);
			}
		}
		if(SocketedConfig.allowForcedItemTypes()) map.putAll(AddSocketsConfig.forcedItemTypeRolls);
		return map;
	}
	
	private static HashMap<Item, Float> parseRollChances() {
		HashMap<Item, Float> map = new HashMap<>();
		for(String s : SocketedConfig.socketRollChanceOverrides()) {
			String[] split = s.split(",");
			try {
				if(split.length == 2) {
					ResourceLocation loc = ResourceLocation.tryParse(split[0].trim());
					Item item = loc == null ? null : Services.PLATFORM.getItem(loc);
					if(item == null) {
						SocketedCommon.LOGGER.warn("Socket roll chance config doesn't have valid item {}", s);
						continue;
					}
					map.put(item, Float.parseFloat(split[1].trim()));
				}
				else SocketedCommon.LOGGER.warn("Socket roll chance config doesn't have correct format {}", s);
			}
			catch(NumberFormatException exception) {
				SocketedCommon.LOGGER.warn("Socket roll chance config can't parse roll chance {}", s);
			}
		}
		return map;
	}
	
	static void reset() {
		AddSocketsConfig.socketRollCountByItemType = null;
		AddSocketsConfig.socketRollChanceByItem = null;
	}
}