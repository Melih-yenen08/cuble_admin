package com.cobbleadmin;

import com.cobbleadmin.command.CobbleAdminCommands;
import com.cobbleadmin.config.CobbleAdminConfig;
import com.cobbleadmin.listener.FreezeManager;
import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CobbleAdmin implements ModInitializer, DedicatedServerModInitializer {
    public static final String MOD_ID = "cobbleadmin";
    public static final String MOD_NAME = "CobbleAdmin";
    public static final String MOD_VERSION = "1.0.0";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

    @Override
    public void onInitialize() {
        LOGGER.info("=================================================");
        LOGGER.info(" [CobbleAdmin] Sunucu-Taraflı Admin Modu Başlatılıyor... (v{})", MOD_VERSION);
        LOGGER.info("=================================================");

        // 1. Yapılandırma dosyasını yükle
        CobbleAdminConfig.load();

        // 2. Komutları kaydet
        CommandRegistrationCallback.EVENT.register(CobbleAdminCommands::register);

        // 3. Freeze ve olay dinleyicilerini kaydet
        FreezeManager.registerEvents();

        LOGGER.info("[CobbleAdmin] Tüm admin komutları ve koruma modülleri başarıyla yüklendi!");
    }

    @Override
    public void onInitializeServer() {
        // Dedicated server ortamında ek başlangıç işlemleri
        LOGGER.info("[CobbleAdmin] Dedicated Server ortamı algılandı. İstemci (Client) kurulumu gerekmez.");
    }
}
