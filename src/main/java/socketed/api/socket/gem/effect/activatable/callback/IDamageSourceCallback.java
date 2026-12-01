package socketed.api.socket.gem.effect.activatable.callback;

import net.minecraft.util.DamageSource;

import javax.annotation.Nullable;

public interface IDamageSourceCallback {

    @Nullable
    DamageSource getSource();
}
