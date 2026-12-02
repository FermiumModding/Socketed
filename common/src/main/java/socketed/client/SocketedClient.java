package socketed.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.MinecraftServer;
import socketed.client.gui.editor.GuiSocketedEditor;

import java.util.Map;

/**
 * Client only functionality called from common code
 * Only reference this class after checking Services.PLATFORM.isPhysicalClient()
 */
public class SocketedClient {

    public static boolean isPrivateSingleplayer(MinecraftServer server) {
        return server instanceof IntegratedServer && !((IntegratedServer)server).isPublished();
    }

    public static void openEditor(Map<String, String> gemTypes, Map<String, String> gemCombinations) {
        Minecraft.getInstance().execute(() -> Minecraft.getInstance().setScreen(new GuiSocketedEditor(gemTypes, gemCombinations)));
    }
}
