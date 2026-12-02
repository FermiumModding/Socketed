package socketed.common.init;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import socketed.common.block.BlockSocketing;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

public class ModBlocks {

    private static final List<RegistryEntry<? extends Block>> BLOCKS = new ArrayList<>();

    public static final RegistryEntry<BlockSocketing> SOCKETING_BENCH = register("socket_bench", () -> new BlockSocketing(BlockBehaviour.Properties.of()
            .mapColor(MapColor.WOOD)
            .instrument(NoteBlockInstrument.BASS)
            .strength(2.5F)
            .sound(SoundType.WOOD)
            .noOcclusion()));

    private static <T extends Block> RegistryEntry<T> register(String name, Supplier<T> factory) {
        RegistryEntry<T> entry = new RegistryEntry<>(name, factory);
        BLOCKS.add(entry);
        return entry;
    }

    public static List<RegistryEntry<? extends Block>> getEntries() {
        return Collections.unmodifiableList(BLOCKS);
    }
}
