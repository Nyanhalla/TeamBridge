package com.nyanhalla.teambridge.commands;

import com.nyanhalla.teambridge.TeamBridge;
import com.nyanhalla.teambridge.storage.LinkStore;
import org.bukkit.entity.Player;
import world.bentobox.bentobox.database.objects.Island;
import world.bentobox.bentobox.managers.IslandsManager;
import world.bentobox.bentobox.api.user.User;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Optional;

public class InfoCommand implements TeamBridge.SubCommand {

    private final TeamBridge addon;

    public InfoCommand(TeamBridge addon) {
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

        Optional<LinkStore.IslandLink> linkOpt = addon.getLinkStore().getLink(island.getUniqueId().toString());

        if (linkOpt.isEmpty()) {
            user.sendMessage("&7--- &6TeamBridge Info&7 ---");
            user.sendMessage("&cEsta isla no está vinculada a ningún equipo externo.");
            return true;
        }

        LinkStore.IslandLink link = linkOpt.get();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        user.sendMessage("&7--- &6TeamBridge Info&7 ---");
        user.sendMessage("&ePlugin: &f" + link.getExternalPlugin());
        user.sendMessage("&eEquipo: &f" + link.getExternalTeamName() + " &7(" + link.getExternalTeamId() + ")");
        user.sendMessage("&eVinculado: &f" + sdf.format(new Date(link.getLinkedAt())));
        user.sendMessage("&ePor: &f" + link.getLinkedBy());
        user.sendMessage("&eAuto-sync: &f" + (link.isAutoSync() ? "&aActivado" : "&cDesactivado"));

        return true;
    }
}
