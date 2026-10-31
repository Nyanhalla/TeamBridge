package com.nyanhalla.teambridge.commands;

import com.nyanhalla.teambridge.TeamBridge;
import com.nyanhalla.teambridge.hooks.AbstractTeamHook;
import com.nyanhalla.teambridge.hooks.HookManager;
import org.bukkit.entity.Player;
import world.bentobox.bentobox.database.objects.Island;
import world.bentobox.bentobox.managers.IslandsManager;
import world.bentobox.bentobox.api.user.User;
import world.bentobox.bentobox.managers.RanksManager;

import java.util.Optional;

public class LinkCommand implements TeamBridge.SubCommand {

    private final TeamBridge addon;

    public LinkCommand(TeamBridge addon) {
        this.addon = addon;
    }

    @Override
    public boolean execute(User user, String label, String[] args) {
        Player player = user.getPlayer();
        if (player == null) {
            return false;
        }

        if (!user.hasPermission("teambridge.command.link")) {
            user.sendMessage(addon.getSettings().getMessages().getOrDefault("no-permission", "&cNo tienes permiso para hacer eso."));
            return false;
        }

        Island island = getTargetIsland(player, args);
        if (island == null) {
            user.sendMessage("&cNo se encontró la isla especificada o no tienes acceso a ella.");
            return false;
        }

        if (!user.getUniqueId().equals(island.getOwner()) && island.getRank(user.getUniqueId()) < RanksManager.MEMBER_RANK) {
            user.sendMessage("&cSolo el owner o miembros de la isla pueden vincularla.");
            return false;
        }

        if (addon.getLinkStore().getLink(island.getUniqueId().toString()).isPresent()) {
            user.sendMessage("&cEsta isla ya está vinculada a un equipo.");
            return false;
        }

        HookManager hookManager = addon.getHookManager();
        Optional<AbstractTeamHook> hookOpt = hookManager.getActiveHook();
        if (hookOpt.isEmpty()) {
            user.sendMessage(addon.getSettings().getMessages().getOrDefault("external-not-found", "&cEquipo externo no encontrado."));
            return false;
        }

        AbstractTeamHook hook = hookOpt.get();
        String teamId = hook.getPlayerTeamId(player);
        if (teamId == null) {
            user.sendMessage("&cNo estás en un equipo del plugin externo: " + hook.getPluginName());
            return false;
        }

        String teamName = hook.getTeamName(teamId);
        boolean success = addon.getBridgeManager().linkIsland(island, teamId, teamName, player);

        if (success) {
            String msg = addon.getSettings().getMessages().getOrDefault("linked", "&a¡Isla vinculada al equipo &e{TEAM}&a!");
            user.sendMessage(msg.replace("{TEAM}", teamName));
        } else {
            user.sendMessage("&cError al vincular la isla.");
        }

        return true;
    }

    private Island getTargetIsland(User user, String[] args) {
        IslandsManager islandsManager = addon.getIslandsManager();

        if (args.length > 0) {
            Optional<Island> islandOpt = islandsManager.getIslandById(args[0]);
            if (islandOpt.isPresent()) {
                return islandOpt.get();
            }
        }

        Island island = islandsManager.getIsland(user.getPlayer().getWorld(), user.getUniqueId());
        return islandsManager.getIslandAt(user.getPlayer().getLocation()).orElse(island);
    }

    private Island getTargetIsland(Player player, String[] args) {
        IslandsManager islandsManager = addon.getIslandsManager();

        if (args.length > 0) {
            Optional<Island> islandOpt = islandsManager.getIslandById(args[0]);
            if (islandOpt.isPresent()) {
                return islandOpt.get();
            }

            try {
                return islandsManager.getIsland(player.getWorld(), java.util.UUID.fromString(args[0]));
            } catch (IllegalArgumentException ignored) {
                return null;
            }
        }

        Island island = islandsManager.getIsland(player.getWorld(), player.getUniqueId());
        return islandsManager.getIslandAt(player.getLocation()).orElse(island);
    }
}
