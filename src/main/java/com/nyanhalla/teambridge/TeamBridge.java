package com.nyanhalla.teambridge;

import world.bentobox.bentobox.api.addons.Addon;
import world.bentobox.bentobox.api.configuration.Config;
import world.bentobox.bentobox.managers.IslandsManager;
import world.bentobox.bentobox.managers.RanksManager;
import com.nyanhalla.teambridge.commands.*;
import com.nyanhalla.teambridge.hooks.HookManager;
import com.nyanhalla.teambridge.listeners.BentoBoxTeamListener;
import com.nyanhalla.teambridge.listeners.BentoBoxIslandListener;
import com.nyanhalla.teambridge.storage.LinkStore;
import com.nyanhalla.teambridge.sync.SyncEngine;
import com.nyanhalla.teambridge.utils.DebugUtils;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

public class TeamBridge extends Addon {

    private static TeamBridge instance;
    private Config<Settings> config;
    private Settings settings;
    private HookManager hookManager;
    private BridgeManager bridgeManager;
    private SyncEngine syncEngine;
    private LinkStore linkStore;
    private DebugUtils debugUtils;
    private File dataFolder;
    private TeamBridgeCommand command;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();
        loadConfig();

        this.debugUtils = new DebugUtils(this);
        this.linkStore = new LinkStore(this);
        this.hookManager = new HookManager(this);
        this.bridgeManager = new BridgeManager(this);
        this.syncEngine = new SyncEngine(this);

        // Register listeners
        getServer().getPluginManager().registerEvents(new BentoBoxTeamListener(this), getPlugin());
        getServer().getPluginManager().registerEvents(new BentoBoxIslandListener(this), getPlugin());

        // Hook into BentoBox
        this.hookManager.initialize();

