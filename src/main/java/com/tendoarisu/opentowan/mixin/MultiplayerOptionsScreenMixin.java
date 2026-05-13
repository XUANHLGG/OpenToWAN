package com.tendoarisu.opentowan.mixin;

import com.tendoarisu.opentowan.config.OpenToWanConfig;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.MultiplayerOptionsScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionSet;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiplayerOptionsScreen.class)
public abstract class MultiplayerOptionsScreenMixin extends Screen {
    private static final Component MAX_PLAYERS_LABEL = Component.translatable("opentowan.options.max_players");
    private static final Component HOST_PERMISSIONS_LABEL = Component.translatable("opentowan.options.host_permissions");
    private static final Component FRIEND_REQUESTS_LABEL = Component.translatable("opentowan.options.friend_requests");
    private static final Component JOIN_REQUESTS_LABEL = Component.translatable("opentowan.options.join_requests");
    private static final Component AUTO_ACCEPT_VALUE = Component.translatable("opentowan.options.auto_accept");
    private static final Component MANUAL_ACCEPT_VALUE = Component.translatable("opentowan.options.manual_accept");

    @Shadow
    @Final
    private HeaderAndFooterLayout layout;

    private LinearLayout opentowan$content;

    private MultiplayerOptionsScreenMixin(final Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("HEAD"))
    private void opentowan$clearCapturedContent(final CallbackInfo ci) {
        this.opentowan$content = null;
    }

    @Redirect(
        method = "init",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/layouts/HeaderAndFooterLayout;addToContents(Lnet/minecraft/client/gui/layouts/LayoutElement;)Lnet/minecraft/client/gui/layouts/LayoutElement;"
        )
    )
    private <T extends LayoutElement> T opentowan$captureContent(final HeaderAndFooterLayout layout, final T child) {
        if (child instanceof LinearLayout content) {
            this.opentowan$content = content;
        }

        return layout.addToContents(child);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void opentowan$addOptions(final CallbackInfo ci) {
        if (this.opentowan$content == null) {
            return;
        }

        OpenToWanConfig config = OpenToWanConfig.get();
        IntegratedServer singleplayerServer = this.minecraft.getSingleplayerServer();
        LinearLayout serverRow = LinearLayout.horizontal().spacing(8);
        serverRow.defaultCellSetting().alignVerticallyMiddle();
        serverRow.addChild(new StringWidget(MAX_PLAYERS_LABEL, this.font));

        EditBox maxPlayers = new EditBox(this.font, 72, 20, MAX_PLAYERS_LABEL);
        maxPlayers.setMaxLength(10);
        maxPlayers.setValue(Integer.toString(config.maxPlayers()));
        maxPlayers.setResponder(value -> this.opentowan$setMaxPlayers(maxPlayers, value));
        serverRow.addChild(maxPlayers);
        serverRow.addChild(
            CycleButton.onOffBuilder(config.hostHasOwnerPermissions())
                .create(0, 0, 150, 20, HOST_PERMISSIONS_LABEL, (button, value) -> {
                    config.setHostHasOwnerPermissions(value);
                    OpenToWanConfig.save();
                    this.opentowan$refreshPermissions(singleplayerServer);
                })
        );

        LinearLayout requestRow = LinearLayout.horizontal().spacing(8);
        requestRow.defaultCellSetting().alignHorizontallyCenter();
        requestRow.addChild(
            CycleButton.booleanBuilder(AUTO_ACCEPT_VALUE, MANUAL_ACCEPT_VALUE, config.autoAcceptFriendRequests())
                .create(0, 0, 150, 20, FRIEND_REQUESTS_LABEL, (button, value) -> {
                    config.setAutoAcceptFriendRequests(value);
                    OpenToWanConfig.save();
                })
        );
        requestRow.addChild(
            CycleButton.booleanBuilder(AUTO_ACCEPT_VALUE, MANUAL_ACCEPT_VALUE, config.autoAcceptWorldJoinRequests())
                .create(0, 0, 150, 20, JOIN_REQUESTS_LABEL, (button, value) -> {
                    config.setAutoAcceptWorldJoinRequests(value);
                    OpenToWanConfig.save();
                })
        );

        this.opentowan$content.addChild(serverRow);
        this.opentowan$content.addChild(requestRow);
        serverRow.visitWidgets(this::addRenderableWidget);
        requestRow.visitWidgets(this::addRenderableWidget);
        this.repositionElements();
    }

    private void opentowan$refreshPermissions(final IntegratedServer server) {
        if (server == null) {
            return;
        }

        if (this.minecraft.player != null) {
            PermissionSet permissions = server.getProfilePermissions(this.minecraft.player.nameAndId());
            this.minecraft.player.setPermissions(permissions);
            this.minecraft.player.refreshChatAbilities();
        }

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            server.getPlayerList().sendPlayerPermissionLevel(player);
        }
    }

    private void opentowan$setMaxPlayers(final EditBox box, final String value) {
        try {
            long parsed = Long.parseLong(value.trim());
            if (parsed < OpenToWanConfig.MIN_PLAYERS || parsed > OpenToWanConfig.MAX_PLAYERS) {
                throw new NumberFormatException();
            }

            OpenToWanConfig.get().setMaxPlayers((int)parsed);
            OpenToWanConfig.save();
            box.setTextColor(-2039584);
            box.setTooltip(null);
        } catch (NumberFormatException ignored) {
            box.setTextColor(-2142128);
            box.setTooltip(
                Tooltip.create(Component.translatable("opentowan.options.max_players.invalid", OpenToWanConfig.MIN_PLAYERS, OpenToWanConfig.MAX_PLAYERS))
            );
        }
    }
}
