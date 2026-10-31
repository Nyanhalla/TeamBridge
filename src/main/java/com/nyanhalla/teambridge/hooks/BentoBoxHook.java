package com.nyanhalla.teambridge.hooks;

import com.nyanhalla.teambridge.TeamBridge;
import org.bukkit.event.Listener;

public class BentoBoxHook implements Listener {

    private final TeamBridge addon;

    public BentoBoxHook(TeamBridge addon) {
        this.addon = addon;
    }

    public void register() {
        addon.getLogger().info("[TeamBridge] BentoBox hook registered.");
    }

    // These are handled by listeners in the listeners package
    // This class is kept for potential future extensibility
}