        getLogger().info("[TeamBridge] Addon enabled successfully!");
        debug("TeamBridge addon has been enabled.");
    }

    @Override
    public void onDisable() {
        if (linkStore != null) {
            linkStore.save();
        }
        if (hookManager != null) {
            hookManager.shutdown();
        }
        debug("TeamBridge addon has been disabled.");
        instance = null;
    }

    @Override
    public void onLoad() {
        saveDefaultConfig();
    }

    public void saveDefaultConfig() {
        if (!getDataFolder().exists()) {
            getDataFolder().mkdirs();
        }
        File configFile = new File(getDataFolder(), "config.yml");
        if (!configFile.exists()) {
            try (InputStream in = getResource("config.yml")) {
                if (in != null) {
                    Files.copy(in, configFile.toPath());
                }
            } catch (Exception e) {
                getLogger().warning("Could not save default config: " + e.getMessage());
            }
        }
    }

    private void loadConfig() {
        config = new Config<>(this, Settings.class);
        settings = config.loadConfigObject();
    }

    public void reloadConfig() {
        loadConfig();
        debugUtils.setDebug(isDebug());
    }

    public static TeamBridge getInstance() {
        return instance;
    }

    public Settings getSettings() {
        if (settings == null && config != null) {
            settings = config.loadConfigObject();
        }
        return settings;
    }

    public HookManager getHookManager() {
        return hookManager;
    }

    public BridgeManager getBridgeManager() {
        return bridgeManager;
    }

    public SyncEngine getSyncEngine() {
        return syncEngine;
    }

    public LinkStore getLinkStore() {
        return linkStore;
    }

    public DebugUtils getDebugUtils() {
        return debugUtils;
    }

    public IslandsManager getIslandsManager() {
        return super.getIslandsManager();
    }

    public RanksManager getRanksManager() {
        return getPlugin().getRanksManager();
    }

    public boolean isDebug() {
        return getSettings() != null && getSettings().isDebug();
    }

    public void debug(String message) {
        if (isDebug()) {
            getLogger().info("[TeamBridge] " + message);
        }
    }

    // Main command handler
    public class TeamBridgeCommand implements CommandExecutor, TabCompleter {

        private final TeamBridge addon;
        private final Map<String, SubCommand> commands;

        public TeamBridgeCommand(TeamBridge addon) {
            this.addon = addon;
            this.commands = new HashMap<>();
            registerCommands();
        }

        private void registerCommands() {
            commands.put("link", new LinkCommand(addon));
            commands.put("unlink", new UnlinkCommand(addon));
            commands.put("info", new InfoCommand(addon));
            commands.put("sync", new SyncCommand(addon));
            commands.put("reload", new ReloadCommand(addon));
        }

        @Override
        public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
            if (args.length == 0) {
                sendHelp(sender);
                return true;
            }

            String subCommand = args[0].toLowerCase();
            SubCommand cmd = commands.get(subCommand);

            if (cmd == null) {
                sendHelp(sender);
                return true;
            }

            if (!(sender instanceof Player)) {
                if ("reload".equals(subCommand)) {
                    addon.reloadConfig();
                    addon.getLinkStore().load();
                    sender.sendMessage("&aTeamBridge ha sido recargado correctamente.");
                    return true;
                }

                sender.sendMessage("This command can only be used by players.");
                return true;
            }

            world.bentobox.bentobox.api.user.User user = world.bentobox.bentobox.api.user.User.getInstance((Player) sender);
            String[] subArgs = args.length > 1 ? java.util.Arrays.copyOfRange(args, 1, args.length) : new String[0];

            return cmd.execute(user, label, subArgs);
        }

        private void sendHelp(CommandSender sender) {
            sender.sendMessage("&7--- &6TeamBridge&7 ---");
            sender.sendMessage("&e/tbridge link [island] &7- Link island to external team");
            sender.sendMessage("&e/tbridge unlink &7- Unlink island from external team");
            sender.sendMessage("&e/tbridge info [island] &7- View link info");
            sender.sendMessage("&e/tbridge sync [island] &7- Force sync");
            sender.sendMessage("&e/tbridge reload &7- Reload config");
        }

        @Override
        public java.util.List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
            if (args.length == 1) {
                return commands.keySet().stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase()))
                    .sorted()
                    .collect(java.util.stream.Collectors.toList());
            }
            return new java.util.ArrayList<>();
        }
    }

    public interface SubCommand {
        boolean execute(world.bentobox.bentobox.api.user.User user, String label, String[] args);
    }

    // Settings class
    public static class Settings {
        private boolean debug = false;
        private boolean autoSyncOnJoin = true;
        private boolean autoSyncOnLink = true;
        private int syncDelayTicks = 5;
        private Map<String, PluginSettings> plugins = new HashMap<>();
        private SyncSettings sync = new SyncSettings();
        private Map<String, String> messages = new HashMap<>();

        public boolean isDebug() { return debug; }
        public boolean isAutoSyncOnJoin() { return autoSyncOnJoin; }
        public boolean isAutoSyncOnLink() { return autoSyncOnLink; }
        public int getSyncDelayTicks() { return syncDelayTicks; }
        public Map<String, PluginSettings> getPlugins() { return plugins; }
        public SyncSettings getSync() { return sync; }
        public Map<String, String> getMessages() { return messages; }

        public static class PluginSettings {
            private boolean enabled = true;
            private boolean autoLink = false;
            private boolean permissionOverride = false;

            public boolean isEnabled() { return enabled; }
            public boolean isAutoLink() { return autoLink; }
            public boolean isPermissionOverride() { return permissionOverride; }
        }

        public static class SyncSettings {
            private TeamAction onBentoTeamJoin = new TeamAction();
            private TeamAction onBentoTeamLeave = new TeamAction();
            private ExternalTeamAction onExternalTeamJoin = new ExternalTeamAction();
            private ExternalTeamAction onExternalTeamLeave = new ExternalTeamAction();

            public TeamAction getOnBentoTeamJoin() { return onBentoTeamJoin; }
            public TeamAction getOnBentoTeamLeave() { return onBentoTeamLeave; }
            public ExternalTeamAction getOnExternalTeamJoin() { return onExternalTeamJoin; }
            public ExternalTeamAction getOnExternalTeamLeave() { return onExternalTeamLeave; }

            public static class TeamAction {
                private boolean addToExternal = true;
                private boolean removeFromExternal = false;
                private boolean notify = false;

                public boolean isAddToExternal() { return addToExternal; }
                public boolean isRemoveFromExternal() { return removeFromExternal; }
                public boolean isNotify() { return notify; }
            }

            public static class ExternalTeamAction extends TeamAction {
                private boolean addToBentoIsland = true;
                private boolean removeFromBentoIsland = true;
                private String setRank = "MEMBER";

                public boolean isAddToBentoIsland() { return addToBentoIsland; }
                public boolean isRemoveFromBentoIsland() { return removeFromBentoIsland; }
                public String getSetRank() { return setRank; }
            }
        }
    }
}
