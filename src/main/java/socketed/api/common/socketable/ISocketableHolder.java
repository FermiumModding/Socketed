package socketed.api.common.socketable;

import net.minecraft.nbt.NBTTagCompound;

import javax.annotation.Nullable;

/**
 * Implemented on ItemStack by mixin, use SocketableHandler.get instead of this directly
 */
public interface ISocketableHolder {

    @Nullable
    Socketable socketed$getSocketable();

    @Nullable
    NBTTagCompound socketed$getSocketableSource();

    void socketed$setSocketable(Socketable socketable, @Nullable NBTTagCompound source);
}
