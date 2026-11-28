package com.cobbleadmin.util;

import com.cobbleadmin.config.CobbleAdminConfig;
import me.lucko.fabric.api.permissions.v0.Permissions;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;

public class PermissionHandler {

    // Permission Node Sabitleri
    public static final String BASE = "cobbleadmin";
    public static final String ADMIN = "cobbleadmin.admin";
    public static final String HEAL = "cobbleadmin.heal";
    public static final String INSPECT = "cobbleadmin.inspect";
    public static final String GIVE = "cobbleadmin.give";
    public static final String EDIT = "cobbleadmin.edit";
    public static final String OPEN_PC = "cobbleadmin.openpc";
    public static final String WIPE = "cobbleadmin.wipe";
    public static final String FREEZE = "cobbleadmin.freeze";
    public static final String RELOAD = "cobbleadmin.reload";

    /**
     * LuckPerms veya Fabric Permissions API ile yetki kontrolü yapar.
     * OP tarafından tanımlanmış özel adminleri de kontrol eder.
     * Eğer izin eklentisi yoksa varsayılan Minecraft Vanilla OP seviyesini kontrol eder.
     *
     * @param source Komutu yürüten kaynak (oyuncu veya konsol)
     * @param permissionNode İzin düğümü (Örn: cobbleadmin.heal)
     * @param defaultOpLevel Vanilla OP seviyesi (Genelde 2 veya 3)
     * @return Yetki varsa true, yoksa false
     */
    public static boolean check(ServerCommandSource source, String permissionNode, int defaultOpLevel) {
        // Konsol veya RCON her zaman tam yetkiye sahiptir
        if (source.getEntity() == null || !(source.getEntity() instanceof ServerPlayerEntity player)) {
            return true;
        }

        // OP tarafından tanımlanmış özel CobbleAdmin yöneticisi kontrolü
        if (CobbleAdminConfig.isCustomAdmin(player.getUuid())) {
            return true;
        }

        try {
            // LuckPerms / Fabric Permissions API denetimi
            return Permissions.check(source, permissionNode, defaultOpLevel) ||
                   Permissions.check(source, ADMIN, 4);
        } catch (Throwable t) {
            // Fallback: Vanilla OP denetimi
            return source.hasPermissionLevel(defaultOpLevel) || source.hasPermissionLevel(4);
        }
    }

    /**
     * Yalnızca gerçek sunucu yöneticisi (Vanilla OP Seviye 4 veya Konsol) olanları doğrular.
     * Yeni admin tanımlama ve yetki alma işlemleri yalnızca bu seviyede yapılabilir.
     */
    public static boolean isOperator(ServerCommandSource source) {
        if (source.getEntity() == null || !(source.getEntity() instanceof ServerPlayerEntity)) {
            return true;
        }
        return source.hasPermissionLevel(4);
    }

    public static boolean hasAdmin(ServerCommandSource source) {
        return check(source, ADMIN, 4);
    }
}
