package com.cobbleadmin.listener;

import com.cobbleadmin.util.MessageUtil;
import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.cobblemon.mod.common.api.events.battles.BattleStartedPreEvent;
import com.cobblemon.mod.common.api.events.pokemon.PokemonSentPreEvent;
import net.minecraft.server.network.ServerPlayerEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class FreezeManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("CobbleAdmin");
    private static final Set<UUID> FROZEN_PLAYERS = Collections.synchronizedSet(new HashSet<>());

    public static boolean isFrozen(UUID uuid) {
        return FROZEN_PLAYERS.contains(uuid);
    }

    public static boolean isFrozen(ServerPlayerEntity player) {
        return player != null && isFrozen(player.getUuid());
    }

    public static void setFrozen(UUID uuid, boolean frozen) {
        if (frozen) {
            FROZEN_PLAYERS.add(uuid);
        } else {
            FROZEN_PLAYERS.remove(uuid);
        }
    }

    public static boolean toggleFreeze(UUID uuid) {
        if (FROZEN_PLAYERS.contains(uuid)) {
            FROZEN_PLAYERS.remove(uuid);
            return false;
        } else {
            FROZEN_PLAYERS.add(uuid);
            return true;
        }
    }

    public static int getFrozenCount() {
        return FROZEN_PLAYERS.size();
    }

    public static void clearAll() {
        FROZEN_PLAYERS.clear();
    }

    /**
     * Cobblemon olaylarını dinleyerek dondurulan oyuncuların savaş veya Pokémon fırlatmasını engeller.
     */
    public static void registerEvents() {
        try {
            // Savaş Başlama Kontrolü (Battle Started Pre)
            CobblemonEvents.BATTLE_STARTED_PRE.subscribe(Priority.HIGHEST, (BattleStartedPreEvent event) -> {
                try {
                    for (ServerPlayerEntity player : event.getBattle().getPlayers()) {
                        if (isFrozen(player)) {
                            event.cancel();
                            MessageUtil.sendError(player.getCommandSource(), "Bir yetkili tarafından donduruldunuz! Şu anda savaşa giremezsiniz.");
                            LOGGER.info("[CobbleAdmin] Dondurulmuş oyuncunun savaşı engellendi: {}", player.getEntityName());
                            return kotlin.Unit.INSTANCE;
                        }
                    }
                } catch (Exception e) {
                    LOGGER.debug("Battle freeze check error", e);
                }
                return kotlin.Unit.INSTANCE;
            });

            // Pokémon Fırlatma Kontrolü (Pokemon Sent Pre)
            CobblemonEvents.POKEMON_SENT_PRE.subscribe(Priority.HIGHEST, (PokemonSentPreEvent event) -> {
                try {
                    java.util.UUID ownerUuid = event.getPokemon().getOwnerUUID();
                    if (ownerUuid != null && isFrozen(ownerUuid)) {
                        event.cancel();
                        ServerPlayerEntity player = event.getPokemon().getOwnerPlayer();
                        if (player != null) {
                            MessageUtil.sendError(player.getCommandSource(), "Bir yetkili tarafından donduruldunuz! Pokémon çağıramazsınız.");
                        }
                        return kotlin.Unit.INSTANCE;
                    }
                } catch (Exception e) {
                    LOGGER.debug("Pokemon throw freeze check error", e);
                }
                return kotlin.Unit.INSTANCE;
            });

            LOGGER.info("[CobbleAdmin] Freeze koruma dinleyicileri başarıyla kaydedildi.");
        } catch (Throwable t) {
            LOGGER.warn("[CobbleAdmin] Cobblemon olay dinleyicisi kaydedilemedi (sürüm farklılığı olabilir): {}", t.getMessage());
        }
    }
}
