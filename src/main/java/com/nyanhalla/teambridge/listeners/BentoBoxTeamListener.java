package com.nyanhalla.teambridge.listeners;

import com.nyanhalla.teambridge.TeamBridge;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import world.bentobox.bentobox.api.events.team.TeamJoinEvent;
import world.bentobox.bentobox.api.events.team.TeamKickEvent;
import world.bentobox.bentobox.api.events.team.TeamLeaveEvent;
import world.bentobox.bentobox.database.objects.Island;

public class BentoBoxTeamListener implements Listener {

    private final TeamBridge addon;

    public BentoBoxTeamListener(TeamBridge addon) {
        this.addon = addon;
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onTeamJoin(TeamJoinEvent event) {
        if (event.isCancelled()) return;

        Island island = event.getIsland();
        Player player = Bukkit.getPlayer(event.getPlayerUUID());

        if (island == null || player == null) return;

        addon.debug("TeamJoin event: " + player.getName() + " joined island " + island.getUniqueId());

        if (addon.getSettings().isAutoSyncOnJoin()) {
            addon.getSyncEngine().syncPlayerToExternal(player, island);
        }
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onTeamLeave(TeamLeaveEvent event) {
        if (event.isCancelled()) return;

        Island island = event.getIsland();
        Player player = Bukkit.getPlayer(event.getPlayerUUID());

        if (island == null || player == null) return;

        addon.debug("TeamLeave event: " + player.getName() + " left island " + island.getUniqueId());

        if (addon.getSettings().isAutoSyncOnJoin()) {
            addon.getSyncEngine().syncPlayerFromExternal(player, island);
        }
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onTeamKick(TeamKickEvent event) {
        if (event.isCancelled()) return;

        Island island = event.getIsland();
        Player kickedPlayer = Bukkit.getPlayer(event.getPlayerUUID());

        if (island == null || kickedPlayer == null) return;

        addon.debug("TeamKick event: " + kickedPlayer.getName() + " kicked from island " + island.getUniqueId());
    }
}
