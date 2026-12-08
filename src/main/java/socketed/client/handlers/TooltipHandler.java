package socketed.client.handlers;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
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
    public static List<ITextComponent> getTooltips(ItemStack stack, boolean showDetails) {
        if(stack.isEmpty()) return Collections.emptyList();
        if(!SocketedUtil.hasCompletedLoading(true)) return Collections.emptyList();

        List<ITextComponent> tooltips = new ArrayList<>();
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
    public static int findInsertIndex(ItemStack stack, List<String> lines) {
        int index = -1;
        ResourceLocation itemLoc = Item.REGISTRY.getNameForObject(stack.getItem());
        if(itemLoc != null) {
            String itemName = itemLoc.toString();
            for(int i = lines.size() - 1; i >= 0; i--) {
                if(lines.get(i).contains(itemName)) {
                    index = i;
                    break;
                }
            }
        }
        if(index > 0 && stack.isItemDamaged()) {
            //Shift one farther up to have durability below socket tooltips
            index--;
        }
        return index;
    }

    private static List<ITextComponent> getSocketTooltips(ItemStack stack, ISocketable sockets, boolean showDetails) {
        List<ITextComponent> tooltips = new ArrayList<>();

        //Sockets (x/y) Tooltip
        int socketCount = sockets.getSocketCount();
        if(socketCount <= 0) return tooltips;
        int gemCount = sockets.getGemCount();
        tooltips.add(style(translation("socketed.tooltip.socket", gemCount, socketCount), TextFormatting.BOLD));

        if(gemCount <= 0) return tooltips;
        if(!showDetails) {
            tooltips.add(style(translation("socketed.tooltip.holdshift"), TextFormatting.BOLD, TextFormatting.GOLD));
            return tooltips;
        }

        //Gem Combinations
        for(GemCombinationInstance combination : sockets.getGemCombinations()) {
            GemCombinationType combinationType = combination.getGemCombinationType();

            //Name
            tooltips.add(indent(1, style(translation(combinationType.getDisplayName()), TextFormatting.ITALIC, combinationType.getColor())));

            //Description Per Effect
            for(GenericGemEffect effect : combination.getGemEffectsForStack(stack)) {
                ITextComponent effectTooltip = effect.getTooltip(true);
                if(isValid(effectTooltip)) tooltips.add(indent(2, colored(combinationType.getColor(), effectTooltip)));
            }
        }

        //Gems, collecting alike effects per gem type to reduce bloat
        Map<GemType, List<ITextComponent>> mappedTips = new LinkedHashMap<>();
        for(int i = 0; i < socketCount; i++) {
            GenericSocket socket = sockets.getSocketAt(i);
            if(socket == null || socket.getGem() == null || socket.isDisabled() || socket.isOverridden()) continue;
            GemInstance gemInstance = socket.getGem();
            GemType gemType = gemInstance.getGemType();
            List<ITextComponent> tipsForType = mappedTips.get(gemType);

            //Name
            if(tipsForType == null) {
                tipsForType = new ArrayList<>();
                tipsForType.add(indent(1, colored(gemType.getColor(), translation(gemType.getDisplayName()))));
            }

            //Description Per Effect
            for(GenericGemEffect effect : gemInstance.getGemEffectsForStack(stack)) {
                if(effect.requiresCombination() && !socket.isInCombination()) continue;
                ITextComponent effectTooltip = effect.getTooltip(true);
                if(isValid(effectTooltip)) tipsForType.add(indent(2, colored(gemType.getColor(), effectTooltip)));
            }
            mappedTips.put(gemType, tipsForType);
        }
        for(List<ITextComponent> tipsForType : mappedTips.values()) {
            tooltips.addAll(tipsForType);
        }
        return tooltips;
    }

    private static List<ITextComponent> getGemTooltips(GemType gemType, boolean showDetails) {
        List<ITextComponent> tooltips = new ArrayList<>();

        //In socket Tooltip
        tooltips.add(style(translation("socketed.tooltip.gem"), TextFormatting.BOLD));

        //Name
        tooltips.add(indent(1, colored(gemType.getColor(), translation(gemType.getDisplayName()), new TextComponentString(" "), translation("socketed.tooltip.tier_" + gemType.getTier()))));

        if(!showDetails) {
            tooltips.add(style(translation("socketed.tooltip.holdshift"), TextFormatting.BOLD, TextFormatting.GOLD));
            return tooltips;
        }

        //Description Per Effect
        for(GenericGemEffect effect : gemType.getEffects()) {
            ITextComponent effectTooltip = effect.getTooltip(false);
            if(!isValid(effectTooltip)) continue;
            List<ITextComponent> prefixes = new ArrayList<>();
            String slotTooltipKey = effect.getSlotTooltipKey();
            if(slotTooltipKey != null) {
                if(!slotTooltipKey.isEmpty()) prefixes.add(translation(slotTooltipKey));
            }
            else {
                prefixes.add(ISlotType.getSlotTooltip(effect.getSlotType()));
                if(effect.hasSocketableItems()) prefixes.add(translation("socketed.tooltip.socketableitems"));
                if(effect.requiresCombination()) prefixes.add(translation("socketed.tooltip.requirescombination"));
            }
            List<ITextComponent> parts = new ArrayList<>();
            for(ITextComponent prefix : prefixes) {
                parts.add(prefix);
                parts.add(new TextComponentString(" "));
            }
            parts.add(effectTooltip);
            tooltips.add(indent(2, colored(gemType.getColor(), parts.toArray(new ITextComponent[0]))));
        }
        return tooltips;
    }

    /**
     * @return a translation, or the plain key if its translation can not be formatted
     */
    private static ITextComponent translation(String key, Object... args) {
        ITextComponent component = new TextComponentTranslation(key, args);
        return isValid(component) ? component : new TextComponentString(key);
    }

    /**
     * @return false if the component is empty, or can not be formatted such as a translation using an unsupported format specifier
     */
    private static boolean isValid(ITextComponent component) {
        if(component == null) return false;
        try {
            return !component.getUnformattedText().trim().isEmpty();
        }
        catch(RuntimeException exception) {
            SocketedCommon.LOGGER.warn("Skipping invalid Socketed tooltip, " + exception.getMessage());
            return false;
        }
    }

    private static ITextComponent indent(int spaces, ITextComponent component) {
        StringBuilder indent = new StringBuilder();
        for(int i = 0; i < spaces; i++) indent.append(' ');
        return new TextComponentString(indent.toString()).appendSibling(component);
    }

    /**
     * Applies the color as a parent style, so it persists across every part of the components
     */
    private static ITextComponent colored(TextFormatting color, ITextComponent... components) {
        ITextComponent root = new TextComponentString("");
        root.getStyle().setColor(color);
        for(ITextComponent component : components) {
            root.appendSibling(component);
        }
        return root;
    }

    private static ITextComponent style(ITextComponent component, TextFormatting... formats) {
        for(TextFormatting format : formats) {
            if(format == TextFormatting.BOLD) component.getStyle().setBold(true);
            else if(format == TextFormatting.ITALIC) component.getStyle().setItalic(true);
            else if(format.isColor()) component.getStyle().setColor(format);
        }
        return component;
    }
}
