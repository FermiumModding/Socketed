package socketed.common.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.stream.Stream;

public abstract class AddSocketCommand {

    private static final SuggestionProvider<CommandSourceStack> SOCKET_TYPES = (context, builder) -> SharedSuggestionProvider.suggest(SocketCommandLogic.SOCKET_TYPES, builder);
    private static final SuggestionProvider<CommandSourceStack> TIERS = (context, builder) -> SharedSuggestionProvider.suggest(SocketCommandLogic.getTierSuggestions().stream().map(String::valueOf), builder);
    private static final SuggestionProvider<CommandSourceStack> INDICES = (context, builder) -> {
        ServerPlayer player = context.getSource().getPlayer();
        if(player == null) return builder.buildFuture();
        return SharedSuggestionProvider.suggest(SocketCommandLogic.getIndexSuggestions(player.getMainHandItem()).stream().map(String::valueOf), builder);
    };

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("socketed").requires(source -> source.hasPermission(2));

        root.then(Commands.literal("add")
                .then(Commands.argument("type", StringArgumentType.word()).suggests(SOCKET_TYPES)
                        .executes(ctx -> modify(ctx, stack -> SocketCommandLogic.add(stack, StringArgumentType.getString(ctx, "type"), null)))
                        .then(Commands.argument("tier", IntegerArgumentType.integer(0)).suggests(TIERS)
                                .executes(ctx -> modify(ctx, stack -> SocketCommandLogic.add(stack, StringArgumentType.getString(ctx, "type"), IntegerArgumentType.getInteger(ctx, "tier")))))));

        root.then(Commands.literal("replace")
                .then(Commands.argument("index", IntegerArgumentType.integer(0)).suggests(INDICES)
                        .then(Commands.argument("type", StringArgumentType.word()).suggests(SOCKET_TYPES)
                                .executes(ctx -> modify(ctx, stack -> SocketCommandLogic.replace(stack, IntegerArgumentType.getInteger(ctx, "index"), StringArgumentType.getString(ctx, "type"), null)))
                                .then(Commands.argument("tier", IntegerArgumentType.integer(0)).suggests(TIERS)
                                        .executes(ctx -> modify(ctx, stack -> SocketCommandLogic.replace(stack, IntegerArgumentType.getInteger(ctx, "index"), StringArgumentType.getString(ctx, "type"), IntegerArgumentType.getInteger(ctx, "tier"))))))));

        root.then(Commands.literal("lock")
                .then(Commands.argument("index", IntegerArgumentType.integer(0)).suggests(INDICES)
                        .executes(ctx -> modify(ctx, stack -> SocketCommandLogic.toggleLocked(stack, IntegerArgumentType.getInteger(ctx, "index"))))));

        root.then(Commands.literal("disable")
                .then(Commands.argument("index", IntegerArgumentType.integer(0)).suggests(INDICES)
                        .executes(ctx -> modify(ctx, stack -> SocketCommandLogic.toggleDisabled(stack, IntegerArgumentType.getInteger(ctx, "index"))))));

        root.then(Commands.literal("editor")
                .executes(AddSocketCommand::openEditor));

        dispatcher.register(root);
    }

    private static int openEditor(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ctx.getSource().getPlayerOrException();
        String reason = SocketCommandLogic.getEditorUnavailableReason(ctx.getSource().getServer());
        if(reason != null) {
            ctx.getSource().sendFailure(Component.literal(reason).withStyle(ChatFormatting.YELLOW));
            return 0;
        }
        SocketCommandLogic.openEditor();
        return 1;
    }

    private static int modify(CommandContext<CommandSourceStack> ctx, StackModifier modifier) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        ItemStack mainhand = player.getMainHandItem().copy();
        if(!SocketCommandLogic.isSocketable(mainhand)) throw error("Invalid command usage, Item not Socketable");
        try {
            String message = modifier.apply(mainhand);
            player.setItemSlot(EquipmentSlot.MAINHAND, mainhand);
            ctx.getSource().sendSuccess(() -> Component.literal(message), false);
            return 1;
        }
        catch(SocketCommandException e) {
            throw error(e.getMessage());
        }
    }

    private static CommandSyntaxException error(@Nullable String message) {
        return new SimpleCommandExceptionType(Component.literal(message == null ? "Invalid command usage" : message)).create();
    }

    @FunctionalInterface
    private interface StackModifier {
        String apply(ItemStack stack) throws SocketCommandException;
    }
}
