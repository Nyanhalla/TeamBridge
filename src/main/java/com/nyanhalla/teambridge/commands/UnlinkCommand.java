package com.nyanhalla.teambridge.commands;

import com.nyanhalla.teambridge.TeamBridge;
import org.bukkit.entity.Player;
import world.bentobox.bentobox.database.objects.Island;
import world.bentobox.bentobox.managers.IslandsManager;
import world.bentobox.bentobox.api.user.User;

import java.util.Optional;

public class UnlinkCommand implements TeamBridge.SubCommand {

    private final TeamBridge addon;

    public UnlinkCommand(TeamBridge addon) {
        this.addon = addon;
    }

    public boolean execute(User user, String label, String[] args) {
        Player player = user.getPlayer();
        if (player == null) {
            return false;
        }

        if (!user.hasPermission("teambridge.command.unlink")) {
            user.sendMessage(addon.getSettings().getMessages().getOrDefault("no-permission", "&cNo tienes permiso para hacer eso."));
            return false;
        }

        IslandsManager islandsManager = addon.getIslandsManager();

        Island fallback = islandsManager.getIsland(player.getWorld(), user.getUniqueId());
        Island island = islandsManager.getIslandAt(user.getPlayer().getLocation()).orElse(fallback);

        if (island == null) {
            user.sendMessage("&cNo se encontró la isla.");
            return false;
        }

        if (!user.getUniqueId().equals(island.getOwner())) {
            user.sendMessage("&cSolo el owner de la isla puede desvincularla.");
            return false;
        }

        if (addon.getLinkStore().getLink(island.getUniqueId().toString()).isEmpty()) {
            user.sendMessage("&cEsta isla no está vinculada a ningún equipo.");
            return false;
        }

        boolean success = addon.getBridgeManager().unlinkIsland(island, player);

        if (success) {
            String msg = addon.getSettings().getMessages().getOrDefault("unlinked", "&cIsla desvinculada del equipo.");
            user.sendMessage(msg);
        } else {
            user.sendMessage("&cError al desvincular la isla.");
        }

        return true;
    }
}
