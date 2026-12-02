package socketed.api.common.socketable;

import net.minecraft.nbt.CompoundTag;

import javax.annotation.Nullable;

/**
 * Implemented on ItemStack by mixin, use SocketableHandler.get instead of this directly
 */
public interface ISocketableHolder {

    @Nullable
    Socketable socketed$getSocketable();

    @Nullable
    CompoundTag socketed$getSocketableSource();

    void socketed$setSocketable(Socketable socketable, @Nullable CompoundTag source);
}
