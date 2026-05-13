package com.tendoarisu.opentowan.mixin;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.commands.BanListCommands;
import net.minecraft.server.commands.BanPlayerCommands;
import net.minecraft.server.commands.PardonCommand;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Commands.class)
public abstract class CommandsMixin {
    @Shadow
    @Final
    private CommandDispatcher<CommandSourceStack> dispatcher;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void opentowan$registerIntegratedModerationCommands(
        final Commands.CommandSelection commandSelection,
        final CommandBuildContext context,
        final CallbackInfo ci
    ) {
        if (commandSelection == Commands.CommandSelection.INTEGRATED) {
            BanPlayerCommands.register(this.dispatcher);
            BanListCommands.register(this.dispatcher);
            PardonCommand.register(this.dispatcher);
        }
    }
}
