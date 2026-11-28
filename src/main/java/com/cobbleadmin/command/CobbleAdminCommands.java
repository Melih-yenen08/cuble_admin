package com.cobbleadmin.command;

import com.cobbleadmin.config.CobbleAdminConfig;
import com.cobbleadmin.listener.FreezeManager;
import com.cobbleadmin.util.MessageUtil;
import com.cobbleadmin.util.PermissionHandler;
import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.api.pokemon.Natures;
import com.cobblemon.mod.common.api.pokemon.PokemonProperties;
import com.cobblemon.mod.common.api.pokemon.stats.Stat;
import com.cobblemon.mod.common.api.pokemon.stats.Stats;
import com.cobblemon.mod.common.api.storage.party.PlayerPartyStore;
import com.cobblemon.mod.common.api.storage.pc.PCStore;
import com.cobblemon.mod.common.pokemon.Gender;
import com.cobblemon.mod.common.pokemon.Nature;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

import java.util.Locale;

public class CobbleAdminCommands {

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {

        var root = CommandManager.literal("cobbleadmin")
                .requires(source -> PermissionHandler.check(source, PermissionHandler.BASE, 2));

        var rootAlias = CommandManager.literal("cadmin")
                .requires(source -> PermissionHandler.check(source, PermissionHandler.BASE, 2));

        // Subcommand: HEAL
        var healCmd = CommandManager.literal("heal")
                .requires(source -> PermissionHandler.check(source, PermissionHandler.HEAL, 2))
                .executes(CobbleAdminCommands::executeHealSelf)
                .then(CommandManager.argument("target", EntityArgumentType.player())
                        .executes(CobbleAdminCommands::executeHealTarget));

        // Subcommand: INSPECT
        var inspectCmd = CommandManager.literal("inspect")
                .requires(source -> PermissionHandler.check(source, PermissionHandler.INSPECT, 2))
                .then(CommandManager.argument("target", EntityArgumentType.player())
                        .executes(CobbleAdminCommands::executeInspect));

        // Subcommand: GIVE
        var giveCmd = CommandManager.literal("give")
                .requires(source -> PermissionHandler.check(source, PermissionHandler.GIVE, 3))
                .then(CommandManager.argument("target", EntityArgumentType.player())
                        .then(CommandManager.argument("properties", StringArgumentType.greedyString())
                                .executes(CobbleAdminCommands::executeGive)));

        // Subcommand: OPENPC
        var openPcCmd = CommandManager.literal("openpc")
                .requires(source -> PermissionHandler.check(source, PermissionHandler.OPEN_PC, 3))
                .then(CommandManager.argument("target", EntityArgumentType.player())
                        .executes(CobbleAdminCommands::executeOpenPc));

        // Subcommand: FREEZE
        var freezeCmd = CommandManager.literal("freeze")
                .requires(source -> PermissionHandler.check(source, PermissionHandler.FREEZE, 3))
                .then(CommandManager.argument("target", EntityArgumentType.player())
                        .executes(CobbleAdminCommands::executeFreezeToggle)
                        .then(CommandManager.argument("state", BoolArgumentType.bool())
                                .executes(CobbleAdminCommands::executeFreezeSet)));

        // Subcommand: WIPE
        var wipeCmd = CommandManager.literal("wipe")
                .requires(source -> PermissionHandler.check(source, PermissionHandler.WIPE, 4))
                .then(CommandManager.argument("target", EntityArgumentType.player())
                        .then(CommandManager.literal("party")
                                .executes(ctx -> executeWipe(ctx, "party")))
                        .then(CommandManager.literal("pc")
                                .executes(ctx -> executeWipe(ctx, "pc")))
                        .then(CommandManager.literal("all")
                                .executes(ctx -> executeWipe(ctx, "all"))));

        // Subcommand: EDIT
        var editCmd = CommandManager.literal("edit")
                .requires(source -> PermissionHandler.check(source, PermissionHandler.EDIT, 3))
                .then(CommandManager.argument("target", EntityArgumentType.player())
                        .then(CommandManager.argument("slot", IntegerArgumentType.integer(1, 6))
                                // Edit Level
                                .then(CommandManager.literal("level")
                                        .then(CommandManager.argument("value", IntegerArgumentType.integer(1, 100))
                                                .executes(ctx -> executeEditLevel(ctx))))
                                // Edit Shiny
                                .then(CommandManager.literal("shiny")
                                        .then(CommandManager.argument("value", BoolArgumentType.bool())
                                                .executes(ctx -> executeEditShiny(ctx))))
                                // Edit Nature
                                .then(CommandManager.literal("nature")
                                        .then(CommandManager.argument("value", StringArgumentType.word())
                                                .executes(ctx -> executeEditNature(ctx))))
                                // Edit Gender
                                .then(CommandManager.literal("gender")
                                        .then(CommandManager.argument("value", StringArgumentType.word())
                                                .executes(ctx -> executeEditGender(ctx))))
                                // Edit Friendship
                                .then(CommandManager.literal("friendship")
                                        .then(CommandManager.argument("value", IntegerArgumentType.integer(0, 255))
                                                .executes(ctx -> executeEditFriendship(ctx))))
                                // Edit IV
                                .then(CommandManager.literal("iv")
                                        .then(CommandManager.argument("stat", StringArgumentType.word())
                                                .then(CommandManager.argument("value", IntegerArgumentType.integer(0, 31))
                                                        .executes(ctx -> executeEditIv(ctx)))))
                                // Edit EV
                                .then(CommandManager.literal("ev")
                                        .then(CommandManager.argument("stat", StringArgumentType.word())
                                                .then(CommandManager.argument("value", IntegerArgumentType.integer(0, 252))
                                                        .executes(ctx -> executeEditEv(ctx)))))));

        // Subcommand: RELOAD
        var reloadCmd = CommandManager.literal("reload")
                .requires(source -> PermissionHandler.check(source, PermissionHandler.RELOAD, 4))
                .executes(CobbleAdminCommands::executeReload);

        // Subcommand: ADMIN (Yalnızca gerçek sunucu OP / Konsol yetkisi olanlar yönetici tanımlayabilir)
        var adminCmd = CommandManager.literal("admin")
                .requires(PermissionHandler::isOperator)
                .then(CommandManager.literal("add")
                        .then(CommandManager.argument("target", EntityArgumentType.player())
                                .executes(CobbleAdminCommands::executeAdminAdd)))
                .then(CommandManager.literal("remove")
                        .then(CommandManager.argument("target", EntityArgumentType.player())
                                .executes(CobbleAdminCommands::executeAdminRemove)))
                .then(CommandManager.literal("list")
                        .executes(CobbleAdminCommands::executeAdminList));

        // Bind all subcommands to root and alias
        root.then(healCmd).then(inspectCmd).then(giveCmd).then(openPcCmd)
            .then(freezeCmd).then(wipeCmd).then(editCmd).then(reloadCmd).then(adminCmd);

        rootAlias.then(healCmd).then(inspectCmd).then(giveCmd).then(openPcCmd)
            .then(freezeCmd).then(wipeCmd).then(editCmd).then(reloadCmd).then(adminCmd);

        dispatcher.register(root);
        dispatcher.register(rootAlias);
    }

