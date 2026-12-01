package socketed.client;

import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import socketed.client.gui.editor.GuiSocketedEditor;

import java.util.Map;

/**
 * Client only functionality called from common code
 * Only reference this class after checking Services.PLATFORM.isPhysicalClient()
 */
@SideOnly(Side.CLIENT)
public class SocketedClient {

    public static boolean isPrivateSingleplayer(MinecraftServer server) {
        return server instanceof IntegratedServer && !((IntegratedServer)server).getPublic();
    }

    public static void openEditor(Map<String, String> gemTypes, Map<String, String> gemCombinations) {
        Minecraft.getMinecraft().addScheduledTask(() -> Minecraft.getMinecraft().displayGuiScreen(new GuiSocketedEditor(gemTypes, gemCombinations)));
    }
}
