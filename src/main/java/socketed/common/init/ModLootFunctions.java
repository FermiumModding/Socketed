package socketed.common.init;

import net.minecraft.world.storage.loot.functions.LootFunction;
import socketed.common.loot.LootFunctionAddSocketsRandomly;
import socketed.common.loot.LootFunctionSetSockets;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ModLootFunctions {

    private static final List<RegistryEntry<? extends LootFunction.Serializer<?>>> LOOT_FUNCTIONS = new ArrayList<>();

    static {
        LOOT_FUNCTIONS.add(new RegistryEntry<>("set_sockets", LootFunctionSetSockets.Serializer::new));
        LOOT_FUNCTIONS.add(new RegistryEntry<>("socket_randomly", LootFunctionAddSocketsRandomly.Serializer::new));
    }

    public static List<RegistryEntry<? extends LootFunction.Serializer<?>>> getEntries() {
        return Collections.unmodifiableList(LOOT_FUNCTIONS);
    }
}
