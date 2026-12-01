package socketed.common.container;

import net.minecraft.item.ItemStack;
import socketed.api.common.capabilities.socketable.CapabilitySocketableHandler;
import socketed.api.common.capabilities.socketable.ICapabilitySocketable;
import socketed.api.socket.GenericSocket;
import socketed.api.socket.gem.GemInstance;

import java.util.ArrayList;
import java.util.List;

public abstract class SocketingLogic {

    public static final int CENTER_X = 80;
    public static final int CENTER_Y = 63;
    public static final double RADIUS = 45.;

    public static boolean isSocketable(ItemStack stack) {
        return stack.hasCapability(CapabilitySocketableHandler.CAP_SOCKETABLE, null);
    }

    public static int getSocketCount(ItemStack socketable) {
        if(socketable.isEmpty()) return 0;
        ICapabilitySocketable cap = socketable.getCapability(CapabilitySocketableHandler.CAP_SOCKETABLE, null);
        return cap == null ? 0 : cap.getSocketCount();
    }

    /**
     * @return the stacks of the gems in each socket of the socketable, empty for empty sockets
     */
    public static List<ItemStack> getGemStacks(ItemStack socketable) {
        List<ItemStack> stacks = new ArrayList<>();
        if(socketable.isEmpty()) return stacks;
        ICapabilitySocketable cap = socketable.getCapability(CapabilitySocketableHandler.CAP_SOCKETABLE, null);
        if(cap == null) return stacks;
        for(int i = 0; i < cap.getSocketCount(); i++) {
            GemInstance gem = cap.getGemAt(i);
            stacks.add(gem != null ? gem.getItemStack() : ItemStack.EMPTY);
        }
        return stacks;
    }

    /**
     * @return the {x, y} gui position of the slot for the given socket
     */
    public static int[] getSocketSlotPosition(int socketIndex, int socketCount) {
        double angleIncr = 2.0*Math.PI/Math.max(1, socketCount);
        int x = CENTER_X + (int)(RADIUS*Math.sin(socketIndex*angleIncr));
        int y = CENTER_Y - (int)(RADIUS*Math.cos(socketIndex*angleIncr));
        return new int[]{x, y};
    }

    public static boolean canInsertGem(ItemStack socketable, int socketIndex, ItemStack gemStack) {
        if(socketable.isEmpty()) return false;

        ICapabilitySocketable cap = socketable.getCapability(CapabilitySocketableHandler.CAP_SOCKETABLE, null);
        if(cap == null) return false;
        if(cap.getSocketCount() <= socketIndex) return false;

        GenericSocket socket = cap.getSocketAt(socketIndex);
        if(socket != null) {
            //Creating a new instance isn't the best for performance but better safe than sorry for using GemType check here
            GemInstance gem = new GemInstance(gemStack);
            if(gem.validate() && gem.getGemType().hasEffectsForStack(socketable)) {
                return socket.acceptsGem(gem, false) && cap.isUnderGemTypeCap(gem.getGemType(), socketIndex);
            }
        }
        return false;
    }

    public static boolean canRemoveGem(ItemStack socketable, int socketIndex) {
        if(socketable.isEmpty()) return false;

        ICapabilitySocketable cap = socketable.getCapability(CapabilitySocketableHandler.CAP_SOCKETABLE, null);
        if(cap == null) return false;

        GenericSocket socket = cap.getSocketAt(socketIndex);
        return socket != null && !socket.isLocked();
    }

    /**
     * Applies the contents of a gem slot to the socketable, removing the gem if the stack is empty
     * Replace/Remove results are ignored, canInsertGem/canRemoveGem should be checked before this
     */
    public static void applyGemSlot(ItemStack socketable, int socketIndex, ItemStack gemStack) {
        if(socketable.isEmpty()) return;
        ICapabilitySocketable cap = socketable.getCapability(CapabilitySocketableHandler.CAP_SOCKETABLE, null);
        if(cap == null) return;
        if(!gemStack.isEmpty()) {
            GemInstance current = cap.getGemAt(socketIndex);
            if(current == null || !ItemStack.areItemsEqual(current.getItemStack(), gemStack)) {
                GemInstance gem = new GemInstance(gemStack);
                if(gem.validate()) cap.replaceGemAt(gem, socketIndex);
            }
        }
        else cap.removeGemAt(socketIndex);
    }
}
