package socketed.common.init;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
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
            SOCKET_ITEMS.add(register("socket_generic", () -> new ItemSocketGeneric(new Item.Properties().stacksTo(1))));
            for(int i = 0; i <= SocketedConfig.maxSocketTier(); i++) {
                int tier = i;
                SOCKET_ITEMS.add(register("socket_tier_" + i, () -> new ItemSocketTier(new Item.Properties().stacksTo(1), tier)));
            }
        }
    }

    public static final RegistryEntry<Item> SOCKET_BENCH = register("socket_bench", () -> new BlockItem(ModBlocks.SOCKETING_BENCH.get(), new Item.Properties()));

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
