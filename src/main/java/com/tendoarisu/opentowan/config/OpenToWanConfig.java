package com.tendoarisu.opentowan.config;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public final class OpenToWanConfig {
    public static final int MIN_PLAYERS = 1;
    public static final int MAX_PLAYERS = Integer.MAX_VALUE;
    public static final int DEFAULT_MAX_PLAYERS = 8;

    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("opentowan.properties");
    private static final OpenToWanConfig INSTANCE = new OpenToWanConfig();

    private int maxPlayers = DEFAULT_MAX_PLAYERS;
    private boolean hostHasOwnerPermissions = true;
    private boolean autoAcceptFriendRequests;
    private boolean autoAcceptWorldJoinRequests;

    private OpenToWanConfig() {
    }

    public static OpenToWanConfig get() {
        return INSTANCE;
    }

    public static void load() {
        Properties properties = new Properties();
        if (Files.exists(PATH)) {
            try (Reader reader = Files.newBufferedReader(PATH)) {
                properties.load(reader);
            } catch (IOException ignored) {
            }
        }

        INSTANCE.maxPlayers = clamp(parseInt(properties.getProperty("maxPlayers"), DEFAULT_MAX_PLAYERS), MIN_PLAYERS, MAX_PLAYERS);
        INSTANCE.hostHasOwnerPermissions = Boolean.parseBoolean(properties.getProperty("hostHasOwnerPermissions", "true"));
        INSTANCE.autoAcceptFriendRequests = Boolean.parseBoolean(properties.getProperty("autoAcceptFriendRequests", "false"));
        INSTANCE.autoAcceptWorldJoinRequests = Boolean.parseBoolean(properties.getProperty("autoAcceptWorldJoinRequests", "false"));
        save();
    }

    public static void save() {
        Properties properties = new Properties();
        properties.setProperty("maxPlayers", Integer.toString(INSTANCE.maxPlayers));
        properties.setProperty("hostHasOwnerPermissions", Boolean.toString(INSTANCE.hostHasOwnerPermissions));
        properties.setProperty("autoAcceptFriendRequests", Boolean.toString(INSTANCE.autoAcceptFriendRequests));
        properties.setProperty("autoAcceptWorldJoinRequests", Boolean.toString(INSTANCE.autoAcceptWorldJoinRequests));

        try {
            Files.createDirectories(PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(PATH)) {
                properties.store(writer, "OpenToWAN configuration");
            }
        } catch (IOException ignored) {
        }
    }

    public int maxPlayers() {
        return this.maxPlayers;
    }

    public void setMaxPlayers(final int maxPlayers) {
        this.maxPlayers = clamp(maxPlayers, MIN_PLAYERS, MAX_PLAYERS);
    }

    public boolean hostHasOwnerPermissions() {
        return this.hostHasOwnerPermissions;
    }

    public void setHostHasOwnerPermissions(final boolean hostHasOwnerPermissions) {
        this.hostHasOwnerPermissions = hostHasOwnerPermissions;
    }

    public boolean autoAcceptFriendRequests() {
        return this.autoAcceptFriendRequests;
    }

    public void setAutoAcceptFriendRequests(final boolean autoAcceptFriendRequests) {
        this.autoAcceptFriendRequests = autoAcceptFriendRequests;
    }

    public boolean autoAcceptWorldJoinRequests() {
        return this.autoAcceptWorldJoinRequests;
    }

    public void setAutoAcceptWorldJoinRequests(final boolean autoAcceptWorldJoinRequests) {
        this.autoAcceptWorldJoinRequests = autoAcceptWorldJoinRequests;
    }

    private static int parseInt(final String value, final int fallback) {
        if (value == null) {
            return fallback;
        }

        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static int clamp(final int value, final int min, final int max) {
        return Math.max(min, Math.min(max, value));
    }
}
