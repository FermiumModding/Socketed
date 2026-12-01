package socketed.api.common.socketable;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import socketed.SocketedCommon;
import socketed.api.util.SocketedUtil;

import javax.annotation.Nullable;

public abstract class SocketableHandler {

    public static final String TAG_KEY = "Socketed";
    private static final String LEGACY_CAPABILITY_KEY = SocketedCommon.MODID + ":socketable";

    /**
     * Sockets are stored in the ItemStack's tag and parsed on first access, the parsed result is cached on the ItemStack
     * until its socket tag is replaced, such as by a sync from the server
     * @return the sockets of the given ItemStack, or null if it can not have sockets
     */
    @Nullable
    public static ISocketable get(ItemStack stack) {
        if(stack.isEmpty() || stack.getMaxStackSize() != 1) return null;
        if(!SocketedUtil.canStackHaveSockets(stack)) return null;

        NBTTagCompound tag = stack.getTagCompound();
        NBTTagCompound source = tag != null && tag.hasKey(TAG_KEY, 10) ? tag.getCompoundTag(TAG_KEY) : null;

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

    private static NBTTagCompound getSocketTag(ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();
        return tag != null && tag.hasKey(TAG_KEY, 10) ? tag.getCompoundTag(TAG_KEY) : new NBTTagCompound();
    }

    static void setCached(ItemStack stack, Socketable socketable, @Nullable NBTTagCompound source) {
        ((ISocketableHolder)(Object)stack).socketed$setSocketable(socketable, source);
    }

    /**
     * Moves sockets saved by older versions as a Forge capability into the ItemStack's tag
     * @param stackNBT the full saved ItemStack NBT, including ForgeCaps
     */
    public static void migrateLegacyCapability(ItemStack stack, NBTTagCompound stackNBT) {
        if(!stackNBT.hasKey("ForgeCaps", 10)) return;
        NBTTagCompound caps = stackNBT.getCompoundTag("ForgeCaps");
        if(!caps.hasKey(LEGACY_CAPABILITY_KEY, 10)) return;
        NBTTagCompound legacy = caps.getCompoundTag(LEGACY_CAPABILITY_KEY);
        if(legacy.isEmpty()) return;

        NBTTagCompound tag = stack.getTagCompound();
        if(tag == null) {
            tag = new NBTTagCompound();
            stack.setTagCompound(tag);
        }
        if(!tag.hasKey(TAG_KEY, 10)) tag.setTag(TAG_KEY, legacy.copy());
    }
}
