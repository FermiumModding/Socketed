package socketed.common.init;

import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import socketed.common.config.SocketedConfig;
import socketed.common.item.ItemSocketGeneric;
import socketed.common.item.ItemSocketTier;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

public class ModItems {

    private static final List<RegistryEntry<? extends Item>> ITEMS = new ArrayList<>();
    private static final List<RegistryEntry<? extends ItemSocketGeneric>> SOCKET_ITEMS = new ArrayList<>();

    static {
        if(SocketedConfig.registerSocketItems()) {
            SOCKET_ITEMS.add(register("socket_generic", () -> new ItemSocketGeneric("socket_generic")));
            for(int i = 0; i <= SocketedConfig.maxSocketTier(); i++) {
                String name = "socket_tier_" + i;
                int tier = i;
                SOCKET_ITEMS.add(register(name, () -> new ItemSocketTier(name, tier)));
            }
        }
    }

    public static final RegistryEntry<Item> SOCKET_BENCH = register("socket_bench", () -> new ItemBlock(ModBlocks.SOCKETING_BENCH.get()).setTranslationKey("socket_bench"));

    private static <T extends Item> RegistryEntry<T> register(String name, Supplier<T> factory) {
        RegistryEntry<T> entry = new RegistryEntry<>(name, factory);
        ITEMS.add(entry);
        return entry;
    }

    public static List<RegistryEntry<? extends Item>> getEntries() {
        return Collections.unmodifiableList(ITEMS);
    }

    public static List<ItemSocketGeneric> getSocketItems() {
        List<ItemSocketGeneric> items = new ArrayList<>();
        for(RegistryEntry<? extends ItemSocketGeneric> entry : SOCKET_ITEMS) items.add(entry.get());
        return items;
    }
}
