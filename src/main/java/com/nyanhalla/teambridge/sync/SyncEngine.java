package com.nyanhalla.teambridge.sync;

import com.nyanhalla.teambridge.TeamBridge;
import com.nyanhalla.teambridge.api.events.TeamSyncEvent;
import com.nyanhalla.teambridge.hooks.AbstractTeamHook;
import com.nyanhalla.teambridge.hooks.HookManager;
import com.nyanhalla.teambridge.storage.LinkStore;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import world.bentobox.bentobox.database.objects.Island;
import world.bentobox.bentobox.managers.RanksManager;

import java.util.*;

public class SyncEngine {

    private final TeamBridge addon;
    private final HookManager hookManager;
    private final LinkStore linkStore;

    public SyncEngine(TeamBridge addon) {
        this.addon = addon;
        this.hookManager = addon.getHookManager();
        this.linkStore = addon.getLinkStore();
    }

    /**
     * Sync an island with its linked external team
     */
    public void syncIsland(Island island, SyncDirection direction) {
        Optional<LinkStore.IslandLink> linkOpt = linkStore.getLink(island.getUniqueId().toString());
        if (linkOpt.isEmpty()) {
            addon.debug("Island has no link, skipping sync: " + island.getUniqueId());
            return;
        }

        LinkStore.IslandLink link = linkOpt.get();
        Optional<AbstractTeamHook> hookOpt = hookManager.getHook(link.getExternalPlugin());
        if (hookOpt.isEmpty()) {
            addon.getLogger().warning("[TeamBridge] Hook not found for plugin: " + link.getExternalPlugin());
            return;
        }

        AbstractTeamHook hook = hookOpt.get();

        Set<UUID> addedPlayers = new HashSet<>();
        Set<UUID> removedPlayers = new HashSet<>();

        if (direction == SyncDirection.TO_EXTERNAL || direction == SyncDirection.BIDIRECTIONAL) {
            syncToExternal(island, hook, link.getExternalTeamId(), addedPlayers, removedPlayers);
        }

        if (direction == SyncDirection.FROM_EXTERNAL || direction == SyncDirection.BIDIRECTIONAL) {
            syncFromExternal(island, hook, link.getExternalTeamId(), addedPlayers, removedPlayers);
        }

        // Fire event if there were changes
        if (!addedPlayers.isEmpty() || !removedPlayers.isEmpty()) {
            TeamSyncEvent event = new TeamSyncEvent(island, addedPlayers, removedPlayers, direction.name());
            Bukkit.getPluginManager().callEvent(event);
        }
    }

    /**
     * Sync a player to the external team
     */
    public void syncPlayerToExternal(Player player, Island island) {
        Optional<LinkStore.IslandLink> linkOpt = linkStore.getLink(island.getUniqueId().toString());
        if (linkOpt.isEmpty()) {
            return;
        }

        LinkStore.IslandLink link = linkOpt.get();
        Optional<AbstractTeamHook> hookOpt = hookManager.getHook(link.getExternalPlugin());
        if (hookOpt.isEmpty()) {
            return;
        }

        AbstractTeamHook hook = hookOpt.get();

        if (!hook.isPlayerInTeam(player, link.getExternalTeamId())) {
            hook.addPlayerToTeam(player, link.getExternalTeamId());
            addon.debug("Added player to external team: " + player.getName() + " -> " + link.getExternalTeamId());
        }
    }

    /**
     * Sync a player from the external team (removal)
     */
    public void syncPlayerFromExternal(Player player, Island island) {
        Optional<LinkStore.IslandLink> linkOpt = linkStore.getLink(island.getUniqueId().toString());
        if (linkOpt.isEmpty()) {
            return;
        }

        LinkStore.IslandLink link = linkOpt.get();
        Optional<AbstractTeamHook> hookOpt = hookManager.getHook(link.getExternalPlugin());
        if (hookOpt.isEmpty()) {
            return;
        }

        AbstractTeamHook hook = hookOpt.get();

        // Check if player is member of island
        // Only remove if player is not owner
        if (!island.getOwner().equals(player.getUniqueId()) && hook.isPlayerInTeam(player, link.getExternalTeamId())) {
            hook.removePlayerFromTeam(player, link.getExternalTeamId());
            addon.debug("Removed player from external team: " + player.getName());
        }
    }

    private void syncToExternal(Island island, AbstractTeamHook hook, String teamId,
                                Set<UUID> addedPlayers, Set<UUID> removedPlayers) {
        Set<UUID> islandMembers = new HashSet<>(island.getMembers().keySet());
        Set<UUID> teamMembers = hook.getTeamMembers(teamId);

        if (teamMembers == null) {
            teamMembers = new HashSet<>();
        }

        // Add island members to external team
        for (UUID member : islandMembers) {
            if (!teamMembers.contains(member)) {
                Player player = Bukkit.getPlayer(member);
                if (player != null) {
                    if (hook.addPlayerToTeam(player, teamId)) {
                        addedPlayers.add(member);
                        addon.debug("Synced to external: added " + player.getName());
                    }
                }
            }
        }
    }

    private void syncFromExternal(Island island, AbstractTeamHook hook, String teamId,
                                  Set<UUID> addedPlayers, Set<UUID> removedPlayers) {
        Set<UUID> islandMembers = new HashSet<>(island.getMembers().keySet());
        Set<UUID> teamMembers = hook.getTeamMembers(teamId);

        if (teamMembers == null) {
            return;
        }

        // Remove from island if they're in external team but not in island
        for (UUID member : teamMembers) {
            if (!islandMembers.contains(member)) {
                Player player = Bukkit.getPlayer(member);
                if (player != null) {
                    // Check player rank in island
                    int rank = island.getRank(player.getUniqueId());
                    // Don't remove owners
                    if (!player.getUniqueId().equals(island.getOwner()) && rank < RanksManager.OWNER_RANK) {
                        // This would be handled by BentoBox's own team management
                        removedPlayers.add(member);
                        addon.debug("Synced from external: pending removal of " + player.getName());
                    }
                }
            }
        }
    }

    /**
     * Schedule a delayed sync to avoid race conditions
     */
    public void scheduleSync(Island island, SyncDirection direction, int delayTicks) {
        new BukkitRunnable() {
            @Override
            public void run() {
                syncIsland(island, direction);
            }
        }.runTaskLater(addon.getPlugin(), delayTicks);
    }
}
