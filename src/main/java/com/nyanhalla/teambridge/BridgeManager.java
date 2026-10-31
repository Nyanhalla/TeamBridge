package com.nyanhalla.teambridge;

import world.bentobox.bentobox.database.objects.Island;
import com.nyanhalla.teambridge.api.TeamBridgeAPI;
import com.nyanhalla.teambridge.api.events.TeamLinkedEvent;
import com.nyanhalla.teambridge.api.events.TeamUnlinkedEvent;
import com.nyanhalla.teambridge.hooks.AbstractTeamHook;
import com.nyanhalla.teambridge.storage.LinkStore;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Optional;

public class BridgeManager {

    private final TeamBridge addon;
    private final TeamBridgeAPI api;

    public BridgeManager(TeamBridge addon) {
        this.addon = addon;
        this.api = new TeamBridgeAPI(addon);
    }

    public TeamBridgeAPI getApi() {
        return api;
    }

    public boolean linkIsland(Island island, String externalTeamId, String externalTeamName, Player linkedBy) {
        if (island == null || externalTeamId == null || externalTeamId.isBlank()) {
            return false;
        }

        Optional<AbstractTeamHook> hookOpt = addon.getHookManager().getActiveHook();
        if (hookOpt.isEmpty()) {
            addon.debug("Cannot link island without an active external team hook.");
            return false;
        }

        AbstractTeamHook hook = hookOpt.get();
        if (!hook.teamExists(externalTeamId)) {
            addon.debug("External team does not exist: " + externalTeamId);
            return false;
        }

        String teamName = externalTeamName;
        if (teamName == null || teamName.isBlank()) {
            teamName = hook.getTeamName(externalTeamId);
        }
        if (teamName == null || teamName.isBlank()) {
            teamName = externalTeamId;
        }

        LinkStore.IslandLink link = new LinkStore.IslandLink(
            island.getUniqueId().toString(),
            hook.getPluginName(),
            externalTeamId,
            teamName,
            System.currentTimeMillis(),
            linkedBy != null ? linkedBy.getName() : "unknown",
            true
        );

        addon.getLinkStore().addLink(island.getUniqueId().toString(), link);
        addon.debug("Linked island " + island.getUniqueId() + " to " + hook.getPluginName() + ":" + externalTeamId);

        if (linkedBy != null) {
            Bukkit.getPluginManager().callEvent(new TeamLinkedEvent(island, hook.getPluginName(), externalTeamId, linkedBy));
        }

        if (addon.getSettings().isAutoSyncOnLink()) {
            addon.getSyncEngine().scheduleSync(island, com.nyanhalla.teambridge.sync.SyncDirection.BIDIRECTIONAL, addon.getSettings().getSyncDelayTicks());
        }

        return true;
    }

    public boolean unlinkIsland(Island island, Player unlinkedBy) {
        if (island == null) {
            return false;
        }

        String islandUuid = island.getUniqueId().toString();
        if (addon.getLinkStore().getLink(islandUuid).isEmpty()) {
            return false;
        }

        addon.getLinkStore().removeLink(islandUuid);
        addon.debug("Unlinked island " + islandUuid);

        if (unlinkedBy != null) {
            Bukkit.getPluginManager().callEvent(new TeamUnlinkedEvent(island, unlinkedBy));
        }

        return true;
    }
}
