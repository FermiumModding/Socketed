package socketed.api.socket.gem.effect.activatable.condition;

import com.google.gson.annotations.SerializedName;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public abstract class EntityPropertyCondition extends GenericCondition {
	@SerializedName("Check For Player")
	private Boolean checkForPlayer;

	public EntityPropertyCondition(boolean checkForPlayer) {
		super();
		this.checkForPlayer = checkForPlayer;
	}

	protected LivingEntity determineAffectedEntity(Player player, LivingEntity target){
		return this.checkForPlayer ? player : target;
	}

	/**
	 * Check For Player: default false (check target)
	 */
	@Override
	public boolean validate() {
		if(this.checkForPlayer == null) this.checkForPlayer = false;
		return true;
	}
}