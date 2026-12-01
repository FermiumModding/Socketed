package socketed.common.init;

import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.registries.IForgeRegistry;
import socketed.SocketedCommon;
import socketed.common.config.SocketedConfig;
import socketed.common.item.ItemSocketGeneric;
import socketed.common.item.ItemSocketTier;


import java.util.ArrayList;
import java.util.List;

public class ModItems {
    

    public static Item ITEM_SOCKET_BENCH;
    public static final List<ItemSocketGeneric> socketItems = new ArrayList<>();

    static {
        if(SocketedConfig.registerSocketItems()) {
            socketItems.add(new ItemSocketGeneric("socket_generic"));
            for(int i = 0; i <= SocketedConfig.maxSocketTier(); i++) {
                socketItems.add(new ItemSocketTier("socket_tier_" + i, i));
            }
        }
    }
    
    public static void registerItems(IForgeRegistry<Item> registry) {

        for(ItemSocketGeneric socket : socketItems) {
            registry.register(socket);
        }
        ITEM_SOCKET_BENCH = new ItemBlock(ModBlocks.SOCKETING_BENCH).setRegistryName(SocketedCommon.MODID, "socket_bench").setTranslationKey("socket_bench");
        registry.register(ITEM_SOCKET_BENCH);
    }
}