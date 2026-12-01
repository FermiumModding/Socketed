package socketed.forge.client;

import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import socketed.SocketedCommon;
import socketed.client.handlers.TooltipHandler;

@SideOnly(Side.CLIENT)
@Mod.EventBusSubscriber(modid = SocketedCommon.MODID, value = Side.CLIENT)
public class SocketedForgeClientEvents {

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onItemTooltip(ItemTooltipEvent event) {
        TooltipHandler.addTooltips(event.getItemStack(), event.getToolTip());
    }
}
