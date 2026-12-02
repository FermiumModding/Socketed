package socketed.fabric.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import socketed.fabric.event.FabricDamageHooks;

/**
 * ServerPlayer overrides die without calling Player or LivingEntity die
 */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {

    @Inject(
            method = "die",
            at = @At("HEAD"),
            cancellable = true
    )
    private void socketed_fabricServerPlayer_die(DamageSource source, CallbackInfo ci) {
        if(FabricDamageHooks.onDeath((LivingEntity)(Object)this, source)) ci.cancel();
    }
}
