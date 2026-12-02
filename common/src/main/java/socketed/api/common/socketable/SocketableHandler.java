package socketed.api.common.socketable;

import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import socketed.api.util.SocketedUtil;

import javax.annotation.Nullable;

public abstract class SocketableHandler {

    public static final String TAG_KEY = "Socketed";

    /**
     * Sockets are stored in the ItemStack's tag and parsed on first access, the parsed result is cached on the ItemStack
     * until its socket tag is replaced, such as by a sync from the server
     * @return the sockets of the given ItemStack, or null if it can not have sockets
     */
    @Nullable
    public static ISocketable get(ItemStack stack) {
        if(stack.isEmpty() || stack.getMaxStackSize() != 1) return null;
        if(!SocketedUtil.canStackHaveSockets(stack)) return null;

        CompoundTag tag = stack.getTag();
        CompoundTag source = tag != null && tag.contains(TAG_KEY, 10) ? tag.getCompound(TAG_KEY) : null;

        ISocketableHolder holder = (ISocketableHolder)(Object)stack;
        Socketable cached = holder.socketed$getSocketable();
        if(cached != null && holder.socketed$getSocketableSource() == source) return cached;

        Socketable socketable = new Socketable(stack);
        holder.socketed$setSocketable(socketable, source);
        if(source != null) socketable.readFromNBT(source);
        return socketable;
    }

    /**
     * @return true if both ItemStacks can have sockets and have the same sockets, gems and gem combinations
     */
    public static boolean haveSameSockets(ItemStack stack1, ItemStack stack2) {
        ISocketable sockets1 = get(stack1);
        ISocketable sockets2 = get(stack2);
        if(sockets1 == null || sockets2 == null) return false;
        return getSocketTag(stack1).equals(getSocketTag(stack2));
    }

    private static CompoundTag getSocketTag(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains(TAG_KEY, 10) ? tag.getCompound(TAG_KEY) : new CompoundTag();
    }

    static void setCached(ItemStack stack, Socketable socketable, @Nullable CompoundTag source) {
        ((ISocketableHolder)(Object)stack).socketed$setSocketable(socketable, source);
    }
}