package com.nyanhalla.teambridge.commands;

import com.nyanhalla.teambridge.TeamBridge;
import com.nyanhalla.teambridge.sync.SyncDirection;
import org.bukkit.entity.Player;
import world.bentobox.bentobox.database.objects.Island;
import world.bentobox.bentobox.managers.IslandsManager;
import world.bentobox.bentobox.api.user.User;
import world.bentobox.bentobox.managers.RanksManager;

import java.util.Optional;

public class SyncCommand implements TeamBridge.SubCommand {

    private final TeamBridge addon;

    public SyncCommand(TeamBridge addon) {
        this.addon = addon;
    }

    public boolean execute(User user, String label, String[] args) {
        Player player = user.getPlayer();
        if (player == null) {
            return false;
        }

        IslandsManager islandsManager = addon.getIslandsManager();

        Island island;
        if (args.length > 0) {
            Optional<Island> islandOpt = islandsManager.getIslandById(args[0]);
            if (islandOpt.isEmpty()) {
                try {
                    island = islandsManager.getIsland(player.getWorld(), java.util.UUID.fromString(args[0]));
                    islandOpt = Optional.ofNullable(island);
                } catch (IllegalArgumentException ignored) {
                    islandOpt = Optional.empty();
                }
            }
            island = islandOpt.orElse(null);
        } else {
            Island fallback = islandsManager.getIsland(player.getWorld(), user.getUniqueId());
            island = islandsManager.getIslandAt(user.getPlayer().getLocation()).orElse(fallback);
        }

        if (island == null) {
            user.sendMessage("&cNo se encontró la isla.");
            return false;
        }

        if (!user.getUniqueId().equals(island.getOwner()) && !user.hasPermission("teambridge.admin")) {
            user.sendMessage("&cSolo el owner de la isla puede forzar la sincronización.");
            return false;
        }

        if (addon.getLinkStore().getLink(island.getUniqueId().toString()).isEmpty()) {
            user.sendMessage("&cEsta isla no está vinculada a ningún equipo externo.");
            return false;
        }

        addon.getSyncEngine().syncIsland(island, SyncDirection.BIDIRECTIONAL);

        String msg = addon.getSettings().getMessages().getOrDefault("sync-complete", "&7Sincronización completada.");
        user.sendMessage(msg);

        return true;
    }
}
