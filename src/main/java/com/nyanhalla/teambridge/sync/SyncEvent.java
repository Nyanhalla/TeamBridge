package com.nyanhalla.teambridge.sync;

import java.util.Set;
import java.util.UUID;
import world.bentobox.bentobox.database.objects.Island;

public class SyncEvent {

    private final Island island;
    private final String externalTeamId;
    private final String externalPlugin;
    private final Set<UUID> addedPlayers;
    private final Set<UUID> removedPlayers;
    private final SyncDirection direction;
    private final SyncSource source;

    public SyncEvent(Island island, String externalTeamId, String externalPlugin,
                     Set<UUID> addedPlayers, Set<UUID> removedPlayers,
                     SyncDirection direction, SyncSource source) {
        this.island = island;
        this.externalTeamId = externalTeamId;
        this.externalPlugin = externalPlugin;
        this.addedPlayers = addedPlayers;
        this.removedPlayers = removedPlayers;
        this.direction = direction;
        this.source = source;
    }

    public Island getIsland() {
        return island;
    }

    public String getExternalTeamId() {
        return externalTeamId;
    }

    public String getExternalPlugin() {
        return externalPlugin;
    }

    public Set<UUID> getAddedPlayers() {
        return addedPlayers;
    }

    public Set<UUID> getRemovedPlayers() {
        return removedPlayers;
    }

    public SyncDirection getDirection() {
        return direction;
    }

    public SyncSource getSource() {
        return source;
    }

    public enum SyncSource {
        BENTOBOX_TEAM_EVENT,
        EXTERNAL_TEAM_EVENT,
        MANUAL_SYNC,
        ISLAND_LINK,
        AUTO_SYNC
    }
}
