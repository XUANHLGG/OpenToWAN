package com.tendoarisu.opentowan.mixin;

import net.minecraft.client.gui.screens.social.PlayerSocialManager;
import net.minecraft.client.gui.screens.social.RemoteFriendListUpdateHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PlayerSocialManager.class)
public interface PlayerSocialManagerAccessor {
    @Accessor("remoteFriendListUpdateHandler")
    RemoteFriendListUpdateHandler opentowan$getRemoteFriendListUpdateHandler();
}
