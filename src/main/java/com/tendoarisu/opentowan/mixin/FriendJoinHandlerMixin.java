package com.tendoarisu.opentowan.mixin;

import com.tendoarisu.opentowan.config.OpenToWanConfig;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.p2p.FriendJoinHandler;
import net.minecraft.client.multiplayer.p2p.P2PManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FriendJoinHandler.class)
public abstract class FriendJoinHandlerMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    @Final
    private P2PManager manager;

    @Inject(method = "handleJoinRequest", at = @At("HEAD"), cancellable = true)
    private void opentowan$autoAcceptJoinRequest(final UUID fromPmid, final String sessionId, final CallbackInfo ci) {
        if (!OpenToWanConfig.get().autoAcceptWorldJoinRequests()
            || !this.manager.isHostingP2P()
            || !this.minecraft.getPlayerSocialManager().isFriendsPmid(fromPmid)
            || this.minecraft.getPlayerSocialManager().getPresenceHandler().isInvitedPmid(fromPmid)) {
            return;
        }

        this.opentowan$sendJoinAccepted(fromPmid, sessionId).exceptionally(error -> null);
        ci.cancel();
    }

    @Invoker("sendJoinAccepted")
    protected abstract CompletableFuture<Void> opentowan$sendJoinAccepted(UUID peerPmid, String sessionId);
}
