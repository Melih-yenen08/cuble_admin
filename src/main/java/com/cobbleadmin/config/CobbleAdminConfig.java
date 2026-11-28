package com.cobbleadmin.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;

public class CobbleAdminConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("CobbleAdmin");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_DIR = FabricLoader.getInstance().getConfigDir().resolve("cobbleadmin");
    private static final File CONFIG_FILE = CONFIG_DIR.resolve("config.json").toFile();

    private static ConfigData data = new ConfigData();

    public static class ConfigData {
        public String chatPrefix = "§8[§cCobble§4Admin§8]§r ";
        public boolean broadcastAdminActionsToOps = true;
        public boolean logActionsToConsole = true;
        public boolean allowSelfInspect = true;
        public boolean confirmWipeActions = true;
        public String language = "tr"; // "tr" or "en"
        public java.util.Map<String, String> customAdmins = new java.util.HashMap<>(); // UUID -> PlayerName
    }

    public static void load() {
        try {
            if (!CONFIG_DIR.toFile().exists()) {
                CONFIG_DIR.toFile().mkdirs();
            }

            if (CONFIG_FILE.exists()) {
                try (FileReader reader = new FileReader(CONFIG_FILE)) {
                    data = GSON.fromJson(reader, ConfigData.class);
                    if (data == null) {
                        data = new ConfigData();
                    }
                }
                LOGGER.info("[CobbleAdmin] Yapılandırma dosyası başarıyla yüklendi.");
            } else {
                save();
                LOGGER.info("[CobbleAdmin] Varsayılan yapılandırma dosyası oluşturuldu: {}", CONFIG_FILE.getPath());
            }
        } catch (Exception e) {
            LOGGER.error("[CobbleAdmin] Yapılandırma yüklenirken hata oluştu, varsayılanlar kullanılıyor.", e);
            data = new ConfigData();
        }
    }

    public static void save() {
        try {
            if (!CONFIG_DIR.toFile().exists()) {
                CONFIG_DIR.toFile().mkdirs();
            }
            try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
                GSON.toJson(data, writer);
            }
        } catch (IOException e) {
            LOGGER.error("[CobbleAdmin] Yapılandırma kaydedilemedi!", e);
        }
    }

    public static ConfigData get() {
        if (data == null) {
            data = new ConfigData();
        }
        if (data.customAdmins == null) {
            data.customAdmins = new java.util.HashMap<>();
        }
        return data;
    }

    public static boolean isCustomAdmin(java.util.UUID uuid) {
        if (uuid == null) return false;
        return get().customAdmins.containsKey(uuid.toString());
    }

    public static boolean addCustomAdmin(java.util.UUID uuid, String name) {
        if (uuid == null) return false;
        get().customAdmins.put(uuid.toString(), name != null ? name : "Bilinmiyor");
        save();
        return true;
    }

    public static boolean removeCustomAdmin(java.util.UUID uuid) {
        if (uuid == null) return false;
        boolean removed = get().customAdmins.remove(uuid.toString()) != null;
        if (removed) {
            save();
        }
        return removed;
    }

    public static java.util.Map<String, String> getCustomAdmins() {
        return java.util.Collections.unmodifiableMap(get().customAdmins);
    }

    public static void reload() {
        load();
    }
}
