package socketed.client.handlers;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import socketed.SocketedCommon;
import socketed.api.common.socketable.ISocketable;
import socketed.api.common.socketable.SocketableHandler;
import socketed.api.socket.GenericSocket;
import socketed.api.socket.gem.GemCombinationInstance;
import socketed.api.socket.gem.GemCombinationType;
import socketed.api.socket.gem.GemInstance;
import socketed.api.socket.gem.GemType;
import socketed.api.socket.gem.effect.GenericGemEffect;
import socketed.api.socket.gem.effect.slot.ISlotType;
import socketed.api.util.SocketedUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TooltipHandler {

    /**
     * @param showDetails if the effect details should be shown, such as when shift is held
     * @return the socket or gem tooltip lines for the given stack, empty if it has none
     */
    public static List<Component> getTooltips(ItemStack stack, boolean showDetails) {
        if(stack.isEmpty()) return Collections.emptyList();
        if(!SocketedUtil.hasCompletedLoading(true)) return Collections.emptyList();

        List<Component> tooltips = new ArrayList<>();
        ISocketable sockets = SocketableHandler.get(stack);
        if(sockets != null) tooltips.addAll(getSocketTooltips(stack, sockets, showDetails));
        GemType gemType = SocketedUtil.getGemTypeFromItemStack(stack);
        if(gemType != null) tooltips.addAll(getGemTooltips(gemType, showDetails));
        return tooltips;
    }

    /**
     * Lines are inserted above the advanced tooltip item id, and above the durability if the item is damaged
     * @param lines the text of the existing tooltip lines
     * @return the index to insert the tooltip lines at, or -1 to add them to the end
     */
    public static int findInsertIndex(ItemStack stack, List<Component> lines) {
        int index = -1;
        ResourceLocation itemLoc = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if(itemLoc != null) {
            String itemName = itemLoc.toString();
            for(int i = lines.size() - 1; i >= 0; i--) {
                if(lines.get(i).getString().contains(itemName)) {
                    index = i;
                    break;
                }
            }
        }
        if(index > 0 && stack.isDamaged()) {
            //Shift one farther up to have durability below socket tooltips
            index--;
        }
        return index;
    }

    private static List<Component> getSocketTooltips(ItemStack stack, ISocketable sockets, boolean showDetails) {
        List<Component> tooltips = new ArrayList<>();

        //Sockets (x/y) Tooltip
        int socketCount = sockets.getSocketCount();
        if(socketCount <= 0) return tooltips;
        int gemCount = sockets.getGemCount();
        tooltips.add(style(translation("socketed.tooltip.socket", gemCount, socketCount), ChatFormatting.BOLD));

        if(gemCount <= 0) return tooltips;
        if(!showDetails) {
            tooltips.add(style(translation("socketed.tooltip.holdshift"), ChatFormatting.BOLD, ChatFormatting.GOLD));
            return tooltips;
        }

        //Gem Combinations
        for(GemCombinationInstance combination : sockets.getGemCombinations()) {
            GemCombinationType combinationType = combination.getGemCombinationType();

            //Name
            tooltips.add(indent(1, style(translation(combinationType.getDisplayName()), ChatFormatting.ITALIC, combinationType.getColor())));

            //Description Per Effect
            for(GenericGemEffect effect : combination.getGemEffectsForStack(stack)) {
                Component effectTooltip = effect.getTooltip(true);
                if(isValid(effectTooltip)) tooltips.add(indent(2, colored(combinationType.getColor(), effectTooltip)));
            }
        }

        //Gems, collecting alike effects per gem type to reduce bloat
        Map<GemType, List<Component>> mappedTips = new LinkedHashMap<>();
        for(int i = 0; i < socketCount; i++) {
            GenericSocket socket = sockets.getSocketAt(i);
            if(socket == null || socket.getGem() == null || socket.isDisabled() || socket.isOverridden()) continue;
            GemInstance gemInstance = socket.getGem();
            GemType gemType = gemInstance.getGemType();
            List<Component> tipsForType = mappedTips.get(gemType);

            //Name
            if(tipsForType == null) {
                tipsForType = new ArrayList<>();
                tipsForType.add(indent(1, colored(gemType.getColor(), translation(gemType.getDisplayName()))));
            }

            //Description Per Effect
            for(GenericGemEffect effect : gemInstance.getGemEffectsForStack(stack)) {
                if(effect.requiresCombination() && !socket.isInCombination()) continue;
                Component effectTooltip = effect.getTooltip(true);
                if(isValid(effectTooltip)) tipsForType.add(indent(2, colored(gemType.getColor(), effectTooltip)));
            }
            mappedTips.put(gemType, tipsForType);
        }
        for(List<Component> tipsForType : mappedTips.values()) {
            tooltips.addAll(tipsForType);
        }
        return tooltips;
    }

    private static List<Component> getGemTooltips(GemType gemType, boolean showDetails) {
        List<Component> tooltips = new ArrayList<>();

        //In socket Tooltip
        tooltips.add(style(translation("socketed.tooltip.gem"), ChatFormatting.BOLD));

        //Name
        tooltips.add(indent(1, colored(gemType.getColor(), translation(gemType.getDisplayName()), Component.literal(" "), translation("socketed.tooltip.tier_" + gemType.getTier()))));

        if(!showDetails) {
            tooltips.add(style(translation("socketed.tooltip.holdshift"), ChatFormatting.BOLD, ChatFormatting.GOLD));
            return tooltips;
        }

        //Description Per Effect
        for(GenericGemEffect effect : gemType.getEffects()) {
            Component effectTooltip = effect.getTooltip(false);
            if(!isValid(effectTooltip)) continue;
            List<Component> prefixes = new ArrayList<>();
            String slotTooltipKey = effect.getSlotTooltipKey();
            if(slotTooltipKey != null) {
                if(!slotTooltipKey.isEmpty()) prefixes.add(translation(slotTooltipKey));
            }
            else {
                prefixes.add(ISlotType.getSlotTooltip(effect.getSlotType()));
                if(effect.hasSocketableItems()) prefixes.add(translation("socketed.tooltip.socketableitems"));
                if(effect.requiresCombination()) prefixes.add(translation("socketed.tooltip.requirescombination"));
            }
            List<Component> parts = new ArrayList<>();
            for(Component prefix : prefixes) {
                parts.add(prefix);
                parts.add(Component.literal(" "));
            }
            parts.add(effectTooltip);
            tooltips.add(indent(2, colored(gemType.getColor(), parts.toArray(new Component[0]))));
        }
        return tooltips;
    }

    /**
     * @return a translation, or the plain key if its translation can not be formatted
     */
    private static Component translation(String key, Object... args) {
        Component component = Component.translatable(key, args);
        return isValid(component) ? component : Component.literal(key);
    }

    /**
     * @return false if the component is empty, or can not be formatted such as a translation using an unsupported format specifier
     */
    private static boolean isValid(Component component) {
        if(component == null) return false;
        try {
            return !component.getString().trim().isEmpty();
        }
        catch(RuntimeException exception) {
            SocketedCommon.LOGGER.warn("Skipping invalid Socketed tooltip, " + exception.getMessage());
            return false;
        }
    }

    private static Component indent(int spaces, Component component) {
        StringBuilder indent = new StringBuilder();
        for(int i = 0; i < spaces; i++) indent.append(' ');
        return Component.literal(indent.toString()).append(component);
    }

    /**
     * Applies the color as a parent style, so it persists across every part of the components
     */
    private static Component colored(ChatFormatting color, Component... components) {
        MutableComponent root = Component.literal("").withStyle(color);
        for(Component component : components) {
            root.append(component);
        }
        return root;
    }

    private static Component style(Component component, ChatFormatting... formats) {
        return component.copy().withStyle(formats);
    }
}
