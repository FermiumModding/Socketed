package socketed.common.recipe;

import net.minecraft.item.ItemStack;
import socketed.api.common.capabilities.socketable.CapabilitySocketableHandler;
import socketed.api.common.capabilities.socketable.ICapabilitySocketable;
import socketed.api.socket.GenericSocket;
import socketed.common.config.SocketedConfig;
import socketed.common.item.ItemSocketGeneric;

import javax.annotation.Nullable;
import java.util.List;

public abstract class SocketAddRecipeLogic {

    /**
     * @return {socketable index, socket item index} in the given crafting grid contents, or null if they are not a valid recipe
     */
    @Nullable
    public static int[] findInputs(List<ItemStack> stacks) {
        int numStacks = 0;
        int itemSlot = -1;
        int socketSlot = -1;

        for(int i = 0; i < stacks.size(); i++) {
            ItemStack itemStack = stacks.get(i);
            if(itemStack.isEmpty()) continue;
            numStacks++;
            if(numStacks > 2) return null;

            if(itemStack.getItem() instanceof ItemSocketGeneric) socketSlot = i;
            else if(itemStack.getMaxStackSize() == 1) {
                ICapabilitySocketable cap = itemStack.getCapability(CapabilitySocketableHandler.CAP_SOCKETABLE, null);
                boolean locked = SocketedConfig.enchantmentLock() && itemStack.isItemEnchanted();
                if(cap != null && !locked && cap.getSocketCount() < SocketedConfig.maxSockets()) itemSlot = i;
                else return null;
            }
            else return null;
        }
        if(numStacks != 2) return null;
        return (itemSlot != -1 && socketSlot != -1) ? new int[]{itemSlot, socketSlot} : null;
    }

    /**
     * @return a copy of the socketable with the socket from the socket item added, or empty if invalid
     */
    public static ItemStack craft(ItemStack socketable, ItemStack socketItemStack) {
        ItemStack output = socketable.copy();
        ICapabilitySocketable cap = output.getCapability(CapabilitySocketableHandler.CAP_SOCKETABLE, null);
        //Check not needed, but for sanity
        if(cap == null) return ItemStack.EMPTY;

        //Check not needed, but for sanity
        if(!(socketItemStack.getItem() instanceof ItemSocketGeneric)) return ItemStack.EMPTY;
        GenericSocket newSocket = ((ItemSocketGeneric)socketItemStack.getItem()).getNewSocket();

        cap.addSocket(newSocket);
        return output;
    }
}
