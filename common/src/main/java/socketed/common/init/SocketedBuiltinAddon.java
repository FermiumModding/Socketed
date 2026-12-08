package socketed.common.init;

import socketed.SocketedCommon;
import socketed.api.ISocketedAddon;
import socketed.api.socket.GenericSocket;
import socketed.api.socket.TieredSocket;
import socketed.api.socket.gem.effect.slot.SocketedSlotTypes;
import socketed.api.util.SocketedUtil;
import socketed.common.socket.gem.effect.AttributeGemEffect;
import socketed.common.socket.gem.effect.activatable.CancelEventGemEffect;
import socketed.common.socket.gem.effect.activatable.MultiEffectGemEffect;
import socketed.common.socket.gem.effect.activatable.activator.*;
import socketed.common.socket.gem.effect.activatable.condition.ChanceCondition;
import socketed.common.socket.gem.effect.activatable.condition.InvertedCondition;
import socketed.common.socket.gem.effect.activatable.condition.MultiCondition;
import socketed.common.socket.gem.effect.activatable.target.OtherAOETarget;
import socketed.common.socket.gem.effect.activatable.target.OtherTarget;
import socketed.common.socket.gem.effect.activatable.target.SelfAOETarget;
import socketed.common.socket.gem.effect.activatable.target.SelfTarget;
import socketed.common.socket.gem.filter.ItemFilter;
import socketed.common.socket.gem.filter.ItemMatcherFilter;
import socketed.common.socket.gem.filter.TagFilter;

/**
 * Socketed's own types, always registered before discovered addons
 */
public class SocketedBuiltinAddon implements ISocketedAddon {

    @Override
    public String getModId() {
        return SocketedCommon.MODID;
    }

    @Override
    public void registerTypes() {
        SocketedUtil.registerFilterType(ItemFilter.TYPE_NAME, ItemFilter.class, SocketedCommon.MODID);
        SocketedUtil.registerFilterType(TagFilter.TYPE_NAME, TagFilter.class, SocketedCommon.MODID);
        SocketedUtil.registerFilterType(ItemMatcherFilter.TYPE_NAME, ItemMatcherFilter.class, SocketedCommon.MODID);

        SocketedUtil.registerEffectType(AttributeGemEffect.TYPE_NAME, AttributeGemEffect.class, SocketedCommon.MODID);
        SocketedUtil.registerEffectType(CancelEventGemEffect.TYPE_NAME, CancelEventGemEffect.class, SocketedCommon.MODID);
        SocketedUtil.registerEffectType(MultiEffectGemEffect.TYPE_NAME, MultiEffectGemEffect.class, SocketedCommon.MODID);

        SocketedUtil.registerActivator(PassiveActivator.TYPE_NAME, PassiveActivator.class, SocketedCommon.MODID);
        SocketedUtil.registerActivator(AttackingActivator.TYPE_NAME, AttackingActivator.class, SocketedCommon.MODID);
        SocketedUtil.registerActivator(AttackedActivator.TYPE_NAME, AttackedActivator.class, SocketedCommon.MODID);
        SocketedUtil.registerActivator(MultiEffectActivator.TYPE_NAME, MultiEffectActivator.class, SocketedCommon.MODID);
        SocketedUtil.registerActivator(KillActivator.TYPE_NAME, KillActivator.class, SocketedCommon.MODID);

        SocketedUtil.registerTarget(SelfTarget.TYPE_NAME, SelfTarget.class, SocketedCommon.MODID);
        SocketedUtil.registerTarget(OtherTarget.TYPE_NAME, OtherTarget.class, SocketedCommon.MODID);
        SocketedUtil.registerTarget(SelfAOETarget.TYPE_NAME, SelfAOETarget.class, SocketedCommon.MODID);
        SocketedUtil.registerTarget(OtherAOETarget.TYPE_NAME, OtherAOETarget.class, SocketedCommon.MODID);

        SocketedUtil.registerCondition(MultiCondition.TYPE_NAME, MultiCondition.class, SocketedCommon.MODID);
        SocketedUtil.registerCondition(ChanceCondition.TYPE_NAME, ChanceCondition.class, SocketedCommon.MODID);
        SocketedUtil.registerCondition(InvertedCondition.TYPE_NAME, InvertedCondition.class, SocketedCommon.MODID);

        SocketedUtil.registerSlotTypes(SocketedSlotTypes.class, SocketedCommon.MODID);

        SocketedUtil.registerSocket(GenericSocket.TYPE_NAME, GenericSocket::new, SocketedCommon.MODID);
        SocketedUtil.registerSocket(TieredSocket.TYPE_NAME, TieredSocket::new, SocketedCommon.MODID);
    }
}
