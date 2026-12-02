package socketed.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import socketed.SocketedCommon;
import socketed.common.SocketedHooks;
import socketed.common.attributes.SocketedAttributes;
import socketed.common.command.AddSocketCommand;
import socketed.common.init.ModBlocks;
import socketed.common.init.ModItems;
import socketed.common.init.ModLootFunctions;
import socketed.common.init.ModMenus;
import socketed.common.init.ModRecipes;
import socketed.common.init.RegistryEntry;

import java.util.List;

public class SocketedFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        SocketedCommon.preInit();

        register(BuiltInRegistries.BLOCK, ModBlocks.getEntries());
        register(BuiltInRegistries.ITEM, ModItems.getEntries());
        register(BuiltInRegistries.MENU, ModMenus.getEntries());
        register(BuiltInRegistries.RECIPE_SERIALIZER, ModRecipes.getEntries());
        register(BuiltInRegistries.LOOT_FUNCTION_TYPE, ModLootFunctions.getEntries());
        register(BuiltInRegistries.ATTRIBUTE, SocketedAttributes.getEntries());

        AttributeSupplier.Builder playerAttributes = Player.createAttributes();
        for(Attribute attribute : SocketedAttributes.getAll()) playerAttributes.add(attribute);
        FabricDefaultAttributeRegistry.register(EntityType.PLAYER, playerAttributes);

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(entries -> entries.accept(ModItems.SOCKET_BENCH.get()));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS).register(entries -> {
            for(Item item : ModItems.getSocketItems()) entries.accept(item);
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> AddSocketCommand.register(dispatcher));

        ServerEntityEvents.EQUIPMENT_CHANGE.register((entity, slot, from, to) -> {
            if(entity instanceof Player) SocketedHooks.onEquipmentChanged((Player)entity, slot, from, to);
        });

        SocketedCommon.init();
        //Gems are loaded once every mod has registered its content, the client also loads them when it starts
        ServerLifecycleEvents.SERVER_STARTING.register(server -> SocketedCommon.postInit());
    }

    private static <T> void register(Registry<T> registry, List<? extends RegistryEntry<? extends T>> entries) {
        for(RegistryEntry<? extends T> entry : entries) {
            Registry.register(registry, entry.getId(), entry.create());
        }
    }
}