package socketed.common.socket.gem.effect.activatable.target;

import com.google.gson.annotations.SerializedName;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import socketed.SocketedCommon;
import socketed.api.socket.gem.effect.activatable.ActivatableGemEffect;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.socket.gem.effect.activatable.condition.GenericCondition;
import socketed.api.socket.gem.effect.activatable.target.GenericTarget;

import javax.annotation.Nullable;
import java.util.List;

public class OtherAOETarget extends GenericTarget {
	
	public static final String TYPE_NAME = "Other AOE";
	
	@SerializedName("Block Range")
	protected final Integer blockRange;
	@SerializedName("Max Targets")
	protected Integer maxTargets = -1;
	
	public OtherAOETarget(@Nullable GenericCondition condition, int blockRange) {
		super(condition);
		this.blockRange = blockRange;
	}
	
	@Override
	public void affectTarget(ActivatableGemEffect effect, @Nullable IEffectCallback callback, Player playerSource, LivingEntity effectTarget) {
		List<LivingEntity> entitiesNearby = playerSource.level().getEntitiesOfClass(LivingEntity.class, new AABB(effectTarget.blockPosition()).inflate(this.blockRange));
		int targetedCount = 0;
		for(LivingEntity entity : entitiesNearby) {
			if(this.maxTargets >= 0 && targetedCount >= this.maxTargets) return;
			if(entity != playerSource && entity != effectTarget) {
				if(this.testCondition(callback, playerSource, entity)) {
					effect.performEffect(callback, playerSource, entity);
					targetedCount++;
				}
			}
		}
	}
	
	@Override
	public Component getTooltipComponent() {
		return Component.translatable("socketed.tooltip.target.otheraoe");
	}
	
	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}
	
	/**
	 * BlockRange: Required
	 * Max Targets: Optional, default -1
	 */
	@Override
	public boolean validate() {
		if(super.validate()) {
			if(this.blockRange == null) SocketedCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Target, block range must be defined");
			else if(this.blockRange < 1) SocketedCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Target, block range must be greater than 0");
			else if(this.maxTargets != null && this.maxTargets < -1) SocketedCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Target, max targets must be greater or equal -1");
			else {
				if(this.maxTargets == null) this.maxTargets = -1;
				return true;
			}
		}
		return false;
	}
}