package socketed.mixin.vanilla;

import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import socketed.api.util.SocketedUtil;
import socketed.common.loot.DefaultSocketsGenerator;

@Mixin(Mob.class)
public abstract class MobMixin {

	/**
	 * In Vanilla, populateDefaultEquipmentEnchantments is called right after populateDefaultEquipmentSlots when finalizing spawns
	 * Multiple classes override populateDefaultEquipmentSlots, making it more difficult to use
	 */
	@Inject(
			method = "populateDefaultEquipmentEnchantments",
			at = @At("RETURN")
	)
	private void socketed_vanillaMob_populateDefaultEquipmentEnchantments(RandomSource random, DifficultyInstance difficulty, CallbackInfo ci) {
		Mob entity = (Mob)(Object)this;
		SocketedUtil.addSocketsToStack(entity.getMainHandItem(), DefaultSocketsGenerator.SocketedItemCreationContext.MOB_DROP);
		for(EquipmentSlot slot : EquipmentSlot.values()) {
			if(slot.getType() == EquipmentSlot.Type.ARMOR) {
				SocketedUtil.addSocketsToStack(entity.getItemBySlot(slot), DefaultSocketsGenerator.SocketedItemCreationContext.MOB_DROP);
			}
		}
	}
}