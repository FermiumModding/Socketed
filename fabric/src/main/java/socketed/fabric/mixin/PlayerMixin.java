package socketed.fabric.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import socketed.common.SocketedHooks;
import socketed.fabric.event.FabricDamageHooks;

/**
 * Player overrides actuallyHurt and die without calling the LivingEntity implementations first
 */
@Mixin(Player.class)
public abstract class PlayerMixin {

    @WrapMethod(method = "actuallyHurt")
    private void socketed_fabricPlayer_actuallyHurt(DamageSource source, float amount, Operation<Void> original) {
        float modified = FabricDamageHooks.onHurt((LivingEntity)(Object)this, source, amount);
        if(modified <= 0.0F) return;
        original.call(source, modified);
    }

    @ModifyVariable(
            method = "actuallyHurt",
            at = @At(value = "LOAD", ordinal = 6),
            argsOnly = true
    )
    private float socketed_fabricPlayer_actuallyHurtDamage(float damage, DamageSource source, float amount) {
        return FabricDamageHooks.onDamaged((LivingEntity)(Object)this, source, damage);
    }

    @Inject(
            method = "die",
            at = @At("HEAD"),
            cancellable = true
    )
    private void socketed_fabricPlayer_die(DamageSource source, CallbackInfo ci) {
        if(FabricDamageHooks.onDeath((LivingEntity)(Object)this, source)) ci.cancel();
    }

    @Inject(
            method = "attack",
            at = @At("HEAD")
    )
    private void socketed_fabricPlayer_attack(Entity target, CallbackInfo ci) {
        SocketedHooks.onPlayerAttackEntity((Player)(Object)this);
    }
}