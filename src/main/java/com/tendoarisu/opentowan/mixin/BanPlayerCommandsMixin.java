package com.tendoarisu.opentowan.mixin;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.commands.BanPlayerCommands;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.UserBanList;
import net.minecraft.server.players.UserBanListEntry;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BanPlayerCommands.class)
public abstract class BanPlayerCommandsMixin {
    private static final SimpleCommandExceptionType OPENTOWAN_ERROR_ALREADY_BANNED = new SimpleCommandExceptionType(
        Component.translatable("commands.ban.failed")
    );
    private static final SimpleCommandExceptionType OPENTOWAN_ERROR_BANNING_HOST = new SimpleCommandExceptionType(
        Component.translatable("opentowan.commands.ban.host")
    );

    @Inject(method = "banPlayers", at = @At("HEAD"), cancellable = true)
    private static void opentowan$preventSelfBan(
        final CommandSourceStack source,
        final Collection<NameAndId> players,
        final @Nullable Component reason,
        final CallbackInfoReturnable<Integer> cir
    ) throws CommandSyntaxException {
        if (!(source.getServer() instanceof IntegratedServer)) {
            return;
        }

        UserBanList list = source.getServer().getPlayerList().getBans();
        int count = 0;
        int hostProtected = 0;

        for (NameAndId player : players) {
            if (source.getServer().isSingleplayerOwner(player)) {
                hostProtected++;
                continue;
            }

            if (!list.isBanned(player)) {
                UserBanListEntry entry = new UserBanListEntry(player, null, source.getTextName(), null, reason == null ? null : reason.getString());
                list.add(entry);
                count++;
                source.sendSuccess(() -> Component.translatable("commands.ban.success", Component.literal(player.name()), entry.getReasonMessage()), true);
                ServerPlayer online = source.getServer().getPlayerList().getPlayer(player.id());
                if (online != null) {
                    online.connection.disconnect(Component.translatable("multiplayer.disconnect.banned"));
                }
            }
        }

        if (count == 0) {
            if (hostProtected > 0) {
                throw OPENTOWAN_ERROR_BANNING_HOST.create();
            }

            throw OPENTOWAN_ERROR_ALREADY_BANNED.create();
        }

        cir.setReturnValue(count);
    }
}
