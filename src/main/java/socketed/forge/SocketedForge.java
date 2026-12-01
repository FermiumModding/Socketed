package socketed.forge;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.crafting.IRecipe;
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
import socketed.api.common.capabilities.effectscache.CapabilityEffectsCacheHandler;
import socketed.api.common.capabilities.socketable.CapabilitySocketableHandler;
import socketed.common.command.AddSocketCommand;
import socketed.common.compat.CompatUtil;
import socketed.SocketedCommon;
import socketed.forge.compat.FirstAidCompat;
import socketed.forge.compat.RLCombatCompat;
import socketed.forge.container.GuiHandlerSocketing;
import socketed.common.init.ModBlocks;
import socketed.common.init.ModItems;
import socketed.common.init.ModRecipes;
import socketed.common.loot.LootFunctionAddSocketsRandomly;
import socketed.common.loot.LootFunctionSetSockets;

@Mod(modid = SocketedCommon.MODID, name = SocketedCommon.MODNAME, version = SocketedCommon.VERSION)
public class SocketedForge {

    @Mod.Instance(SocketedCommon.MODID)
    public static SocketedForge instance;

    @Mod.EventHandler
    public static void preInit(FMLPreInitializationEvent event) {
        SocketedCommon.preInit();

        CapabilitySocketableHandler.registerCapability();
        CapabilityEffectsCacheHandler.registerCapability();

        LootFunctionManager.registerFunction(new LootFunctionSetSockets.Serializer());
        LootFunctionManager.registerFunction(new LootFunctionAddSocketsRandomly.Serializer());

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
            ModItems.registerItems(event.getRegistry());
        }

        @SubscribeEvent
        public static void registerBlocks(RegistryEvent.Register<Block> event) {
            ModBlocks.registerBlocks(event.getRegistry());
        }

        @SubscribeEvent
        public static void registerRecipes(RegistryEvent.Register<IRecipe> event) {
            ModRecipes.registerRecipes(event.getRegistry());
        }

        @SubscribeEvent
        public static void onMissingBlocks(RegistryEvent.MissingMappings<Block> event) {
            for(RegistryEvent.MissingMappings.Mapping<Block> map : event.getMappings()) {
                if(map.key.getPath().equals("socket_block"))
                    map.remap(ModBlocks.SOCKETING_BENCH);
            }
        }

        @SubscribeEvent
        public static void onMissingItems(RegistryEvent.MissingMappings<Item> event) {
            for(RegistryEvent.MissingMappings.Mapping<Item> map : event.getMappings()) {
                if(map.key.getPath().equals("socket_block"))
                    map.remap(ModItems.ITEM_SOCKET_BENCH);
            }
        }
    }
}