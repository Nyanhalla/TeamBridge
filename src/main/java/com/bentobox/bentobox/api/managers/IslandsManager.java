package com.bentobox.bentobox.api.managers;

import com.bentobox.bentobox.api.islands.Island;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.Optional;
import java.util.UUID;

public class IslandsManager {

    public Optional<Island> getIslandAt(Location location) {
        return Optional.empty();
    }

    public Optional<Island> getIsland(World world, UUID uuid) {
        return Optional.empty();
    }

    public Optional<Island> getIslandById(String id) {
        return Optional.empty();
    }

    public Optional<Island> getIslandById(UUID uuid) {
        return Optional.empty();
    }
}
