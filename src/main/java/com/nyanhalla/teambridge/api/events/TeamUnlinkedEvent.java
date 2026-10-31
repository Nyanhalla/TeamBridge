package com.nyanhalla.teambridge.api.events;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import world.bentobox.bentobox.database.objects.Island;

public class TeamUnlinkedEvent extends Event {

    private static final HandlerList handlers = new HandlerList();

    private final Island island;
    private final Player unlinkedBy;

    public TeamUnlinkedEvent(Island island, Player unlinkedBy) {
        this.island = island;
        this.unlinkedBy = unlinkedBy;
    }

    public Island getIsland() {
        return island;
    }

    public Player getUnlinkedBy() {
        return unlinkedBy;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }
}
