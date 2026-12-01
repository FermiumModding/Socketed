package socketed.common.command;

import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.MathHelper;
import socketed.api.common.capabilities.socketable.CapabilitySocketableHandler;
import socketed.api.common.capabilities.socketable.ICapabilitySocketable;
import socketed.api.socket.GenericSocket;
import socketed.api.socket.TieredSocket;
import socketed.client.SocketedClient;
import socketed.common.config.JsonEditorStorage;
import socketed.common.config.SocketedConfig;
import socketed.platform.Services;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public abstract class SocketCommandLogic {

    public static final String GENERIC = "generic";
    public static final String TIERED = "tiered";
    public static final List<String> SOCKET_TYPES = Arrays.asList(TIERED, GENERIC);

    public static String add(ItemStack stack, String type, @Nullable Integer tierArg) throws SocketCommandException {
        ICapabilitySocketable cap = getSockets(stack);
        int previousCount = cap.getSocketCount();
        int tier = clampTier(tierArg);
        cap.addSocket(createSocket(type, tier));
        if(cap.getSocketCount() == previousCount) throw new SocketCommandException("Socket could not be added to this item");
        return GENERIC.equals(type) ? "Added generic socket" : "Added tier " + tier + " socket";
    }

    public static String replace(ItemStack stack, int index, String type, @Nullable Integer tierArg) throws SocketCommandException {
        ICapabilitySocketable cap = getSockets(stack);
        getSocket(cap, index);
        int tier = clampTier(tierArg);
        cap.replaceSocketAt(createSocket(type, tier), index);
        return GENERIC.equals(type) ? "Replaced index " + index + " with generic socket" : "Replaced index " + index + " with tier " + tier + " socket";
    }

    public static String toggleLocked(ItemStack stack, int index) throws SocketCommandException {
        ICapabilitySocketable cap = getSockets(stack);
        GenericSocket socket = getSocket(cap, index);
        socket.setLocked(!socket.isLocked());
        cap.setCachedNBT(null); //mark dirty
        return "Toggled locked at index " + index;
    }

    public static String toggleDisabled(ItemStack stack, int index) throws SocketCommandException {
        ICapabilitySocketable cap = getSockets(stack);
        GenericSocket socket = getSocket(cap, index);
        socket.setDisabled(!socket.isDisabled());
        cap.setCachedNBT(null); //mark dirty
        return "Toggled disabled at index " + index;
    }

    /**
     * @return the reason the editor can't be opened, or null if it can
     */
    @Nullable
    public static String getEditorUnavailableReason(MinecraftServer server) {
        if(!Services.PLATFORM.isPhysicalClient() || !SocketedClient.isPrivateSingleplayer(server)) {
            return "The Socketed editor can only be used in singleplayer";
        }
        if(SocketedConfig.onlyUseDefaults()) {
            return "Only Use Default Effects is enabled in the Socketed config, disable it to use the editor";
        }
        return null;
    }

    public static void openEditor() {
        SocketedClient.openEditor(JsonEditorStorage.readAll(false), JsonEditorStorage.readAll(true));
    }

    public static boolean isSocketable(ItemStack stack) {
        return stack.getCapability(CapabilitySocketableHandler.CAP_SOCKETABLE, null) != null;
    }

    public static List<Integer> getTierSuggestions() {
        return IntStream.rangeClosed(0, SocketedConfig.maxSocketTier()).boxed().collect(Collectors.toList());
    }

    public static List<Integer> getIndexSuggestions(ItemStack stack) {
        ICapabilitySocketable cap = stack.getCapability(CapabilitySocketableHandler.CAP_SOCKETABLE, null);
        if(cap == null) return Collections.emptyList();
        return IntStream.range(0, cap.getSockets().size()).boxed().collect(Collectors.toList());
    }

    private static ICapabilitySocketable getSockets(ItemStack stack) throws SocketCommandException {
        ICapabilitySocketable cap = stack.getCapability(CapabilitySocketableHandler.CAP_SOCKETABLE, null);
        if(cap == null) throw new SocketCommandException("Invalid command usage, Item not Socketable");
        return cap;
    }

    private static GenericSocket getSocket(ICapabilitySocketable cap, int index) throws SocketCommandException {
        GenericSocket socket = cap.getSocketAt(index);
        if(socket == null) throw new SocketCommandException("Invalid command usage, specified index has no socket");
        return socket;
    }

    private static int clampTier(@Nullable Integer tier) {
        return tier == null ? 0 : MathHelper.clamp(tier, 0, SocketedConfig.maxSocketTier());
    }

    private static GenericSocket createSocket(String type, int tier) throws SocketCommandException {
        if(GENERIC.equals(type)) return new GenericSocket();
        if(TIERED.equals(type)) return new TieredSocket(tier);
        throw new SocketCommandException("Invalid command usage, must specify socket type <generic/tiered>");
    }
}
