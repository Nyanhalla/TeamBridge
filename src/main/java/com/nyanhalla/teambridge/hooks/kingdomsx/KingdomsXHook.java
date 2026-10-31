package com.nyanhalla.teambridge.hooks.kingdomsx;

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

public class KingdomsXHook extends AbstractTeamHook implements Listener {

    public KingdomsXHook(TeamBridge addon) {
        super(addon, "KingdomsX");
    }

    @Override
    public void onEnable() {
        Bukkit.getPluginManager().registerEvents(this, addon.getPlugin());
        enabled = true;
        info("KingdomsX hook enabled.");
    }

    @Override
    public void onDisable() {
        enabled = false;
    }

    @Override
    @Nullable
    public String getPlayerTeamId(Player player) {
        try {
            Object kingdom = getKingdomByPlayer(player);
            if (kingdom != null) {
                return getKingdomId(kingdom);
            }
        } catch (Exception e) {
            debug("Error getting player kingdom: " + e.getMessage());
        }
        return null;
    }

    @Override
    @Nullable
    public String getTeamName(String teamId) {
        try {
            Object kingdom = getKingdomById(teamId);
            if (kingdom != null) {
                return getKingdomName(kingdom);
            }
        } catch (Exception e) {
            debug("Error getting kingdom name: " + e.getMessage());
        }
        return null;
    }

    @Override
    @Nullable
    public Set<UUID> getTeamMembers(String teamId) {
        try {
            Object kingdom = getKingdomById(teamId);
            if (kingdom != null) {
                Set<?> members = getKingdomMembers(kingdom);
                if (members != null) {
                    return members.stream()
                        .map(this::extractPlayerUuid)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet());
                }
            }
        } catch (Exception e) {
            debug("Error getting kingdom members: " + e.getMessage());
        }
        return null;
    }

    @Override
    @Nullable
    public Set<UUID> getTeamOwners(String teamId) {
        try {
            Object kingdom = getKingdomById(teamId);
            if (kingdom != null) {
                Object king = getKing(kingdom);
                if (king != null) {
                    Set<UUID> owners = new HashSet<>();
                    UUID kingUuid = extractPlayerUuid(king);
                    if (kingUuid != null) {
                        owners.add(kingUuid);
                    }
                    return owners;
                }
            }
        } catch (Exception e) {
            debug("Error getting kingdom owners: " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean addPlayerToTeam(Player player, String teamId) {
        try {
            Object kingdom = getKingdomById(teamId);
            if (kingdom != null) {
                invokeMethod(kingdom, "addMember", player);
                return true;
            }
        } catch (Exception e) {
            debug("Error adding player to kingdom: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean removePlayerFromTeam(Player player, String teamId) {
        try {
            Object kingdom = getKingdomById(teamId);
            if (kingdom != null) {
                invokeMethod(kingdom, "removeMember", player);
                return true;
            }
        } catch (Exception e) {
            debug("Error removing player from kingdom: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean isPlayerInTeam(Player player, String teamId) {
        try {
            String playerKingdomId = getPlayerTeamId(player);
            return teamId.equals(playerKingdomId);
        } catch (Exception e) {
            debug("Error checking player in kingdom: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean teamExists(String teamId) {
        try {
            return getKingdomById(teamId) != null;
        } catch (Exception e) {
            return false;
        }
    }

    // Reflection-based access to KingdomsX API
    private @Nullable Object getKingdomByPlayer(Player player) {
        try {
            Class<?> clazz = Class.forName("com.kingdomsx.KingdomsX");
            Object api = invokeStaticMethod(clazz, "getInstance");
            if (api != null) {
                return invokeMethod(api, "getKingdom", player);
            }
        } catch (Exception e) {
            debug("KingdomsX API not available: " + e.getMessage());
        }
        return null;
    }

    private @Nullable Object getKingdomById(String id) {
        try {
            Class<?> clazz = Class.forName("com.kingdomsx.KingdomsX");
            Object api = invokeStaticMethod(clazz, "getInstance");
            if (api != null) {
                Object kingdoms = invokeMethod(api, "getKingdoms");
                if (kingdoms instanceof java.util.Map) {
                    return ((java.util.Map<?, ?>) kingdoms).get(id);
                }
            }
        } catch (Exception e) {
            debug("KingdomsX API not available: " + e.getMessage());
        }
        return null;
    }

    private @Nullable String getKingdomId(Object kingdom) {
        try {
            return (String) invokeMethod(kingdom, "getId");
        } catch (Exception e) {
            return null;
        }
    }

    private @Nullable String getKingdomName(Object kingdom) {
        try {
            return (String) invokeMethod(kingdom, "getName");
        } catch (Exception e) {
            return null;
        }
    }

    private @Nullable Set<?> getKingdomMembers(Object kingdom) {
        try {
            return (Set<?>) invokeMethod(kingdom, "getMembers");
        } catch (Exception e) {
            return null;
        }
    }

    private @Nullable Object getKing(Object kingdom) {
        try {
            return invokeMethod(kingdom, "getKing");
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
        try {
            for (java.lang.reflect.Method method : clazz.getMethods()) {
                if (method.getName().equals(methodName)) {
                    return method.invoke(null, args);
                }
            }
        } catch (Exception e) {
            // Ignore
        }
        return null;
    }

    private @Nullable Object invokeMethod(Object obj, String methodName, Object... args) {
        try {
            for (java.lang.reflect.Method method : obj.getClass().getMethods()) {
                if (method.getName().equals(methodName) && method.getParameterCount() == args.length) {
                    return method.invoke(obj, args);
                }
            }
        } catch (Exception e) {
            // Ignore
        }
        return null;
    }
}
