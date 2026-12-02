package socketed.common.socket.gem.effect.activatable.activator;

import net.minecraft.network.chat.Component;
import socketed.api.socket.gem.effect.activatable.condition.GenericCondition;

import javax.annotation.Nullable;

public class AttackingActivator extends AttackActivator {
	
	public static final String TYPE_NAME = "Attacking";
	
	public AttackingActivator(@Nullable GenericCondition condition, boolean directlyActivated, EventType type) {
		super(condition, directlyActivated, type);
	}
	
	@Override
	public Component getTooltipComponent() {
		return Component.translatable("socketed.tooltip.activator.attacking");
	}
	
	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}
}