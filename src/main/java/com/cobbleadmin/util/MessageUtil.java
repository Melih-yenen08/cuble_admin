package com.cobbleadmin.util;

import com.cobbleadmin.config.CobbleAdminConfig;
import com.cobblemon.mod.common.api.pokemon.stats.Stat;
import com.cobblemon.mod.common.api.pokemon.stats.Stats;
import com.cobblemon.mod.common.pokemon.Gender;
import com.cobblemon.mod.common.pokemon.Move;
import com.cobblemon.mod.common.pokemon.Pokemon;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

import java.util.List;

public class MessageUtil {

    public static Text format(String message) {
        return Text.literal(message.replace("&", "§"));
    }

    public static void send(ServerCommandSource source, String message) {
        source.sendMessage(format(CobbleAdminConfig.get().chatPrefix + message));
    }

    public static void sendSuccess(ServerCommandSource source, String message) {
        send(source, "§a" + message);
    }

    public static void sendError(ServerCommandSource source, String message) {
        send(source, "§c" + message);
    }

    public static void sendInfo(ServerCommandSource source, String message) {
        send(source, "§e" + message);
    }

    public static void broadcastToAdmins(MinecraftServer server, String action) {
        if (!CobbleAdminConfig.get().broadcastAdminActionsToOps || server == null) {
            return;
        }
        Text msg = format("§8[§cAdminLog§8] §7" + action);
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            if (PermissionHandler.check(player.getCommandSource(), PermissionHandler.ADMIN, 3)) {
                player.sendMessage(msg, false);
            }
        }
    }

    /**
     * Bir Pokémon için detaylı ve şık sohbet kartı oluşturur ve gönderir.
     */
    public static void sendPokemonInspectCard(ServerCommandSource source, Pokemon pokemon, int slotIndex) {
        if (pokemon == null) {
            source.sendMessage(format("§8[§7Slot " + (slotIndex + 1) + "§8] §8§o(Boş Yuva)"));
            return;
        }

        String speciesName = pokemon.getSpecies().getName();
        int level = pokemon.getLevel();
        boolean shiny = pokemon.getShiny();
        String shinyMark = shiny ? " §6★ (Shiny)" : "";

        String genderIcon = "§7-";
        if (pokemon.getGender() == Gender.MALE) genderIcon = "§9♂";
        else if (pokemon.getGender() == Gender.FEMALE) genderIcon = "§d♀";

        String nature = pokemon.getNature().getName().getPath();
        nature = nature.substring(0, 1).toUpperCase() + nature.substring(1);

        String ability = pokemon.getAbility().getName();
        String heldItem = pokemon.heldItem().isEmpty() ? "§7Yok" : pokemon.heldItem().getName().getString();

        // IV Hesaplama
        int hpIv = pokemon.getIvs().getOrDefault(Stats.HP);
        int atkIv = pokemon.getIvs().getOrDefault(Stats.ATTACK);
        int defIv = pokemon.getIvs().getOrDefault(Stats.DEFENCE);
        int spaIv = pokemon.getIvs().getOrDefault(Stats.SPECIAL_ATTACK);
        int spdIv = pokemon.getIvs().getOrDefault(Stats.SPECIAL_DEFENCE);
        int speIv = pokemon.getIvs().getOrDefault(Stats.SPEED);
        int totalIv = hpIv + atkIv + defIv + spaIv + spdIv + speIv;
        int ivPercent = (int) Math.round((totalIv / 186.0) * 100.0);

        // EV Hesaplama
        int hpEv = pokemon.getEvs().getOrDefault(Stats.HP);
        int atkEv = pokemon.getEvs().getOrDefault(Stats.ATTACK);
        int defEv = pokemon.getEvs().getOrDefault(Stats.DEFENCE);
        int spaEv = pokemon.getEvs().getOrDefault(Stats.SPECIAL_ATTACK);
        int spdEv = pokemon.getEvs().getOrDefault(Stats.SPECIAL_DEFENCE);
        int speEv = pokemon.getEvs().getOrDefault(Stats.SPEED);
        int totalEv = hpEv + atkEv + defEv + spaEv + spdEv + speEv;

        // Başlık Satırı
        source.sendMessage(format("§8§m------------------------------------------------"));
        MutableText header = Text.literal("§eSlot #" + (slotIndex + 1) + ": §b" + speciesName + " §7(Lv. " + level + ")" + shinyMark + " " + genderIcon);
        source.sendMessage(header);

        // Genel Özellikler
        source.sendMessage(format(" §7Doğa: §f" + nature + " §8| §7Yetenek: §f" + ability + " §8| §7Eşya: §f" + heldItem));
        source.sendMessage(format(" §7Dostluk: §f" + pokemon.getFriendship() + "/255 §8| §7Can: §f" + pokemon.getCurrentHealth() + "/" + pokemon.getMaxHealth()));

        // IV Satırı
        String ivColor = ivPercent >= 80 ? "§a" : (ivPercent >= 50 ? "§e" : "§c");
        source.sendMessage(format(" §6IVs (" + ivColor + ivPercent + "%§6): §7HP: §f" + hpIv + " §8| §7Atk: §f" + atkIv + " §8| §7Def: §f" + defIv + " §8| §7SpA: §f" + spaIv + " §8| §7SpD: §f" + spdIv + " §8| §7Spe: §f" + speIv));

        // EV Satırı
        source.sendMessage(format(" §3EVs (" + totalEv + "/510): §7HP: §f" + hpEv + " §8| §7Atk: §f" + atkEv + " §8| §7Def: §f" + defEv + " §8| §7SpA: §f" + spaEv + " §8| §7SpD: §f" + spdEv + " §8| §7Spe: §f" + speEv));

        // Saldırılar (Moves)
        StringBuilder movesStr = new StringBuilder(" §dHamleler: ");
        List<Move> moveList = pokemon.getMoveSet().getMoves();
        for (int i = 0; i < moveList.size(); i++) {
            Move m = moveList.get(i);
            movesStr.append("§f").append(m.getDisplayName().getString()).append(" §7(").append(m.getCurrentPp()).append("/").append(m.getMaxPp()).append(")");
            if (i < moveList.size() - 1) {
                movesStr.append(" §8• ");
            }
        }
        source.sendMessage(format(movesStr.toString()));

        // Tıklanabilir Hızlı Düzenleme Butonu (Chat üzerinden)
        MutableText quickActions = Text.literal(" §8[§e⚡ Düzenle§8] ")
                .styled(style -> style
                        .withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/cadmin edit " + source.getName() + " " + (slotIndex + 1) + " "))
                        .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Text.literal("§7Bu slotu düzenlemek için komutu yapıştır"))));

        MutableText healAction = Text.literal("§8[§a💖 İyileştir§8]")
                .styled(style -> style
                        .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/cadmin heal " + (source.getPlayer() != null ? source.getPlayer().getEntityName() : "")))
                        .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Text.literal("§aPartiyi tamamen iyileştir"))));

        source.sendMessage(quickActions.append(healAction));
        source.sendMessage(format("§8§m------------------------------------------------"));
    }
}
