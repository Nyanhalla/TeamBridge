package com.bentobox.bentobox.api.user;

import org.bukkit.entity.Player;

import java.util.UUID;

public class User {

    private final Player player;

    public static User getInstance(Player player) {
        return new User(player);
    }

    public User(Player player) {
        this.player = player;
    }

    public Player getPlayer() { return player; }
    public UUID getUniqueId() { return player.getUniqueId(); }
    public String getName() { return player.getName(); }

    public boolean hasPermission(String permission) {
        return player.hasPermission(permission);
    }

    public void sendMessage(String message) {
        player.sendMessage(message);
    }
}
