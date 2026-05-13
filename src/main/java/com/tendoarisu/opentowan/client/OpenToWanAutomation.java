package com.tendoarisu.opentowan.client;

import com.tendoarisu.opentowan.config.OpenToWanConfig;
import com.tendoarisu.opentowan.mixin.PlayerSocialManagerAccessor;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.social.PlayerSocialManager;

public final class OpenToWanAutomation {
    private static final int FRIEND_REQUEST_CHECK_INTERVAL_TICKS = 20 * 10;
    private static final Set<UUID> PENDING_FRIEND_ACCEPTS = new HashSet<>();
    private static int friendRequestCheckCooldown;
    private static volatile boolean friendListRefreshInFlight;

    private OpenToWanAutomation() {
    }

    public static void tick(final Minecraft minecraft) {
        if (!OpenToWanConfig.get().autoAcceptFriendRequests()) {
            friendRequestCheckCooldown = 0;
            friendListRefreshInFlight = false;
            PENDING_FRIEND_ACCEPTS.clear();
            return;
        }

        if (friendRequestCheckCooldown-- > 0) {
            return;
        }

        friendRequestCheckCooldown = FRIEND_REQUEST_CHECK_INTERVAL_TICKS;
        acceptIncomingFriendRequests(minecraft);
        refreshFriendList(minecraft);
    }

    private static void refreshFriendList(final Minecraft minecraft) {
        PlayerSocialManager socialManager = minecraft.getPlayerSocialManager();
        if (!socialManager.isFriendListEnabled() || friendListRefreshInFlight) {
            return;
        }

        friendListRefreshInFlight = true;
        ((PlayerSocialManagerAccessor)socialManager).opentowan$getRemoteFriendListUpdateHandler()
            .forceUpdate()
            .whenComplete((unused, error) -> {
                friendListRefreshInFlight = false;
                minecraft.execute(() -> {
                    if (OpenToWanConfig.get().autoAcceptFriendRequests()) {
                        acceptIncomingFriendRequests(minecraft);
                    }
                });
            });
    }

    private static void acceptIncomingFriendRequests(final Minecraft minecraft) {
        PlayerSocialManager socialManager = minecraft.getPlayerSocialManager();
        if (!socialManager.isFriendListEnabled()) {
            return;
        }

        for (PlayerSocialManager.PlayerData request : socialManager.getIncomingRequests()) {
            UUID id = request.id();
            if (!PENDING_FRIEND_ACCEPTS.add(id)) {
                continue;
            }

            socialManager.acceptIncomingFriendRequest(id).whenComplete((result, error) -> PENDING_FRIEND_ACCEPTS.remove(id));
        }
    }
}
