package com.nyanhalla.teambridge.commands;

import com.nyanhalla.teambridge.TeamBridge;
import world.bentobox.bentobox.api.user.User;

public class ReloadCommand implements TeamBridge.SubCommand {

    private final TeamBridge addon;

    public ReloadCommand(TeamBridge addon) {
        this.addon = addon;
    }

    public boolean execute(User user, String label, String[] args) {
        if (!user.hasPermission("teambridge.admin")) {
            user.sendMessage(addon.getSettings().getMessages().getOrDefault("no-permission", "&cNo tienes permiso para hacer eso."));
            return false;
        }

        addon.reloadConfig();
        addon.getLinkStore().load();

        user.sendMessage("&aTeamBridge ha sido recargado correctamente.");
        return true;
    }
}
