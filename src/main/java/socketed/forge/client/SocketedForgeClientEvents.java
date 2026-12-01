package socketed.forge.client;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.text.ITextComponent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import socketed.SocketedCommon;
import socketed.client.handlers.TooltipHandler;

import java.util.List;

@SideOnly(Side.CLIENT)
@Mod.EventBusSubscriber(modid = SocketedCommon.MODID, value = Side.CLIENT)
public class SocketedForgeClientEvents {

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onItemTooltip(ItemTooltipEvent event) {
        List<ITextComponent> lines = TooltipHandler.getTooltips(event.getItemStack(), GuiScreen.isShiftKeyDown());
        if(lines.isEmpty()) return;

        List<String> tooltip = event.getToolTip();
        int index = TooltipHandler.findInsertIndex(event.getItemStack(), tooltip);
        for(ITextComponent line : lines) {
            if(index < 0 || index >= tooltip.size()) tooltip.add(line.getFormattedText());
            else tooltip.add(index++, line.getFormattedText());
        }
    }
}
