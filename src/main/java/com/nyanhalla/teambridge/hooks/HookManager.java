package com.nyanhalla.teambridge.hooks;

import com.nyanhalla.teambridge.TeamBridge;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.*;

public class HookManager {

    private final TeamBridge addon;
    private final Map<String, AbstractTeamHook> hooks;
    private AbstractTeamHook activeHook;

    public HookManager(TeamBridge addon) {
        this.addon = addon;
        this.hooks = new HashMap<>();
    }

    public void initialize() {
        addon.getLogger().info("[TeamBridge] Initializing hook manager...");

        // Auto-detect and register hooks
        registerHook(new com.nyanhalla.teambridge.hooks.factionsuuid.FactionsUUIDHook(addon));
        registerHook(new com.nyanhalla.teambridge.hooks.kingdomsx.KingdomsXHook(addon));
        registerHook(new com.nyanhalla.teambridge.hooks.simpleclans.SimpleClansHook(addon));
        registerHook(new com.nyanhalla.teambridge.hooks.mcteams.McTeamsHook(addon));

        // Enable detected hooks
        for (Map.Entry<String, AbstractTeamHook> entry : hooks.entrySet()) {
            AbstractTeamHook hook = entry.getValue();
            String pluginKey = entry.getKey().toLowerCase();

            // Check if plugin is installed
            if (!hook.isPluginInstalled()) {
                addon.getLogger().info("[TeamBridge] " + hook.getPluginName() + " not detected, skipping...");
                continue;
            }

            // Check if enabled in config
            var pluginSettings = addon.getSettings().getPlugins().get(pluginKey);
            if (pluginSettings != null && !pluginSettings.isEnabled()) {
                addon.getLogger().info("[TeamBridge] " + hook.getPluginName() + " is disabled in config.");
                continue;
            }

            // Enable the hook
            try {
                hook.onEnable();
                addon.getLogger().info("[TeamBridge] Hook enabled: " + hook.getPluginName());
                if (activeHook == null) {
                    activeHook = hook;
                }
            } catch (Exception e) {
                addon.getLogger().warning("[TeamBridge] Failed to enable " + hook.getPluginName() + ": " + e.getMessage());
            }
        }

        if (activeHook == null) {
            addon.getLogger().warning("[TeamBridge] No external team plugin hooks were enabled!");
        } else {
            addon.getLogger().info("[TeamBridge] Active hook: " + activeHook.getPluginName());
        }
    }

    public void shutdown() {
        for (AbstractTeamHook hook : hooks.values()) {
            try {
                hook.onDisable();
            } catch (Exception e) {
                addon.getLogger().warning("[TeamBridge] Error disabling hook " + hook.getPluginName() + ": " + e.getMessage());
            }
        }
        hooks.clear();
        activeHook = null;
    }

    private void registerHook(AbstractTeamHook hook) {
        hooks.put(hook.getPluginName().toLowerCase(), hook);
    }

    public Optional<AbstractTeamHook> getHook(String pluginName) {
        return Optional.ofNullable(hooks.get(pluginName.toLowerCase()));
    }

    public Optional<AbstractTeamHook> getActiveHook() {
        return Optional.ofNullable(activeHook);
    }

    public Collection<AbstractTeamHook> getAllHooks() {
        return hooks.values();
    }

    public void setActiveHook(AbstractTeamHook hook) {
        this.activeHook = hook;
        addon.getLogger().info("[TeamBridge] Active hook set to: " + hook.getPluginName());
    }

    /**
     * Find the appropriate hook for a specific plugin
     */
    public Optional<AbstractTeamHook> findHookByPlayerTeam(Player player) {
        for (AbstractTeamHook hook : hooks.values()) {
            if (hook.isEnabled() && hook.getPlayerTeamId(player) != null) {
                return Optional.of(hook);
            }
        }
        return Optional.empty();
    }
}
