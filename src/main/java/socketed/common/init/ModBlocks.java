package socketed.common.init;

import net.minecraft.block.Block;
import socketed.common.block.BlockSocketing;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

public class ModBlocks {

    private static final List<RegistryEntry<? extends Block>> BLOCKS = new ArrayList<>();

    public static final RegistryEntry<BlockSocketing> SOCKETING_BENCH = register("socket_bench", () -> new BlockSocketing("socket_bench"));

    private static <T extends Block> RegistryEntry<T> register(String name, Supplier<T> factory) {
        RegistryEntry<T> entry = new RegistryEntry<>(name, factory);
        BLOCKS.add(entry);
        return entry;
    }

    public static List<RegistryEntry<? extends Block>> getEntries() {
        return Collections.unmodifiableList(BLOCKS);
    }
}
