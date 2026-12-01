package socketed.common.socket.gem.effect.activatable.activator;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import socketed.SocketedCommon;
import socketed.api.socket.gem.effect.activatable.condition.GenericCondition;
import socketed.common.compat.CompatUtil;

import javax.annotation.Nullable;

public class AttackedActivator extends AttackActivator {
	
	public static final String TYPE_NAME = "Attacked";
	
	public AttackedActivator(@Nullable GenericCondition condition, boolean directlyActivated, EventType type) {
		super(condition, directlyActivated, type);
	}
	
	@Override
	public boolean validate() {
		boolean valid = super.validate();
		if(valid && this.directlyActivated && !(CompatUtil.firstaid.isLoaded() && this.eventType == EventType.DAMAGE)) {
			SocketedCommon.LOGGER.warn("Possible invalid " + this.getTypeName() + " Activator, directly activated requires FirstAid and the DAMAGE event type, otherwise it will never activate");
		}
		return valid;
	}

	@Override
	public ITextComponent getTooltipComponent() {
		return new TextComponentTranslation("socketed.tooltip.activator.attacked");
	}
	
	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}
}