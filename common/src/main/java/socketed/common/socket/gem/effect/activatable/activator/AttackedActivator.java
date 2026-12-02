package socketed.common.socket.gem.effect.activatable.activator;

import net.minecraft.network.chat.Component;
import socketed.SocketedCommon;
import socketed.api.socket.gem.effect.activatable.condition.GenericCondition;

import javax.annotation.Nullable;

public class AttackedActivator extends AttackActivator {
	
	public static final String TYPE_NAME = "Attacked";
	
	public AttackedActivator(@Nullable GenericCondition condition, boolean directlyActivated, EventType type) {
		super(condition, directlyActivated, type);
	}
	
	@Override
	public boolean validate() {
		boolean valid = super.validate();
		if(valid && this.directlyActivated) {
			SocketedCommon.LOGGER.warn("Possible invalid " + this.getTypeName() + " Activator, directly activated requires FirstAid compat which is not available on this version, it will never activate");
		}
		return valid;
	}

	@Override
	public Component getTooltipComponent() {
		return Component.translatable("socketed.tooltip.activator.attacked");
	}
	
	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}
}