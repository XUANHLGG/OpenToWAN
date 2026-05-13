package com.tendoarisu.opentowan.mixin;

import com.tendoarisu.opentowan.config.OpenToWanConfig;
import net.minecraft.client.server.IntegratedServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(IntegratedServer.class)
public abstract class IntegratedServerMixin {
    @Inject(method = "getMaxPlayers", at = @At("HEAD"), cancellable = true)
    private void opentowan$getMaxPlayers(final CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(OpenToWanConfig.get().maxPlayers());
    }
}
