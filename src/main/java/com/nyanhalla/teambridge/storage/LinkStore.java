package com.nyanhalla.teambridge.storage;

import com.nyanhalla.teambridge.TeamBridge;

import java.io.File;
import java.util.*;

public class LinkStore {

    private final TeamBridge addon;
    private final Map<String, IslandLink> links;
    private final File linksFile;
    private org.bukkit.configuration.file.YamlConfiguration linksConfig;

    public LinkStore(TeamBridge addon) {
        this.addon = addon;
        this.links = new HashMap<>();
        this.linksFile = new File(addon.getDataFolder(), "links.yml");
        load();
    }

    public void load() {
        if (!linksFile.exists()) {
            try {
                linksFile.getParentFile().mkdirs();
                linksFile.createNewFile();
            } catch (Exception e) {
                addon.getLogger().warning("Could not create links.yml: " + e.getMessage());
            }
        }

        linksConfig = org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(linksFile);
        links.clear();

        org.bukkit.configuration.ConfigurationSection linksSection = linksConfig.getConfigurationSection("links");
        if (linksSection != null) {
            for (String islandUuid : linksSection.getKeys(false)) {
                org.bukkit.configuration.ConfigurationSection linkSection = linksSection.getConfigurationSection(islandUuid);
                if (linkSection != null) {
                    IslandLink link = new IslandLink(
                        islandUuid,
                        linkSection.getString("external-plugin", ""),
                        linkSection.getString("external-team-id", ""),
                        linkSection.getString("external-team-name", ""),
                        linkSection.getLong("linked-at", System.currentTimeMillis()),
                        linkSection.getString("linked-by", "unknown"),
                        linkSection.getBoolean("auto-sync", true)
                    );
                    links.put(islandUuid, link);
                }
            }
        }

        addon.debug("Loaded " + links.size() + " island links.");
    }

    public void save() {
        linksConfig.set("links", null);

        for (Map.Entry<String, IslandLink> entry : links.entrySet()) {
            String path = "links." + entry.getKey();
            IslandLink link = entry.getValue();

            linksConfig.set(path + ".external-plugin", link.getExternalPlugin());
            linksConfig.set(path + ".external-team-id", link.getExternalTeamId());
            linksConfig.set(path + ".external-team-name", link.getExternalTeamName());
            linksConfig.set(path + ".linked-at", link.getLinkedAt());
            linksConfig.set(path + ".linked-by", link.getLinkedBy());
            linksConfig.set(path + ".auto-sync", link.isAutoSync());
        }

        try {
            linksConfig.save(linksFile);
            addon.debug("Saved " + links.size() + " island links.");
        } catch (Exception e) {
            addon.getLogger().warning("Could not save links.yml: " + e.getMessage());
        }
    }

    public void addLink(String islandUuid, IslandLink link) {
        links.put(islandUuid, link);
        save();
    }

    public void removeLink(String islandUuid) {
        links.remove(islandUuid);
        save();
    }

    public Optional<IslandLink> getLink(String islandUuid) {
        return Optional.ofNullable(links.get(islandUuid));
    }

    public Collection<IslandLink> getAllLinks() {
        return new ArrayList<>(links.values());
    }

    public static class IslandLink {
        private final String islandUuid;
        private final String externalPlugin;
        private final String externalTeamId;
        private final String externalTeamName;
        private final long linkedAt;
        private final String linkedBy;
        private final boolean autoSync;

        public IslandLink(String islandUuid, String externalPlugin, String externalTeamId,
                          String externalTeamName, long linkedAt, String linkedBy, boolean autoSync) {
            this.islandUuid = islandUuid;
            this.externalPlugin = externalPlugin;
            this.externalTeamId = externalTeamId;
            this.externalTeamName = externalTeamName;
            this.linkedAt = linkedAt;
            this.linkedBy = linkedBy;
            this.autoSync = autoSync;
        }

        public String getIslandUuid() { return islandUuid; }
        public String getExternalPlugin() { return externalPlugin; }
        public String getExternalTeamId() { return externalTeamId; }
        public String getExternalTeamName() { return externalTeamName; }
        public long getLinkedAt() { return linkedAt; }
        public String getLinkedBy() { return linkedBy; }
        public boolean isAutoSync() { return autoSync; }
    }
}
