package com.nscarab.more_enchants.pressure.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.nscarab.more_enchants.pressure.handler.PressureEffectTracker;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

/**
 * 压力附魔指令类
 * 提供游戏内指令来调整压力附魔相关参数
 */
public class PressureCommand {

    /**
     * 注册压力附魔相关指令
     *
     * @param dispatcher 指令调度器
     */
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("pressure")
                        .then(Commands.literal("fleespeed")
                                .then(Commands.literal("default")
                                        .executes(PressureCommand::resetFleeSpeed)
                                )
                                .then(Commands.argument("speed", DoubleArgumentType.doubleArg(0.1, 10.0))
                                        .executes(PressureCommand::setFleeSpeed)
                                )
                                .executes(PressureCommand::getFleeSpeed)
                        )
        );
    }

    /**
     * 设置生物逃跑速度
     *
     * @param context 指令上下文
     * @return 执行结果
     */
    private static int setFleeSpeed(CommandContext<CommandSourceStack> context) {
        double speed = DoubleArgumentType.getDouble(context, "speed");
        PressureEffectTracker.setFleeSpeed(speed);
        context.getSource().sendSuccess(
                () -> Component.literal("生物逃跑速度已设置为: " + speed),
                true
        );
        return 1;
    }

    /**
     * 获取当前生物逃跑速度
     *
     * @param context 指令上下文
     * @return 执行结果
     */
    private static int getFleeSpeed(CommandContext<CommandSourceStack> context) {
        double currentSpeed = PressureEffectTracker.getFleeSpeed();
        context.getSource().sendSuccess(
                () -> Component.literal("当前生物逃跑速度: " + currentSpeed),
                false
        );
        return 1;
    }

    /**
     * 重置生物逃跑速度为默认值
     *
     * @param context 指令上下文
     * @return 执行结果
     */
    private static int resetFleeSpeed(CommandContext<CommandSourceStack> context) {
        PressureEffectTracker.resetFleeSpeed();
        context.getSource().sendSuccess(
                () -> Component.literal("生物逃跑速度已重置为默认值: " + PressureEffectTracker.DEFAULT_FLEE_SPEED),
                true
        );
        return 1;
    }
}