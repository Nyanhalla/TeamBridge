package com.nyanhalla.teambridge.api;

import com.nyanhalla.teambridge.TeamBridge;
import com.nyanhalla.teambridge.hooks.AbstractTeamHook;
import com.nyanhalla.teambridge.hooks.HookManager;
import com.nyanhalla.teambridge.storage.LinkStore;
import com.nyanhalla.teambridge.sync.SyncDirection;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import world.bentobox.bentobox.database.objects.Island;
import world.bentobox.bentobox.managers.RanksManager;

import java.util.*;

public class TeamBridgeAPI {

    private final TeamBridge addon;

    public TeamBridgeAPI(TeamBridge addon) {
        this.addon = addon;
    }

    /**
     * Get the unified team for a player (crosses BentoBox + external)
     */
    public Optional<UnifiedTeam> getUnifiedTeam(Player player) {
        // First check BentoBox island
        var islandOpt = addon.getIslandsManager().getIslandAt(player.getLocation());
        Island island = addon.getIslandsManager().getIslandAt(player.getLocation())
                .orElse(addon.getIslandsManager().getIsland(player.getWorld(), player.getUniqueId()));

        if (island == null) {
            return Optional.empty();
        }

        var linkOpt = addon.getLinkStore().getLink(island.getUniqueId().toString());

        if (linkOpt.isEmpty()) {
            return Optional.empty();
        }

        LinkStore.IslandLink link = linkOpt.get();
        Optional<AbstractTeamHook> hookOpt = addon.getHookManager().getHook(link.getExternalPlugin());

        if (hookOpt.isEmpty()) {
            return Optional.empty();
        }

        AbstractTeamHook hook = hookOpt.get();
        String teamId = link.getExternalTeamId();

        Set<UUID> members = hook.getTeamMembers(teamId);
        Set<UUID> owners = hook.getTeamOwners(teamId);
        String teamName = hook.getTeamName(teamId);
        UUID islandOwner = island.getOwner();

        if (members == null) {
            members = new HashSet<>();
        }
        if (owners == null) {
            owners = new HashSet<>();
        }

        return Optional.of(new UnifiedTeam(teamId, link.getExternalPlugin(), teamName, members, owners, islandOwner));
    }

    /**
     * Get all islands linked to an external team
     */
    public Set<Island> getIslandsByExternalTeam(String teamId) {
        Set<Island> islands = new HashSet<>();

        for (LinkStore.IslandLink link : addon.getLinkStore().getAllLinks()) {
            if (link.getExternalTeamId().equals(teamId)) {
                Island linkedIsland = addon.getIslandsManager().getIslandById(link.getIslandUuid()).orElse(null);
                if (linkedIsland != null) {
                    islands.add(linkedIsland);
                }
            }
        }

        return islands;
    }

    /**
     * Link an island to an external team
     */
    public boolean linkIsland(Island island, String externalTeamId) {
        Optional<AbstractTeamHook> hookOpt = addon.getHookManager().getActiveHook();
        if (hookOpt.isEmpty()) {
            return false;
        }

        AbstractTeamHook hook = hookOpt.get();
        String teamName = hook.getTeamName(externalTeamId);
        Player owner = Bukkit.getPlayer(island.getOwner());

        return addon.getBridgeManager().linkIsland(island, externalTeamId, teamName, owner);
    }

    /**
     * Get the external team associated with an island
     */
    public Optional<ExternalTeamRef> getExternalTeam(Island island) {
        return addon.getLinkStore().getLink(island.getUniqueId().toString())
            .map(link -> new ExternalTeamRef(link.getExternalPlugin(), link.getExternalTeamId(), link.getExternalTeamName()));
    }

    /**
     * Check if two players are in the same team structure
     */
    public boolean areInSameTeam(Player playerA, Player playerB) {
        Optional<UnifiedTeam> teamA = getUnifiedTeam(playerA);
        Optional<UnifiedTeam> teamB = getUnifiedTeam(playerB);

        if (teamA.isEmpty() || teamB.isEmpty()) {
            return false;
        }

        return teamA.get().getExternalTeamId().equals(teamB.get().getExternalTeamId()) &&
               teamA.get().getExternalPlugin().equals(teamB.get().getExternalPlugin());
    }

    /**
     * Handle external team join event
     */
    public void onExternalTeamJoin(Player player, String pluginName, String teamId) {
        HookManager hookManager = addon.getHookManager();
        Optional<AbstractTeamHook> hookOpt = hookManager.getHook(pluginName);
        if (hookOpt.isEmpty()) {
            return;
        }

        AbstractTeamHook hook = hookOpt.get();

        // Find island linked to this team
        for (LinkStore.IslandLink link : addon.getLinkStore().getAllLinks()) {
            if (link.getExternalTeamId().equals(teamId) && link.getExternalPlugin().equals(pluginName)) {
                Island linkedIsland = addon.getIslandsManager().getIslandById(link.getIslandUuid()).orElse(null);
                if (linkedIsland != null) {
                    // Add player to island based on settings
                    var syncSettings = addon.getSettings().getSync().getOnExternalTeamJoin();
                    if (syncSettings.isAddToBentoIsland()) {
                        linkedIsland.addMember(player.getUniqueId());
                        addon.debug("Added " + player.getName() + " to island from external team join");
                    }
                }
                break;
            }
        }
    }

    /**
     * Handle external team leave event
     */
    public void onExternalTeamLeave(Player player, String pluginName) {
        HookManager hookManager = addon.getHookManager();
        Optional<AbstractTeamHook> hookOpt = hookManager.getHook(pluginName);
        if (hookOpt.isEmpty()) {
            return;
        }

        AbstractTeamHook hook = hookOpt.get();
        String teamId = hook.getPlayerTeamId(player);

        if (teamId == null) {
            return;
        }

        // Find island linked to this team
        for (LinkStore.IslandLink link : addon.getLinkStore().getAllLinks()) {
            if (link.getExternalTeamId().equals(teamId) && link.getExternalPlugin().equals(pluginName)) {
                Island linkedIsland = addon.getIslandsManager().getIslandById(link.getIslandUuid()).orElse(null);
                if (linkedIsland != null) {
                    var syncSettings = addon.getSettings().getSync().getOnExternalTeamLeave();
                    if (syncSettings.isRemoveFromBentoIsland()) {
                        int rank = linkedIsland.getRank(player.getUniqueId());
                        if (rank < RanksManager.OWNER_RANK) {
                            linkedIsland.removeMember(player.getUniqueId());
                            addon.debug("Removed " + player.getName() + " from island from external team leave");
                        }
                    }
                }
                break;
            }
        }
    }

    /**
     * Reference to an external team
     */
    public static class ExternalTeamRef {
        private final String plugin;
        private final String teamId;
        private final String teamName;

        public ExternalTeamRef(String plugin, String teamId, String teamName) {
            this.plugin = plugin;
            this.teamId = teamId;
            this.teamName = teamName;
        }

        public String getPlugin() { return plugin; }
        public String getTeamId() { return teamId; }
        public String getTeamName() { return teamName; }
    }
}
