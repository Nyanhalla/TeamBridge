package com.bentobox.bentobox.api.configuration;

import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;

public class Config<T> {

    private final File file;
    private final Class<T> clazz;
    private T settings;

    public Config(Object addon, Class<T> clazz) {
        this.clazz = clazz;
        this.file = new File(((org.bukkit.plugin.Plugin)addon).getDataFolder(), "config.yml");
        this.settings = null;
    }

    public void load() {
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        settings = (T) config.getDefaults();
        if (settings == null) {
            try {
                settings = clazz.getDeclaredConstructor().newInstance();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public T get() {
        return settings;
    }
}
