package com.nyanhalla.teambridge.listeners;

import com.nyanhalla.teambridge.TeamBridge;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import world.bentobox.bentobox.api.events.island.IslandCreateEvent;
import world.bentobox.bentobox.api.events.island.IslandDeleteEvent;
import world.bentobox.bentobox.api.events.island.IslandResetEvent;

public class BentoBoxIslandListener implements Listener {

    private final TeamBridge addon;

    public BentoBoxIslandListener(TeamBridge addon) {
        this.addon = addon;
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onIslandCreate(IslandCreateEvent event) {
        if (event.isCancelled()) return;

        addon.debug("Island created: " + event.getIsland().getUniqueId());
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onIslandDelete(IslandDeleteEvent event) {
        if (event.isCancelled()) return;

        addon.debug("Island deleted: " + event.getIsland().getUniqueId());

        String islandUuid = event.getIsland().getUniqueId().toString();
        if (addon.getLinkStore().getLink(islandUuid).isPresent()) {
            addon.getLinkStore().removeLink(islandUuid);
            addon.debug("Removed link for deleted island: " + islandUuid);
        }
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onIslandReset(IslandResetEvent event) {
        if (event.isCancelled()) return;

        addon.debug("Island reset: " + event.getIsland().getUniqueId());
    }
}
