package com.nyanhalla.teambridge.hooks.simpleclans;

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

public class SimpleClansHook extends AbstractTeamHook implements Listener {

    public SimpleClansHook(TeamBridge addon) {
        super(addon, "SimpleClans");
    }

    @Override
    public void onEnable() {
        Bukkit.getPluginManager().registerEvents(this, addon.getPlugin());
        enabled = true;
        info("SimpleClans hook enabled.");
    }

    @Override
    public void onDisable() {
        enabled = false;
    }

    @Override
    @Nullable
    public String getPlayerTeamId(Player player) {
        try {
            Object clanPlayer = getClanPlayer(player.getUniqueId());
            if (clanPlayer != null) {
                Object clan = getClan(clanPlayer);
                if (clan != null) {
                    return getClanTag(clan);
                }
            }
        } catch (Exception e) {
            debug("Error getting player clan: " + e.getMessage());
        }
        return null;
    }

    @Override
    @Nullable
    public String getTeamName(String teamId) {
        try {
            Object clan = getClanByTag(teamId);
            if (clan != null) {
                return getClanName(clan);
            }
        } catch (Exception e) {
            debug("Error getting clan name: " + e.getMessage());
        }
        return null;
    }

    @Override
    @Nullable
    public Set<UUID> getTeamMembers(String teamId) {
        try {
            Object clan = getClanByTag(teamId);
            if (clan != null) {
                Collection<?> members = getClanAllMembers(clan);
                if (members != null) {
                    return members.stream()
                        .map(this::extractPlayerUuid)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet());
                }
            }
        } catch (Exception e) {
            debug("Error getting clan members: " + e.getMessage());
        }
        return null;
    }

    @Override
    @Nullable
    public Set<UUID> getTeamOwners(String teamId) {
        try {
            Object clan = getClanByTag(teamId);
            if (clan != null) {
                Collection<?> leaders = getClanLeaders(clan);
                if (leaders != null) {
                    return leaders.stream()
                        .map(this::extractPlayerUuid)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet());
                }
            }
        } catch (Exception e) {
            debug("Error getting clan leaders: " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean addPlayerToTeam(Player player, String teamId) {
        try {
            Object clan = getClanByTag(teamId);
            if (clan != null) {
                invokeMethod(clan, "addMember", player.getUniqueId());
                return true;
            }
        } catch (Exception e) {
            debug("Error adding player to clan: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean removePlayerFromTeam(Player player, String teamId) {
        try {
            Object clan = getClanByTag(teamId);
            if (clan != null) {
                invokeMethod(clan, "removeMember", player.getUniqueId());
                return true;
            }
        } catch (Exception e) {
            debug("Error removing player from clan: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean isPlayerInTeam(Player player, String teamId) {
        try {
            String playerClanTag = getPlayerTeamId(player);
            return teamId.equals(playerClanTag);
        } catch (Exception e) {
            debug("Error checking player in clan: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean teamExists(String teamId) {
        try {
            return getClanByTag(teamId) != null;
        } catch (Exception e) {
            return false;
        }
    }

    // SimpleClans API via reflection
    private @Nullable Object getClanPlayer(UUID uuid) {
        try {
            Class<?> clazz = Class.forName("net.sacredlabyrinth.phaed.simpleclans.SimpleClans");
            Object plugin = invokeStaticMethod(clazz, "getInstance");
            if (plugin != null) {
                Object clanManager = invokeMethod(plugin, "getClanManager");
                if (clanManager != null) {
                    return invokeMethod(clanManager, "getClanPlayer", uuid);
                }
            }
        } catch (Exception e) {
            debug("SimpleClans API not available: " + e.getMessage());
        }
        return null;
    }

    private @Nullable Object getClan(Object clanPlayer) {
        try {
            return invokeMethod(clanPlayer, "getClan");
        } catch (Exception e) {
            return null;
        }
    }

    private @Nullable Object getClanByTag(String tag) {
        try {
            Class<?> clazz = Class.forName("net.sacredlabyrinth.phaed.simpleclans.SimpleClans");
            Object plugin = invokeStaticMethod(clazz, "getInstance");
            if (plugin != null) {
                Object clanManager = invokeMethod(plugin, "getClanManager");
                if (clanManager != null) {
                    return invokeMethod(clanManager, "getClan", tag);
                }
            }
        } catch (Exception e) {
            debug("SimpleClans API not available: " + e.getMessage());
        }
        return null;
    }

    private @Nullable String getClanTag(Object clan) {
        try {
            return (String) invokeMethod(clan, "getTag");
        } catch (Exception e) {
            return null;
        }
    }

    private @Nullable String getClanName(Object clan) {
        try {
            return (String) invokeMethod(clan, "getName");
        } catch (Exception e) {
            return null;
        }
    }

    private @Nullable Collection<?> getClanAllMembers(Object clan) {
        try {
            return (Collection<?>) invokeMethod(clan, "getAllMembers");
        } catch (Exception e) {
            return null;
        }
    }

    private @Nullable Collection<?> getClanLeaders(Object clan) {
        try {
            return (Collection<?>) invokeMethod(clan, "getLeaders");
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
            Method method = findMethod(obj.getClass(), "getUniqueId");
            if (method != null) {
                return (UUID) method.invoke(obj);
            }
        } catch (Exception e) {
            // Ignore
        }
        return null;
    }

    private @Nullable Method findMethod(Class<?> clazz, String name) {
        for (java.lang.reflect.Method m : clazz.getMethods()) {
            if (m.getName().equals(name) && m.getParameterCount() == 0) {
                return new Method() {
                    @Override
                    public String getName() { return m.getName(); }
                    @Override
                    public int getParameterCount() { return m.getParameterCount(); }
                    @Override
                    public Object invoke(Object obj, Object... args) throws Exception {
                        return m.invoke(obj, args);
                    }
                };
            }
        }
        return null;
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

    private interface Method {
        String getName();
        int getParameterCount();
        Object invoke(Object obj, Object... args) throws Exception;
    }
}
