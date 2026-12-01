package socketed.forge.client;

import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import socketed.SocketedCommon;
import socketed.common.init.ModItems;
import socketed.common.item.ItemSocketGeneric;

@SideOnly(Side.CLIENT)
@Mod.EventBusSubscriber(modid = SocketedCommon.MODID, value = Side.CLIENT)
public class ModelRegistrationHandler {

    @SubscribeEvent
    public static void registerItemModels(ModelRegistryEvent event) {
        for(ItemSocketGeneric socket : ModItems.getSocketItems()) {
            registerItemModel(socket);
        }
        registerItemModel(ModItems.SOCKET_BENCH.get());
    }

    private static void registerItemModel(Item item) {
        ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(item.getRegistryName(), "inventory"));
    }
}
