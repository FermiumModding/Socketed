package socketed.forge.client;

import me.shedaniel.autoconfig.AutoConfig;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import socketed.client.gui.GuiSocketing;
import socketed.client.handlers.TooltipHandler;
import socketed.common.config.SocketedConfigData;
import socketed.common.init.ModMenus;

import java.util.List;

public class SocketedForgeClient {

    public static void init(IEventBus modBus) {
        modBus.addListener(SocketedForgeClient::onClientSetup);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, SocketedForgeClient::onItemTooltip);
        ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> AutoConfig.getConfigScreen(SocketedConfigData.class, parent).get()));
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> MenuScreens.register(ModMenus.SOCKETING.get(), GuiSocketing::new));
    }

    private static void onItemTooltip(ItemTooltipEvent event) {
        List<Component> lines = TooltipHandler.getTooltips(event.getItemStack(), Screen.hasShiftDown());
        if(lines.isEmpty()) return;

        List<Component> tooltip = event.getToolTip();
        int index = TooltipHandler.findInsertIndex(event.getItemStack(), tooltip);
        for(Component line : lines) {
            if(index < 0 || index >= tooltip.size()) tooltip.add(line);
            else tooltip.add(index++, line);
        }
    }
}
