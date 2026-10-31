package com.bentobox.bentobox.api.events;

import com.bentobox.bentobox.api.islands.Island;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class TeamEvent {

    private abstract static class BaseTeamEvent extends Event implements Cancellable {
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

    public static class JoinEvent extends BaseTeamEvent {
        private final Island island;
        private final Player player;

        public JoinEvent(Island island, Player player) {
            this.island = island;
            this.player = player;
        }

        public Island getIsland() { return island; }
        public Player getPlayer() { return player; }
    }

    public static class LeaveEvent extends BaseTeamEvent {
        private final Island island;
        private final Player player;

        public LeaveEvent(Island island, Player player) {
            this.island = island;
            this.player = player;
        }

        public Island getIsland() { return island; }
        public Player getPlayer() { return player; }
    }

    public static class KickEvent extends BaseTeamEvent {
        private final Island island;
        private final Player player;

        public KickEvent(Island island, Player player) {
            this.island = island;
            this.player = player;
        }

        public Island getIsland() { return island; }
        public Player getPlayer() { return player; }
    }

    public static class InviteEvent extends BaseTeamEvent {
        private final Island island;

        public InviteEvent(Island island) {
            this.island = island;
        }

        public Island getIsland() { return island; }
    }
}
