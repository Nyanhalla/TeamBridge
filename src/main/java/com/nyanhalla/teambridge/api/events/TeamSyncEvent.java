package com.nyanhalla.teambridge.api.events;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import world.bentobox.bentobox.database.objects.Island;

import java.util.Set;
import java.util.UUID;

public class TeamSyncEvent extends Event {

    private static final HandlerList handlers = new HandlerList();

    private final Island island;
    private final Set<UUID> addedPlayers;
    private final Set<UUID> removedPlayers;
    private final String source;

    public TeamSyncEvent(Island island, Set<UUID> addedPlayers, Set<UUID> removedPlayers, String source) {
        this.island = island;
        this.addedPlayers = addedPlayers;
        this.removedPlayers = removedPlayers;
        this.source = source;
    }

    public Island getIsland() {
        return island;
    }

    public Set<UUID> getAddedPlayers() {
        return addedPlayers;
    }

    public Set<UUID> getRemovedPlayers() {
        return removedPlayers;
    }

    public String getSource() {
        return source;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }
}
