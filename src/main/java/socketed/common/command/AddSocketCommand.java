package socketed.common.command;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class AddSocketCommand extends CommandBase {
    
    @Override
    public String getName() {
        return "socketed";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/socketed add <type> <optional:tier>" + "\n" +
                "/socketed replace <index> <type> <optional:tier>" + "\n" +
                "/socketed lock <index>" + "\n" +
                "/socketed disable <index>" + "\n" +
                "/socketed editor";
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] argString) throws WrongUsageException {
        if(!(sender.getCommandSenderEntity() instanceof EntityPlayer))
            throw new WrongUsageException("Invalid command usage, sender not a Player", new Object[]{argString});
        if(sender.getEntityWorld().isRemote)
            throw new WrongUsageException("Invalid command usage, command needs to run on serverside", new Object[]{argString});
        if(argString.length < 1)
            throw new WrongUsageException("Invalid command usage, no arguments", new Object[]{argString});
        EntityPlayer player = (EntityPlayer)sender.getCommandSenderEntity();
        if(argString[0].equals("editor")) {
            String reason = SocketCommandLogic.getEditorUnavailableReason(server);
            if(reason != null) player.sendMessage(new TextComponentString(reason).setStyle(new Style().setColor(TextFormatting.YELLOW)));
            else SocketCommandLogic.openEditor();
            return;
        }
        ItemStack mainhand = player.getHeldItemMainhand().copy();
        if(!SocketCommandLogic.isSocketable(mainhand))
            throw new WrongUsageException("Invalid command usage, Item not Socketable", new Object[]{argString});
        try {
            String message;
            switch(argString[0]) {
                case "add": {
                    if(argString.length < 2) throw new WrongUsageException("Invalid command usage", new Object[]{argString});
                    message = SocketCommandLogic.add(mainhand, argString[1], parseOptionalInt(argString, 2));
                    break;
                }
                case "replace": {
                    if(argString.length < 3) throw new WrongUsageException("Invalid command usage", new Object[]{argString});
                    message = SocketCommandLogic.replace(mainhand, parseIndex(argString[1]), argString[2], parseOptionalInt(argString, 3));
                    break;
                }
                case "lock": {
                    if(argString.length < 2) throw new WrongUsageException("Invalid command usage", new Object[]{argString});
                    message = SocketCommandLogic.toggleLocked(mainhand, parseIndex(argString[1]));
                    break;
                }
                case "disable": {
                    if(argString.length < 2) throw new WrongUsageException("Invalid command usage", new Object[]{argString});
                    message = SocketCommandLogic.toggleDisabled(mainhand, parseIndex(argString[1]));
                    break;
                }
                default: {
                    throw new WrongUsageException("Invalid command usage" + "\n" + getUsage(sender));
                }
            }
            player.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, mainhand);
            sender.sendMessage(new TextComponentString(message));
        }
        catch(SocketCommandException e) {
            throw new WrongUsageException(e.getMessage());
        }
    }

    private static int parseIndex(String arg) {
        try {
            return Integer.parseInt(arg);
        }
        catch(Exception ignored) {
            return -1;
        }
    }

    @Nullable
    private static Integer parseOptionalInt(String[] args, int index) {
        try {
            return Integer.parseInt(args[index]);
        }
        catch(Exception ignored) {
            return null;
        }
    }

    @Override @Nonnull
    public List<String> getTabCompletions(@Nonnull MinecraftServer server, @Nonnull ICommandSender sender, String[] args, @Nullable BlockPos targetPos) {
        if(args.length == 1) return CommandBase.getListOfStringsMatchingLastWord(args, "add", "replace", "lock", "disable", "editor");

        List<String> completions = new ArrayList<>();

        if(!(sender.getCommandSenderEntity() instanceof EntityPlayer)) return completions;
        if(sender.getEntityWorld().isRemote) return completions;
        EntityPlayer player = (EntityPlayer)sender.getCommandSenderEntity();

        ItemStack mainhand = player.getHeldItemMainhand();
        if(!SocketCommandLogic.isSocketable(mainhand)) return completions;

        if(args[0].equals("add")) {
            if(args.length == 2) {
                completions.addAll(CommandBase.getListOfStringsMatchingLastWord(args, SocketCommandLogic.SOCKET_TYPES));
            } else if(args.length == 3) {
                if(!args[1].equals(SocketCommandLogic.TIERED)) return completions;
                completions.addAll(CommandBase.getListOfStringsMatchingLastWord(args, SocketCommandLogic.getTierSuggestions()));
            }
        } else {
            if (args.length == 2) {
                completions.addAll(CommandBase.getListOfStringsMatchingLastWord(args, SocketCommandLogic.getIndexSuggestions(mainhand)));
            } else if(args.length == 3) {
                if(!args[0].equals("replace")) return completions;
                completions.addAll(CommandBase.getListOfStringsMatchingLastWord(args, SocketCommandLogic.SOCKET_TYPES));
            } else if(args.length == 4) {
                if(!args[0].equals("replace")) return completions;
                if(!args[2].equals(SocketCommandLogic.TIERED)) return completions;
                completions.addAll(CommandBase.getListOfStringsMatchingLastWord(args, SocketCommandLogic.getTierSuggestions()));
            }
        }
        return completions;
    }
}
