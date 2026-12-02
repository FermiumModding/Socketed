package socketed.common.init;

import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import socketed.common.loot.LootFunctionAddSocketsRandomly;
import socketed.common.loot.LootFunctionSetSockets;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ModLootFunctions {

    private static final List<RegistryEntry<LootItemFunctionType>> LOOT_FUNCTIONS = new ArrayList<>();

    public static final RegistryEntry<LootItemFunctionType> SET_SOCKETS = register("set_sockets", new RegistryEntry<>("set_sockets", () -> new LootItemFunctionType(new LootFunctionSetSockets.Serializer())));
    public static final RegistryEntry<LootItemFunctionType> SOCKET_RANDOMLY = register("socket_randomly", new RegistryEntry<>("socket_randomly", () -> new LootItemFunctionType(new LootFunctionAddSocketsRandomly.Serializer())));

    private static RegistryEntry<LootItemFunctionType> register(String name, RegistryEntry<LootItemFunctionType> entry) {
        LOOT_FUNCTIONS.add(entry);
        return entry;
    }

    public static List<RegistryEntry<LootItemFunctionType>> getEntries() {
        return Collections.unmodifiableList(LOOT_FUNCTIONS);
    }
}
