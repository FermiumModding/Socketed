package socketed.forge;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.storage.loot.functions.LootFunction;
import net.minecraft.world.storage.loot.functions.LootFunctionManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.IForgeRegistryEntry;
import socketed.common.command.AddSocketCommand;
import socketed.common.compat.CompatUtil;
import socketed.SocketedCommon;
import socketed.forge.compat.FirstAidCompat;
import socketed.forge.compat.RLCombatCompat;
import socketed.forge.container.GuiHandlerSocketing;
import socketed.common.init.ModBlocks;
import socketed.common.init.ModItems;
import socketed.common.init.ModRecipes;
import socketed.common.init.ModLootFunctions;
import socketed.common.init.RegistryEntry;

import java.util.List;

@Mod(modid = SocketedCommon.MODID, name = SocketedCommon.MODNAME, version = SocketedCommon.VERSION)
public class SocketedForge {

    @Mod.Instance(SocketedCommon.MODID)
    public static SocketedForge instance;

    @Mod.EventHandler
    public static void preInit(FMLPreInitializationEvent event) {
        SocketedCommon.preInit();


        for(RegistryEntry<? extends LootFunction.Serializer<?>> entry : ModLootFunctions.getEntries()) {
            LootFunctionManager.registerFunction(entry.create());
        }

        NetworkRegistry.INSTANCE.registerGuiHandler(instance, new GuiHandlerSocketing());

        if(CompatUtil.firstaid.isLoaded()) MinecraftForge.EVENT_BUS.register(FirstAidCompat.class);
        if(CompatUtil.rlcombat.isLoaded()) MinecraftForge.EVENT_BUS.register(RLCombatCompat.class);
    }
    
    @Mod.EventHandler
    public static void init(FMLInitializationEvent event) {
        SocketedCommon.init();
    }

    @Mod.EventHandler
    public static void postInit(FMLPostInitializationEvent event) {
        SocketedCommon.postInit();
    }
    
    @Mod.EventHandler
    public static void serverInit(FMLServerStartingEvent event) {
        event.registerServerCommand(new AddSocketCommand());
    }

    @Mod.EventBusSubscriber
    public static class RegistrationHandler {

        @SubscribeEvent
        public static void registerItems(RegistryEvent.Register<Item> event) {
            register(event.getRegistry(), ModItems.getEntries());
        }

        @SubscribeEvent
        public static void registerBlocks(RegistryEvent.Register<Block> event) {
            register(event.getRegistry(), ModBlocks.getEntries());
        }

        @SubscribeEvent
        public static void registerRecipes(RegistryEvent.Register<IRecipe> event) {
            register(event.getRegistry(), ModRecipes.getEntries());
        }

        private static <T extends IForgeRegistryEntry<T>> void register(IForgeRegistry<T> registry, List<? extends RegistryEntry<? extends T>> entries) {
            for(RegistryEntry<? extends T> entry : entries) {
                T object = entry.create();
                object.setRegistryName(entry.getId());
                registry.register(object);
            }
        }

        @SubscribeEvent
        public static void onMissingBlocks(RegistryEvent.MissingMappings<Block> event) {
            for(RegistryEvent.MissingMappings.Mapping<Block> map : event.getMappings()) {
                if(map.key.getPath().equals("socket_block"))
                    map.remap(ModBlocks.SOCKETING_BENCH.get());
            }
        }

        @SubscribeEvent
        public static void onMissingItems(RegistryEvent.MissingMappings<Item> event) {
            for(RegistryEvent.MissingMappings.Mapping<Item> map : event.getMappings()) {
                if(map.key.getPath().equals("socket_block"))
                    map.remap(ModItems.SOCKET_BENCH.get());
            }
        }
    }
}