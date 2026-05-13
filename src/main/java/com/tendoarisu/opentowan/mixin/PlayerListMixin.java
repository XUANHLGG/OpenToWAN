package com.tendoarisu.opentowan.mixin;

import com.tendoarisu.opentowan.config.OpenToWanConfig;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerList.class)
public abstract class PlayerListMixin {
    @Shadow
    @Final
    private MinecraftServer server;

    @Inject(method = "isOp", at = @At("HEAD"), cancellable = true)
    private void opentowan$hostHasOwnerPermissions(final NameAndId nameAndId, final CallbackInfoReturnable<Boolean> cir) {
        if (OpenToWanConfig.get().hostHasOwnerPermissions()
            && this.server instanceof IntegratedServer integratedServer
            && integratedServer.isPublished()
            && this.server.isSingleplayerOwner(nameAndId)) {
            cir.setReturnValue(true);
        }
    }
}
