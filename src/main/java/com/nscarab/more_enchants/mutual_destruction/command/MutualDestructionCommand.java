package com.nscarab.more_enchants.mutual_destruction.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.nscarab.more_enchants.mutual_destruction.config.MutualDestructionConfig;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

/**
 * 天地同寿指令：查询或修改破坏方块、破坏掉落物两个运行时开关。
 */
public final class MutualDestructionCommand {

    private MutualDestructionCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("mutualdestruction")
                        .then(Commands.literal("griefing")
                                .then(Commands.literal("default")
                                        .executes(MutualDestructionCommand::resetGriefing)
                                )
                                .then(Commands.argument("value", BoolArgumentType.bool())
                                        .executes(MutualDestructionCommand::setGriefing)
                                )
                                .executes(MutualDestructionCommand::getGriefing)
                        )
                        .then(Commands.literal("destroyitems")
                                .then(Commands.literal("default")
                                        .executes(MutualDestructionCommand::resetDestroyItems)
                                )
                                .then(Commands.argument("value", BoolArgumentType.bool())
                                        .executes(MutualDestructionCommand::setDestroyItems)
                                )
                                .executes(MutualDestructionCommand::getDestroyItems)
                        )
        );
    }

    private static int getGriefing(CommandContext<CommandSourceStack> context) {
        boolean value = MutualDestructionConfig.isGriefingEnabled();
        sendStatus(context, "破坏方块开关", value, false);
        return 1;
    }

    private static int setGriefing(CommandContext<CommandSourceStack> context) {
        boolean value = BoolArgumentType.getBool(context, "value");
        MutualDestructionConfig.setGriefingEnabled(value);
        sendStatus(context, "破坏方块开关已设置为", value, true);
        return 1;
    }

    private static int resetGriefing(CommandContext<CommandSourceStack> context) {
        MutualDestructionConfig.resetGriefing();
        sendStatus(context, "破坏方块开关已重置为默认值", MutualDestructionConfig.DEFAULT_GRIEFING, true);
        return 1;
    }

    private static int getDestroyItems(CommandContext<CommandSourceStack> context) {
        boolean value = MutualDestructionConfig.isDestroyItemsEnabled();
        sendStatus(context, "破坏掉落物开关", value, false);
        return 1;
    }

    private static int setDestroyItems(CommandContext<CommandSourceStack> context) {
        boolean value = BoolArgumentType.getBool(context, "value");
        MutualDestructionConfig.setDestroyItemsEnabled(value);
        sendStatus(context, "破坏掉落物开关已设置为", value, true);
        return 1;
    }

    private static int resetDestroyItems(CommandContext<CommandSourceStack> context) {
        MutualDestructionConfig.resetDestroyItems();
        sendStatus(context, "破坏掉落物开关已重置为默认值", MutualDestructionConfig.DEFAULT_DESTROY_ITEMS, true);
        return 1;
    }

    private static void sendStatus(CommandContext<CommandSourceStack> context, String prefix,
                                   boolean value, boolean broadcast) {
        String displayValue = value ? "开启 (true)" : "关闭 (false)";
        context.getSource().sendSuccess(() -> Component.literal(prefix + ": " + displayValue), broadcast);
    }
}
