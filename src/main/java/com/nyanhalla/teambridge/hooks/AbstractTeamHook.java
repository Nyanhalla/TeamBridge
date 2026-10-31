package com.nyanhalla.teambridge.hooks;

import com.nyanhalla.teambridge.TeamBridge;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.eclipse.jdt.annotation.Nullable;

import java.util.Set;
import java.util.UUID;

public abstract class AbstractTeamHook implements Listener {

    protected final TeamBridge addon;
    protected final String pluginName;
    protected boolean enabled = false;

    protected AbstractTeamHook(TeamBridge addon, String pluginName) {
        this.addon = addon;
        this.pluginName = pluginName;
    }

    public abstract void onEnable();
    public abstract void onDisable();

    /**
     * Get the name of the external team a player is in
     */
    @Nullable
    public abstract String getPlayerTeamId(Player player);

    /**
     * Get the name of the external team
     */
    @Nullable
    public abstract String getTeamName(String teamId);

    /**
     * Get all members of an external team
     */
    @Nullable
    public abstract Set<UUID> getTeamMembers(String teamId);

    /**
     * Get the owner(s) of an external team
     */
    @Nullable
    public abstract Set<UUID> getTeamOwners(String teamId);

    /**
     * Add a player to an external team
     */
    public abstract boolean addPlayerToTeam(Player player, String teamId);

    /**
     * Remove a player from an external team
     */
    public abstract boolean removePlayerFromTeam(Player player, String teamId);

    /**
     * Check if a player is in a specific team
     */
    public abstract boolean isPlayerInTeam(Player player, String teamId);

    /**
     * Check if a team exists
     */
    public abstract boolean teamExists(String teamId);

    public String getPluginName() {
        return pluginName;
    }

    public boolean isEnabled() {
        return enabled;
    }

    protected void debug(String message) {
        addon.debug("[" + pluginName + "] " + message);
    }

    protected void info(String message) {
        addon.getLogger().info("[" + pluginName + "] " + message);
    }

    protected void warning(String message) {
        addon.getLogger().warning("[" + pluginName + "] " + message);
    }

    /**
     * Check if this hook's plugin is installed and enabled
     */
    public boolean isPluginInstalled() {
        return Bukkit.getPluginManager().getPlugin(pluginName) != null;
    }
}
