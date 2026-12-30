package dev.cbc.fabric12111.mixin;

import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.context.ParsedCommandNode;
import com.mojang.brigadier.context.StringRange;
import dev.cbc.core.CbcConfig;
import dev.cbc.core.CommandRule;
import dev.cbc.fabric12111.CommandBranchControl;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Mixin(Commands.class)
abstract class CommandsMixin {
    @Inject(method = "performCommand(Lcom/mojang/brigadier/ParseResults;Ljava/lang/String;)V",
            at = @At("HEAD"), cancellable = true)
    private void cbc$guard(ParseResults<CommandSourceStack> parsed, String command, CallbackInfo ci) {
        CbcConfig config = CommandBranchControl.CONFIG.current();
        if (!config.enabled()) return;

        CommandSourceStack source = parsed.getContext().getSource();
        boolean console = isConsole(source);
        int level = permissionLevel(source);
        List<String> tokens = parsedTokens(parsed.getContext(), parsed.getReader().getString());
        if (tokens.isEmpty()) return;

        var blocked = config.ruleSet().firstBlockingRule(tokens, level, console);
        if (blocked.isPresent()) {
            CommandRule rule = blocked.get();
            source.sendFailure(Component.literal("You do not have permission to use this command branch."));
            if (config.logDenials()) {
                CommandBranchControl.LOGGER.warn("Blocked command: source='{}', permissionLevel={}, rule='{}', command='{}'",
                        source.getTextName(), level, rule.id(), command);
            }
            ci.cancel();
        }
    }

    private static boolean isConsole(CommandSourceStack source) {
        return "Server".equalsIgnoreCase(source.getTextName()) || "Rcon".equalsIgnoreCase(source.getTextName());
    }

    private static int permissionLevel(CommandSourceStack source) {
        if (source.permissions() instanceof LevelBasedPermissionSet levelSet) return levelSet.level().id();
        if (Commands.LEVEL_OWNERS.check(source.permissions())) return 4;
        if (Commands.LEVEL_ADMINS.check(source.permissions())) return 3;
        if (Commands.LEVEL_GAMEMASTERS.check(source.permissions())) return 2;
        if (Commands.LEVEL_MODERATORS.check(source.permissions())) return 1;
        return 0;
    }

    private static List<String> parsedTokens(CommandContextBuilder<CommandSourceStack> context, String input) {
        List<ParsedCommandNode<CommandSourceStack>> nodes = new ArrayList<>();
        collect(context, nodes);
        nodes.sort(Comparator.comparingInt(node -> node.getRange().getStart()));
        List<String> result = new ArrayList<>(nodes.size());
        for (ParsedCommandNode<CommandSourceStack> node : nodes) {
            StringRange range = node.getRange();
            int start = Math.max(0, Math.min(input.length(), range.getStart()));
            int end = Math.max(start, Math.min(input.length(), range.getEnd()));
            if (end <= start) continue;
            String token = input.substring(start, end);
            // Brigadier redirect nodes can represent aliases. Match the destination literal
            // so an alias cannot evade a rule written for the canonical command.
            if (node.getNode().getRedirect() != null) {
                String destination = node.getNode().getRedirect().getName();
                if (destination != null && !destination.isBlank() && !"root".equals(destination)) {
                    token = destination;
                }
            }
            result.add(token);
        }
        return result;
    }

    private static void collect(CommandContextBuilder<CommandSourceStack> context,
                                List<ParsedCommandNode<CommandSourceStack>> nodes) {
        nodes.addAll(context.getNodes());
        if (context.getChild() != null) collect(context.getChild(), nodes);
    }
}
