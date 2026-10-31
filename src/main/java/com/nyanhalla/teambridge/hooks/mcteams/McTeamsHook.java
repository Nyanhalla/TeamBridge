package com.nyanhalla.teambridge.hooks.mcteams;

import com.nyanhalla.teambridge.TeamBridge;
import com.nyanhalla.teambridge.hooks.AbstractTeamHook;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.eclipse.jdt.annotation.Nullable;

import java.util.*;
import java.util.stream.Collectors;

public class McTeamsHook extends AbstractTeamHook implements Listener {

    public McTeamsHook(TeamBridge addon) {
        super(addon, "McTeams");
    }

    @Override
    public void onEnable() {
        Bukkit.getPluginManager().registerEvents(this, addon.getPlugin());
        enabled = true;
        info("McTeams hook enabled.");
    }

    @Override
    public void onDisable() {
        enabled = false;
    }

    @Override
    @Nullable
    public String getPlayerTeamId(Player player) {
        try {
            Object team = getPlayerTeam(player.getUniqueId());
            if (team != null) {
                return getTeamId(team);
            }
        } catch (Exception e) {
            debug("Error getting player team: " + e.getMessage());
        }
        return null;
    }

    @Override
    @Nullable
    public String getTeamName(String teamId) {
        try {
            Object team = getTeamById(teamId);
            if (team != null) {
                return getTeamName(team);
            }
        } catch (Exception e) {
            debug("Error getting team name: " + e.getMessage());
        }
        return null;
    }

    @Override
    @Nullable
    public Set<UUID> getTeamMembers(String teamId) {
        try {
            Object team = getTeamById(teamId);
            if (team != null) {
                Collection<?> members = getTeamMembers(team);
                if (members != null) {
                    return members.stream()
                        .map(this::extractPlayerUuid)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet());
                }
            }
        } catch (Exception e) {
            debug("Error getting team members: " + e.getMessage());
        }
        return null;
    }

    @Override
    @Nullable
    public Set<UUID> getTeamOwners(String teamId) {
        try {
            Object team = getTeamById(teamId);
            if (team != null) {
                UUID owner = getTeamOwner(team);
                if (owner != null) {
                    Set<UUID> owners = new HashSet<>();
                    owners.add(owner);
                    return owners;
                }
            }
        } catch (Exception e) {
            debug("Error getting team owner: " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean addPlayerToTeam(Player player, String teamId) {
        try {
            Object team = getTeamById(teamId);
            if (team != null) {
                invokeMethod(team, "addMember", player.getUniqueId());
                return true;
            }
        } catch (Exception e) {
            debug("Error adding player to team: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean removePlayerFromTeam(Player player, String teamId) {
        try {
            Object team = getTeamById(teamId);
            if (team != null) {
                invokeMethod(team, "removeMember", player.getUniqueId());
                return true;
            }
        } catch (Exception e) {
            debug("Error removing player from team: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean isPlayerInTeam(Player player, String teamId) {
        try {
            String playerTeamId = getPlayerTeamId(player);
            return teamId.equals(playerTeamId);
        } catch (Exception e) {
            debug("Error checking player in team: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean teamExists(String teamId) {
        try {
            return getTeamById(teamId) != null;
        } catch (Exception e) {
            return false;
        }
    }

    private @Nullable Object getPlayerTeam(UUID uuid) {
        try {
            Class<?> clazz = Class.forName("com.heyjow136.team.TeamPlugin");
            Object api = invokeStaticMethod(clazz, "getAPI");
            if (api != null) {
                return invokeMethod(api, "getPlayerTeam", uuid);
            }
        } catch (Exception e) {
            debug("McTeams API not available: " + e.getMessage());
        }
        return null;
    }

    private @Nullable Object getTeamById(String id) {
        try {
            Class<?> clazz = Class.forName("com.heyjow136.team.TeamPlugin");
            Object api = invokeStaticMethod(clazz, "getAPI");
            if (api != null) {
                Object teams = invokeMethod(api, "getTeams");
                if (teams instanceof java.util.Map) {
                    return ((java.util.Map<?, ?>) teams).get(id);
                }
            }
        } catch (Exception e) {
            debug("McTeams API not available: " + e.getMessage());
        }
        return null;
    }

    private @Nullable String getTeamId(Object team) {
        try {
            return (String) invokeMethod(team, "getId");
        } catch (Exception e) {
            return null;
        }
    }

    private @Nullable String getTeamName(Object team) {
        try {
            return (String) invokeMethod(team, "getName");
        } catch (Exception e) {
            return null;
        }
    }

    private @Nullable Collection<?> getTeamMembers(Object team) {
        try {
            return (Collection<?>) invokeMethod(team, "getMembers");
        } catch (Exception e) {
            return null;
        }
    }

    private @Nullable UUID getTeamOwner(Object team) {
        try {
            return (UUID) invokeMethod(team, "getOwner");
        } catch (Exception e) {
            return null;
        }
    }

    private UUID extractPlayerUuid(Object obj) {
        try {
            if (obj instanceof Player) {
                return ((Player) obj).getUniqueId();
            }
            if (obj instanceof org.bukkit.OfflinePlayer) {
                return ((org.bukkit.OfflinePlayer) obj).getUniqueId();
            }
            java.lang.reflect.Method method = obj.getClass().getMethod("getUniqueId");
            return (UUID) method.invoke(obj);
        } catch (Exception e) {
            return null;
        }
    }

    private @Nullable Object invokeStaticMethod(Class<?> clazz, String methodName, Object... args) {
        for (java.lang.reflect.Method method : clazz.getMethods()) {
            if (method.getName().equals(methodName)) {
                try {
                    return method.invoke(null, args);
                } catch (Exception e) {
                    // Continue
                }
            }
        }
        return null;
    }

    private @Nullable Object invokeMethod(Object obj, String methodName, Object... args) {
        for (java.lang.reflect.Method method : obj.getClass().getMethods()) {
            if (method.getName().equals(methodName) && method.getParameterCount() == args.length) {
                try {
                    return method.invoke(obj, args);
                } catch (Exception e) {
                    // Continue
                }
            }
        }
        return null;
    }
}
