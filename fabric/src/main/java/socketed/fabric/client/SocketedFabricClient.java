package socketed.fabric.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import socketed.SocketedCommon;
import socketed.client.gui.GuiSocketing;
import socketed.client.handlers.TooltipHandler;
import socketed.common.init.ModBlocks;
import socketed.common.init.ModMenus;

import java.util.List;

public class SocketedFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        MenuScreens.register(ModMenus.SOCKETING.get(), GuiSocketing::new);
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.SOCKETING_BENCH.get(), RenderType.cutout());

        ItemTooltipCallback.EVENT.register((stack, context, tooltip) -> {
            List<Component> lines = TooltipHandler.getTooltips(stack, Screen.hasShiftDown());
            if(lines.isEmpty()) return;
            int index = TooltipHandler.findInsertIndex(stack, tooltip);
            for(Component line : lines) {
                if(index < 0 || index >= tooltip.size()) tooltip.add(line);
                else tooltip.add(index++, line);
            }
        });

        ClientLifecycleEvents.CLIENT_STARTED.register(client -> SocketedCommon.postInit());
    }
}