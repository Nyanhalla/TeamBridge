package com.bentobox.bentobox.api.islands;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class Island {

    private final UUID uniqueId;
    private UUID owner;
    private final Set<UUID> members;
    private Location location;

    public Island(UUID uniqueId, UUID owner) {
        this.uniqueId = uniqueId;
        this.owner = owner;
        this.members = new HashSet<>();
    }

    public UUID getUniqueId() { return uniqueId; }
    public UUID getOwner() { return owner; }
    public Location getLocation() { return location; }

    public Set<UUID> getMemberUUIDs() {
        Set<UUID> result = new HashSet<>(members);
        result.add(owner);
        return result;
    }

    public int getRank(Player player) {
        if (player.getUniqueId().equals(owner)) return 1000;
        if (members.contains(player.getUniqueId())) return 500;
        return 0;
    }

    public boolean addMember(Player player) {
        members.add(player.getUniqueId());
        return true;
    }

    public boolean removeMember(Player player) {
        members.remove(player.getUniqueId());
        return true;
    }
}
