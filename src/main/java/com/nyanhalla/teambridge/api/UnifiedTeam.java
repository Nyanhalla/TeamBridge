package com.nyanhalla.teambridge.api;

import java.util.*;

public class UnifiedTeam {

    private final String externalTeamId;
    private final String externalPlugin;
    private final String externalTeamName;
    private final Set<UUID> members;
    private final Set<UUID> owners;
    private final UUID islandOwner;

    public UnifiedTeam(String externalTeamId, String externalPlugin, String externalTeamName,
                        Set<UUID> members, Set<UUID> owners, UUID islandOwner) {
        this.externalTeamId = externalTeamId;
        this.externalPlugin = externalPlugin;
        this.externalTeamName = externalTeamName;
        this.members = members != null ? new HashSet<>(members) : new HashSet<>();
        this.owners = owners != null ? new HashSet<>(owners) : new HashSet<>();
        this.islandOwner = islandOwner;
    }

    public String getExternalTeamId() {
        return externalTeamId;
    }

    public String getExternalPlugin() {
        return externalPlugin;
    }

    public String getExternalTeamName() {
        return externalTeamName;
    }

    public Set<UUID> getMembers() {
        return new HashSet<>(members);
    }

    public Set<UUID> getOwners() {
        return new HashSet<>(owners);
    }

    public UUID getIslandOwner() {
        return islandOwner;
    }

    public boolean isOwner(UUID player) {
        return owners.contains(player);
    }

    public boolean isMember(UUID player) {
        return members.contains(player);
    }

    public int getMemberCount() {
        return members.size();
    }
}
