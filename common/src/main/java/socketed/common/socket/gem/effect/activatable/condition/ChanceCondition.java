package socketed.common.socket.gem.effect.activatable.condition;

import com.google.gson.annotations.SerializedName;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import socketed.SocketedCommon;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.socket.gem.effect.activatable.condition.GenericCondition;

import javax.annotation.Nullable;

public class ChanceCondition extends GenericCondition {
	
	public static final String TYPE_NAME = "Chance";
	
	@SerializedName("Chance")
	protected final Float chance;
	
	public ChanceCondition(float chance) {
		super();
		this.chance = chance;
	}
	
	@Override
	public boolean testCondition(@Nullable IEffectCallback callback, Player playerSource, LivingEntity effectTarget) {
		return playerSource.getRandom().nextFloat() < this.chance;
	}
	
	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}
	
	@Override
	public boolean validate() {
		if(this.chance == null) SocketedCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Condition, must define chance");
		else if(this.chance < 0.0F || this.chance > 1.0F) SocketedCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Condition, chance must be between 0.0 and 1.0");
		else return true;
		return false;
	}
}