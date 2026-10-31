package com.bentobox.bentobox.api.events;

import com.bentobox.bentobox.api.islands.Island;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class IslandEvent {

    private abstract static class BaseIslandEvent extends Event implements Cancellable {
        private static final HandlerList HANDLERS = new HandlerList();
        private boolean cancelled;

        @Override
        public HandlerList getHandlers() {
            return HANDLERS;
        }

        public static HandlerList getHandlerList() {
            return HANDLERS;
        }

        @Override
        public boolean isCancelled() {
            return cancelled;
        }

        @Override
        public void setCancelled(boolean cancelled) {
            this.cancelled = cancelled;
        }
    }

    public static class CreateEvent extends BaseIslandEvent {
        private final Island island;

        public CreateEvent(Island island) {
            this.island = island;
        }

        public Island getIsland() { return island; }
    }

    public static class DeleteEvent extends BaseIslandEvent {
        private final Island island;

        public DeleteEvent(Island island) {
            this.island = island;
        }

        public Island getIsland() { return island; }
    }

    public static class ResetEvent extends BaseIslandEvent {
        private final Island island;

        public ResetEvent(Island island) {
            this.island = island;
        }

        public Island getIsland() { return island; }
    }
}
