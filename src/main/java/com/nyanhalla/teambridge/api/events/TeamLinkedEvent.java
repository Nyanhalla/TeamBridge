package com.nyanhalla.teambridge.api.events;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import world.bentobox.bentobox.database.objects.Island;

public class TeamLinkedEvent extends Event {

    private static final HandlerList handlers = new HandlerList();

    private final Island island;
    private final String externalPlugin;
    private final String externalTeamId;
    private final Player linkedBy;

    public TeamLinkedEvent(Island island, String externalPlugin, String externalTeamId, Player linkedBy) {
        this.island = island;
        this.externalPlugin = externalPlugin;
        this.externalTeamId = externalTeamId;
        this.linkedBy = linkedBy;
    }

    public Island getIsland() {
        return island;
    }

    public String getExternalPlugin() {
        return externalPlugin;
    }

    public String getExternalTeamId() {
        return externalTeamId;
    }

    public Player getLinkedBy() {
        return linkedBy;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }
}
