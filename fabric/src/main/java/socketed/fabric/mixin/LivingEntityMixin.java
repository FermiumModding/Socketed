package socketed.fabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import socketed.fabric.event.FabricDamageHooks;

import javax.annotation.Nullable;

/**
 * Equivalents to the Forge living events that Socketed uses
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Shadow @Nullable protected Player lastHurtByPlayer;

    @Inject(
            method = "hurt",
            at = @At("HEAD"),
            cancellable = true
    )
    private void socketed_fabricLivingEntity_hurt(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if(FabricDamageHooks.onAttacked((LivingEntity)(Object)this, source, amount)) cir.setReturnValue(false);
    }

    @WrapMethod(method = "actuallyHurt")
    private void socketed_fabricLivingEntity_actuallyHurt(DamageSource source, float amount, Operation<Void> original) {
        float modified = FabricDamageHooks.onHurt((LivingEntity)(Object)this, source, amount);
        if(modified <= 0.0F) return;
        original.call(source, modified);
    }

    /**
     * Modifies the damage after armor, potion and absorption reductions, before it is applied
     */
    @ModifyVariable(
            method = "actuallyHurt",
            at = @At(value = "LOAD", ordinal = 6),
            argsOnly = true
    )
    private float socketed_fabricLivingEntity_actuallyHurtDamage(float damage, DamageSource source, float amount) {
        return FabricDamageHooks.onDamaged((LivingEntity)(Object)this, source, damage);
    }

    @Inject(
            method = "die",
            at = @At("HEAD"),
            cancellable = true
    )
    private void socketed_fabricLivingEntity_die(DamageSource source, CallbackInfo ci) {
        //ServerPlayer overrides die without calling super and is handled by ServerPlayerMixin
        if((Object)this instanceof Player) return;
        if(FabricDamageHooks.onDeath((LivingEntity)(Object)this, source)) ci.cancel();
    }

    @Inject(
            method = "tick",
            at = @At("HEAD")
    )
    private void socketed_fabricLivingEntity_tick(CallbackInfo ci) {
        if((Object)this instanceof Player) FabricDamageHooks.onPlayerTick((Player)(Object)this);
    }

    @ModifyExpressionValue(
            method = "dropExperience",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getExperienceReward()I")
    )
    private int socketed_fabricLivingEntity_dropExperience(int original) {
        return FabricDamageHooks.onExperienceDrop(this.lastHurtByPlayer, (LivingEntity)(Object)this, original);
    }
}