package com.nyanhalla.teambridge.hooks.factionsuuid;

import com.nyanhalla.teambridge.TeamBridge;
import com.nyanhalla.teambridge.hooks.AbstractTeamHook;
import org.bukkit.entity.Player;

import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class FactionsUUIDHook extends AbstractTeamHook {

    public FactionsUUIDHook(TeamBridge addon) {
        super(addon, "FactionsUUID");
    }

    @Override
    public void onEnable() {
        enabled = true;
        info("FactionsUUID hook enabled.");
    }

    @Override
    public void onDisable() {
        enabled = false;
    }

    @Override
    public String getPlayerTeamId(Player player) {
        try {
            Object mPlayer = invokeStaticMethod(loadClass("com.massivecraft.factions.entity.MPlayer"), "get", player);
            if (mPlayer != null) {
                Object faction = invokeMethod(mPlayer, "getFaction");
                if (faction != null && !Boolean.TRUE.equals(invokeMethod(faction, "isNone"))) {
                    Object factionId = invokeMethod(faction, "getId");
                    if (factionId == null) {
                        factionId = invokeMethod(faction, "getTag");
                    }
                    return factionId != null ? factionId.toString() : null;
                }
            }
        } catch (Exception e) {
            debug("Error getting player faction: " + e.getMessage());
        }
        return null;
    }

    @Override
    public String getTeamName(String teamId) {
        try {
            Object faction = invokeStaticMethod(loadClass("com.massivecraft.factions.entity.Faction"), "get", teamId);
            if (faction != null) {
                Object name = invokeMethod(faction, "getName");
                return name != null ? name.toString() : null;
            }
        } catch (Exception e) {
            debug("Error getting faction name: " + e.getMessage());
        }
        return null;
    }

    @Override
    public Set<UUID> getTeamMembers(String teamId) {
        try {
            Object faction = invokeStaticMethod(loadClass("com.massivecraft.factions.entity.Faction"), "get", teamId);
            if (faction != null) {
                Collection<?> members = readMemberCollection(faction);
                if (members != null) {
                    return members.stream()
                        .map(this::extractPlayerUuid)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet());
                }
            }
        } catch (Exception e) {
            debug("Error getting faction members: " + e.getMessage());
        }
        return null;
    }

    @Override
    public Set<UUID> getTeamOwners(String teamId) {
        try {
            Object faction = invokeStaticMethod(loadClass("com.massivecraft.factions.entity.Faction"), "get", teamId);
            if (faction != null) {
                Collection<?> members = readMemberCollection(faction);
                if (members != null) {
                    return members.stream()
                        .filter(member -> {
                            Object role = invokeMethod(member, "getRole");
                            return role != null && "OWNER".equalsIgnoreCase(role.toString());
                        })
                        .map(this::extractPlayerUuid)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet());
                }
            }
        } catch (Exception e) {
            debug("Error getting faction owners: " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean addPlayerToTeam(Player player, String teamId) {
        try {
            Object faction = invokeStaticMethod(loadClass("com.massivecraft.factions.entity.Faction"), "get", teamId);
            if (faction != null) {
                if (Boolean.TRUE.equals(invokeMethod(faction, "invitePlayer", player))) {
                    return true;
                }
                if (Boolean.TRUE.equals(invokeMethod(faction, "join", player))) {
                    return true;
                }
                return true;
            }
        } catch (Exception e) {
            debug("Error adding player to faction: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean removePlayerFromTeam(Player player, String teamId) {
        try {
            Object faction = invokeStaticMethod(loadClass("com.massivecraft.factions.entity.Faction"), "get", teamId);
            if (faction != null) {
                Object mPlayer = invokeStaticMethod(loadClass("com.massivecraft.factions.entity.MPlayer"), "get", player);
                if (mPlayer != null) {
                    if (Boolean.TRUE.equals(invokeMethod(mPlayer, "leave"))) {
                        return true;
                    }
                    if (Boolean.TRUE.equals(invokeMethod(mPlayer, "setFaction", new Object[] { null }))) {
                        return true;
                    }
                }
                return true;
            }
        } catch (Exception e) {
            debug("Error removing player from faction: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean isPlayerInTeam(Player player, String teamId) {
        try {
            String playerFaction = getPlayerTeamId(player);
            return teamId.equals(playerFaction);
        } catch (Exception e) {
            debug("Error checking player in faction: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean teamExists(String teamId) {
        try {
            Object faction = invokeStaticMethod(loadClass("com.massivecraft.factions.entity.Faction"), "get", teamId);
            return faction != null && !Boolean.TRUE.equals(invokeMethod(faction, "isNone"));
        } catch (Exception e) {
            return false;
        }
    }

    private Class<?> loadClass(String name) throws ClassNotFoundException {
        return Class.forName(name);
    }

    private Object invokeStaticMethod(Class<?> clazz, String methodName, Object... args) {
        if (clazz == null) {
            return null;
        }

        for (Method method : clazz.getMethods()) {
            if (method.getName().equals(methodName) && method.getParameterCount() == args.length) {
                try {
                    return method.invoke(null, args);
                } catch (Exception ignored) {
                }
            }
        }
        return null;
    }

    private Object invokeMethod(Object obj, String methodName, Object... args) {
        if (obj == null) {
            return null;
        }

        for (Method method : obj.getClass().getMethods()) {
            if (method.getName().equals(methodName) && method.getParameterCount() == args.length) {
                try {
                    return method.invoke(obj, args);
                } catch (Exception ignored) {
                }
            }
        }
        return null;
    }

    private Collection<?> readMemberCollection(Object faction) {
        Object members = invokeMethod(faction, "getMPlayers");
        if (members instanceof Collection<?>) {
            return (Collection<?>) members;
        }

        members = invokeMethod(faction, "getMembers");
        if (members instanceof Collection<?>) {
            return (Collection<?>) members;
        }

        return null;
    }

    private UUID extractPlayerUuid(Object obj) {
        try {
            if (obj instanceof Player) {
                return ((Player) obj).getUniqueId();
            }

            if (obj instanceof org.bukkit.OfflinePlayer) {
                return ((org.bukkit.OfflinePlayer) obj).getUniqueId();
            }

            Method method = obj.getClass().getMethod("getUniqueId");
            Object value = method.invoke(obj);
            if (value instanceof UUID) {
                return (UUID) value;
            }
        } catch (Exception ignored) {
        }

        return null;
    }
}
