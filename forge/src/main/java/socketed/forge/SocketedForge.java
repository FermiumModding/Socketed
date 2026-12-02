package socketed.forge;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.RegisterEvent;
import socketed.SocketedCommon;
import socketed.common.attributes.SocketedAttributes;
import socketed.common.command.AddSocketCommand;
import socketed.common.init.ModBlocks;
import socketed.common.init.ModItems;
import socketed.common.init.ModLootFunctions;
import socketed.common.init.ModMenus;
import socketed.common.init.ModRecipes;
import socketed.common.init.RegistryEntry;
import socketed.forge.client.SocketedForgeClient;
import socketed.forge.event.SocketedForgeEvents;

import java.util.List;

@Mod(SocketedCommon.MODID)
public class SocketedForge {

    public SocketedForge() {
        SocketedCommon.preInit();

        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(SocketedForge::onRegister);
        modBus.addListener(SocketedForge::onCommonSetup);
        modBus.addListener(SocketedForge::onAttributeModification);
        modBus.addListener(SocketedForge::onBuildCreativeTabs);

        MinecraftForge.EVENT_BUS.register(SocketedForgeEvents.class);
        MinecraftForge.EVENT_BUS.addListener(SocketedForge::onRegisterCommands);

        if(FMLEnvironment.dist.isClient()) SocketedForgeClient.init(modBus);
    }

    private static void onRegister(RegisterEvent event) {
        register(event, Registries.BLOCK, ModBlocks.getEntries());
        register(event, Registries.ITEM, ModItems.getEntries());
        register(event, Registries.MENU, ModMenus.getEntries());
        register(event, Registries.RECIPE_SERIALIZER, ModRecipes.getEntries());
        register(event, Registries.LOOT_FUNCTION_TYPE, ModLootFunctions.getEntries());
        register(event, Registries.ATTRIBUTE, SocketedAttributes.getEntries());
    }

    private static <T> void register(RegisterEvent event, ResourceKey<? extends Registry<T>> key, List<? extends RegistryEntry<? extends T>> entries) {
        event.register(key, helper -> {
            for(RegistryEntry<? extends T> entry : entries) {
                helper.register(entry.getId(), entry.create());
            }
        });
    }

    private static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(SocketedCommon::postInit);
    }

    private static void onAttributeModification(EntityAttributeModificationEvent event) {
        for(Attribute attribute : SocketedAttributes.getAll()) {
            if(!event.has(EntityType.PLAYER, attribute)) event.add(EntityType.PLAYER, attribute);
        }
    }

    private static void onBuildCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if(event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(ModItems.SOCKET_BENCH.get());
        }
        else if(event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            for(Item item : ModItems.getSocketItems()) event.accept(item);
        }
    }

    private static void onRegisterCommands(RegisterCommandsEvent event) {
        AddSocketCommand.register(event.getDispatcher());
    }
}