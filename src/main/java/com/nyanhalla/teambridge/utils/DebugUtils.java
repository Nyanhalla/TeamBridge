package com.nyanhalla.teambridge.utils;

import com.nyanhalla.teambridge.TeamBridge;

public class DebugUtils {

    private final TeamBridge addon;
    private boolean debug;

    public DebugUtils(TeamBridge addon) {
        this.addon = addon;
        this.debug = addon.isDebug();
    }

    public void setDebug(boolean debug) {
        this.debug = debug;
    }

    public boolean isDebug() {
        return debug;
    }

    public void debug(String message) {
        if (debug) {
            addon.getLogger().info("[DEBUG] " + message);
        }
    }

    public void debug(String message, Object... args) {
        if (debug) {
            addon.getLogger().info("[DEBUG] " + String.format(message, args));
        }
    }

    public void info(String message) {
        addon.getLogger().info(message);
    }

    public void warning(String message) {
        addon.getLogger().warning(message);
    }

    public void severe(String message) {
        addon.getLogger().severe(message);
    }
}