    // -------------------------------------------------------------------------
    // Execution Handlers
    // -------------------------------------------------------------------------

    private static int executeHealSelf(CommandContext<ServerCommandSource> ctx) {
        ServerCommandSource source = ctx.getSource();
        if (source.getPlayer() == null) {
            MessageUtil.sendError(source, "Bu komut konsoldan hedef belirtilmeden çalıştırılamaz!");
            return 0;
        }
        return healPlayer(source, source.getPlayer());
    }

    private static int executeHealTarget(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        ServerCommandSource source = ctx.getSource();
        ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "target");
        return healPlayer(source, target);
    }

    private static int healPlayer(ServerCommandSource source, ServerPlayerEntity target) {
        PlayerPartyStore party = Cobblemon.INSTANCE.getStorage().getParty(target);
        party.heal();
        for (Pokemon p : party) {
            if (p != null) {
                p.heal();
            }
        }
        MessageUtil.sendSuccess(source, target.getEntityName() + " adlı oyuncunun tüm partisi tamamen iyileştirildi!");
        if (source.getPlayer() != target) {
            MessageUtil.sendSuccess(target.getCommandSource(), "Bir yetkili partinizdeki tüm Pokémon'ları iyileştirdi!");
        }
        MessageUtil.broadcastToAdmins(source.getServer(), source.getName() + ", " + target.getEntityName() + " oyuncusunun partisini iyileştirdi.");
        return 1;
    }

    private static int executeInspect(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        ServerCommandSource source = ctx.getSource();
        ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "target");

        PlayerPartyStore party = Cobblemon.INSTANCE.getStorage().getParty(target);
        MessageUtil.sendInfo(source, "§b" + target.getEntityName() + " §7adlı oyuncunun partisindeki Pokémonlar:");

        int count = 0;
        for (int i = 0; i < 6; i++) {
            Pokemon p = party.get(i);
            if (p != null) {
                MessageUtil.sendPokemonInspectCard(source, p, i);
                count++;
            }
        }

        if (count == 0) {
            MessageUtil.sendInfo(source, "§7Bu oyuncunun partisinde hiç Pokémon bulunmuyor.");
        }
        return 1;
    }

    private static int executeGive(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        ServerCommandSource source = ctx.getSource();
        ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "target");
        String propsStr = StringArgumentType.getString(ctx, "properties");

        try {
            PokemonProperties props = PokemonProperties.Companion.parse(propsStr, " ", "=");
            Pokemon pokemon = props.create();

            PlayerPartyStore party = Cobblemon.INSTANCE.getStorage().getParty(target);
            boolean addedToParty = party.add(pokemon);

            if (addedToParty) {
                MessageUtil.sendSuccess(source, target.getEntityName() + " oyuncusunun partisine §b" + pokemon.getSpecies().getName() + "§a başarıyla verildi!");
                MessageUtil.sendSuccess(target.getCommandSource(), "Bir yetkili partinize §b" + pokemon.getSpecies().getName() + "§a ekledi!");
            } else {
                PCStore pc = Cobblemon.INSTANCE.getStorage().getPC(target.getUuid());
                pc.add(pokemon);
                MessageUtil.sendSuccess(source, target.getEntityName() + " oyuncusunun partisi dolu olduğu için Pokémon §ePC Kutusuna§a eklendi!");
                MessageUtil.sendSuccess(target.getCommandSource(), "Partiniz dolu olduğu için yetkili tarafından verilen Pokémon §ePC Kutusuna§a eklendi!");
            }

            MessageUtil.broadcastToAdmins(source.getServer(), source.getName() + " tarafından " + target.getEntityName() + " oyuncusuna Pokémon verildi: " + propsStr);
            return 1;
        } catch (Exception e) {
            MessageUtil.sendError(source, "Pokémon oluşturulamadı! Özellik sözdizimini kontrol edin. Hata: " + e.getMessage());
            return 0;
        }
    }

    private static int executeOpenPc(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        ServerCommandSource source = ctx.getSource();
        ServerPlayerEntity admin = source.getPlayer();
        if (admin == null) {
            MessageUtil.sendError(source, "Bu komut yalnızca oyundaki bir yönetici tarafından çalıştırılabilir!");
            return 0;
        }

        ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "target");
        try {
            PCStore pc = Cobblemon.INSTANCE.getStorage().getPC(target.getUuid());
            new com.cobblemon.mod.common.net.messages.client.storage.pc.OpenPCPacket(pc.getUuid()).sendToPlayer(admin);
            MessageUtil.sendSuccess(source, target.getEntityName() + " adlı oyuncunun PC deposu açıldı.");
            MessageUtil.broadcastToAdmins(source.getServer(), source.getName() + ", " + target.getEntityName() + " oyuncusunun PC deposunu açtı.");
            return 1;
        } catch (Throwable t) {
            MessageUtil.sendError(source, "PC deposu açılamadı: " + t.getMessage());
            return 0;
        }
    }

    private static int executeFreezeToggle(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        ServerCommandSource source = ctx.getSource();
        ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "target");
        boolean nowFrozen = FreezeManager.toggleFreeze(target.getUuid());
        return reportFreeze(source, target, nowFrozen);
    }

    private static int executeFreezeSet(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        ServerCommandSource source = ctx.getSource();
        ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "target");
        boolean state = BoolArgumentType.getBool(ctx, "state");
        FreezeManager.setFrozen(target.getUuid(), state);
        return reportFreeze(source, target, state);
    }

    private static int reportFreeze(ServerCommandSource source, ServerPlayerEntity target, boolean state) {
        if (state) {
            MessageUtil.sendSuccess(source, target.getEntityName() + " donduruldu! (Savaş ve takas yapamaz)");
            MessageUtil.sendError(target.getCommandSource(), "Bir yetkili tarafından donduruldunuz! Şu anda savaş ve takas yapamazsınız.");
            MessageUtil.broadcastToAdmins(source.getServer(), source.getName() + ", " + target.getEntityName() + " oyuncusunu dondurdu.");
        } else {
            MessageUtil.sendSuccess(source, target.getEntityName() + " dondurması kaldırıldı.");
            MessageUtil.sendSuccess(target.getCommandSource(), "Dondurmanız kaldırıldı, artık serbestsiniz.");
            MessageUtil.broadcastToAdmins(source.getServer(), source.getName() + ", " + target.getEntityName() + " oyuncusunun dondurmasını kaldırdı.");
        }
        return 1;
    }

    private static int executeWipe(CommandContext<ServerCommandSource> ctx, String type) throws CommandSyntaxException {
        ServerCommandSource source = ctx.getSource();
        ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "target");

        try {
            if ("party".equalsIgnoreCase(type) || "all".equalsIgnoreCase(type)) {
                PlayerPartyStore party = Cobblemon.INSTANCE.getStorage().getParty(target);
                for (int i = 0; i < 6; i++) {
                    Pokemon p = party.get(i);
                    if (p != null) {
                        party.remove(p);
                    }
                }
            }

            if ("pc".equalsIgnoreCase(type) || "all".equalsIgnoreCase(type)) {
                PCStore pc = Cobblemon.INSTANCE.getStorage().getPC(target.getUuid());
                pc.clearPC();
            }

            MessageUtil.sendSuccess(source, target.getEntityName() + " adlı oyuncunun (" + type.toUpperCase() + ") Pokémon verileri sıfırlandı!");
            MessageUtil.sendError(target.getCommandSource(), "Yetkili tarafından (" + type.toUpperCase() + ") Pokémon verileriniz sıfırlandı!");
            MessageUtil.broadcastToAdmins(source.getServer(), source.getName() + ", " + target.getEntityName() + " oyuncusunun " + type + " verilerini sildi.");
            return 1;
        } catch (Exception e) {
            MessageUtil.sendError(source, "Veriler sıfırlanırken hata oluştu: " + e.getMessage());
            return 0;
        }
    }

    // -------------------------------------------------------------------------
    // Edit Handlers
    // -------------------------------------------------------------------------

    private static Pokemon getSlotPokemon(ServerCommandSource source, ServerPlayerEntity target, int slot1Based) {
        PlayerPartyStore party = Cobblemon.INSTANCE.getStorage().getParty(target);
        Pokemon p = party.get(slot1Based - 1);
        if (p == null) {
            MessageUtil.sendError(source, target.getEntityName() + " oyuncusunun Slot #" + slot1Based + " yuvasında Pokémon yok!");
        }
        return p;
    }

    private static int executeEditLevel(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        ServerCommandSource source = ctx.getSource();
        ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "target");
        int slot = IntegerArgumentType.getInteger(ctx, "slot");
        int level = IntegerArgumentType.getInteger(ctx, "value");

        Pokemon p = getSlotPokemon(source, target, slot);
        if (p == null) return 0;

        p.setLevel(level);
        MessageUtil.sendSuccess(source, target.getEntityName() + " (Slot #" + slot + ") seviyesi " + level + " yapıldı!");
        return 1;
    }

    private static int executeEditShiny(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        ServerCommandSource source = ctx.getSource();
        ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "target");
        int slot = IntegerArgumentType.getInteger(ctx, "slot");
        boolean shiny = BoolArgumentType.getBool(ctx, "value");

        Pokemon p = getSlotPokemon(source, target, slot);
        if (p == null) return 0;

        p.setShiny(shiny);
        MessageUtil.sendSuccess(source, target.getEntityName() + " (Slot #" + slot + ") Shiny durumu: " + shiny);
        return 1;
    }

    private static int executeEditNature(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        ServerCommandSource source = ctx.getSource();
        ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "target");
        int slot = IntegerArgumentType.getInteger(ctx, "slot");
        String natureName = StringArgumentType.getString(ctx, "value").toLowerCase(Locale.ROOT);

        Pokemon p = getSlotPokemon(source, target, slot);
        if (p == null) return 0;

        try {
            Nature nature = Natures.INSTANCE.getNature(natureName);
            if (nature != null) {
                p.setNature(nature);
                MessageUtil.sendSuccess(source, target.getEntityName() + " (Slot #" + slot + ") Doğası: " + nature.getName().getPath());
                return 1;
            } else {
                MessageUtil.sendError(source, "Geçersiz doğa (nature) adı: " + natureName);
                return 0;
            }
        } catch (Exception e) {
            MessageUtil.sendError(source, "Doğa ayarlanamadı: " + e.getMessage());
            return 0;
        }
    }

    private static int executeEditGender(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        ServerCommandSource source = ctx.getSource();
        ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "target");
        int slot = IntegerArgumentType.getInteger(ctx, "slot");
        String genderStr = StringArgumentType.getString(ctx, "value").toUpperCase(Locale.ROOT);

        Pokemon p = getSlotPokemon(source, target, slot);
        if (p == null) return 0;

        try {
            Gender gender = Gender.valueOf(genderStr);
            p.setGender(gender);
            MessageUtil.sendSuccess(source, target.getEntityName() + " (Slot #" + slot + ") Cinsiyeti: " + gender.name());
            return 1;
        } catch (IllegalArgumentException e) {
            MessageUtil.sendError(source, "Geçersiz cinsiyet! Geçerli değerler: MALE, FEMALE, GENDERLESS");
            return 0;
        }
    }

    private static int executeEditFriendship(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        ServerCommandSource source = ctx.getSource();
        ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "target");
        int slot = IntegerArgumentType.getInteger(ctx, "slot");
        int val = IntegerArgumentType.getInteger(ctx, "value");

        Pokemon p = getSlotPokemon(source, target, slot);
        if (p == null) return 0;

        p.setFriendship(val, true);
        MessageUtil.sendSuccess(source, target.getEntityName() + " (Slot #" + slot + ") Dostluk puanı: " + val + "/255");
        return 1;
    }

    private static int executeEditIv(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        ServerCommandSource source = ctx.getSource();
        ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "target");
        int slot = IntegerArgumentType.getInteger(ctx, "slot");
        String statName = StringArgumentType.getString(ctx, "stat").toLowerCase(Locale.ROOT);
        int val = IntegerArgumentType.getInteger(ctx, "value");

        Pokemon p = getSlotPokemon(source, target, slot);
        if (p == null) return 0;

        if ("all".equals(statName)) {
            for (Stat stat : Stats.values()) {
                p.getIvs().set(stat, val);
            }
            MessageUtil.sendSuccess(source, target.getEntityName() + " (Slot #" + slot + ") Tüm IV değerleri " + val + " yapıldı!");
            return 1;
        }

        Stat stat = parseStat(statName);
        if (stat != null) {
            p.getIvs().set(stat, val);
            MessageUtil.sendSuccess(source, target.getEntityName() + " (Slot #" + slot + ") " + stat.getDisplayName().getString() + " IV: " + val);
            return 1;
        } else {
            MessageUtil.sendError(source, "Geçersiz stat! (hp, attack, defence, special_attack, special_defence, speed, all)");
            return 0;
        }
    }

    private static int executeEditEv(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        ServerCommandSource source = ctx.getSource();
        ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "target");
        int slot = IntegerArgumentType.getInteger(ctx, "slot");
        String statName = StringArgumentType.getString(ctx, "stat").toLowerCase(Locale.ROOT);
        int val = IntegerArgumentType.getInteger(ctx, "value");

        Pokemon p = getSlotPokemon(source, target, slot);
        if (p == null) return 0;

        if ("all".equals(statName)) {
            for (Stat stat : Stats.values()) {
                p.getEvs().set(stat, val);
            }
            MessageUtil.sendSuccess(source, target.getEntityName() + " (Slot #" + slot + ") Tüm EV değerleri " + val + " yapıldı!");
            return 1;
        }

        Stat stat = parseStat(statName);
        if (stat != null) {
            p.getEvs().set(stat, val);
            MessageUtil.sendSuccess(source, target.getEntityName() + " (Slot #" + slot + ") " + stat.getDisplayName().getString() + " EV: " + val);
            return 1;
        } else {
            MessageUtil.sendError(source, "Geçersiz stat! (hp, attack, defence, special_attack, special_defence, speed, all)");
            return 0;
        }
    }

    private static Stat parseStat(String name) {
        return switch (name.toLowerCase(Locale.ROOT)) {
            case "hp", "health" -> Stats.HP;
            case "atk", "attack" -> Stats.ATTACK;
            case "def", "defence", "defense" -> Stats.DEFENCE;
            case "spa", "spatk", "special_attack" -> Stats.SPECIAL_ATTACK;
            case "spd", "spdef", "special_defence", "special_defense" -> Stats.SPECIAL_DEFENCE;
            case "spe", "speed" -> Stats.SPEED;
            default -> null;
        };
    }

    private static int executeReload(CommandContext<ServerCommandSource> ctx) {
        ServerCommandSource source = ctx.getSource();
        CobbleAdminConfig.reload();
        MessageUtil.sendSuccess(source, "CobbleAdmin yapılandırması yeniden yüklendi!");
        return 1;
    }

    // -------------------------------------------------------------------------
    // Admin Management Handlers (Yalnızca OP Yetkisine Sahip Kişiler)
    // -------------------------------------------------------------------------

    private static int executeAdminAdd(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        ServerCommandSource source = ctx.getSource();
        ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "target");

        if (CobbleAdminConfig.isCustomAdmin(target.getUuid())) {
            MessageUtil.sendInfo(source, target.getEntityName() + " adlı oyuncu zaten bir CobbleAdmin yöneticisidir.");
            return 0;
        }

        CobbleAdminConfig.addCustomAdmin(target.getUuid(), target.getEntityName());
        MessageUtil.sendSuccess(source, "§b" + target.getEntityName() + "§a başarıyla CobbleAdmin yöneticisi yapıldı!");
        MessageUtil.sendSuccess(target.getCommandSource(), "§6Tebrikler! Bir OP yöneticisi tarafından CobbleAdmin yetkisi tanımlandı. Artık /cadmin komutlarını kullanabilirsiniz.");
        MessageUtil.broadcastToAdmins(source.getServer(), source.getName() + ", " + target.getEntityName() + " oyuncusunu CobbleAdmin yöneticisi yaptı.");
        return 1;
    }

    private static int executeAdminRemove(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        ServerCommandSource source = ctx.getSource();
        ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "target");

        if (!CobbleAdminConfig.isCustomAdmin(target.getUuid())) {
            MessageUtil.sendError(source, target.getEntityName() + " adlı oyuncu kayıtlı bir CobbleAdmin yöneticisi değil.");
            return 0;
        }

        CobbleAdminConfig.removeCustomAdmin(target.getUuid());
        MessageUtil.sendSuccess(source, target.getEntityName() + " adlı oyuncunun CobbleAdmin yöneticiliği kaldırıldı.");
        MessageUtil.sendError(target.getCommandSource(), "CobbleAdmin yetkiniz sunucu yöneticisi (OP) tarafından kaldırıldı.");
        MessageUtil.broadcastToAdmins(source.getServer(), source.getName() + ", " + target.getEntityName() + " oyuncusunun CobbleAdmin yetkisini kaldırdı.");
        return 1;
    }

    private static int executeAdminList(CommandContext<ServerCommandSource> ctx) {
        ServerCommandSource source = ctx.getSource();
        java.util.Map<String, String> admins = CobbleAdminConfig.getCustomAdmins();

        MessageUtil.sendInfo(source, "§e=== Tanımlı CobbleAdmin Yöneticileri (" + admins.size() + ") ===");
        if (admins.isEmpty()) {
            MessageUtil.sendInfo(source, "§7Henüz OP tarafından atanmış özel yönetici yok. (Vanilla OP'lar hariç)");
            return 1;
        }

        int i = 1;
        for (java.util.Map.Entry<String, String> entry : admins.entrySet()) {
            source.sendMessage(MessageUtil.format(" §8" + i + ". §b" + entry.getValue() + " §7(UUID: " + entry.getKey() + ")"));
            i++;
        }
        return 1;
    }
}
