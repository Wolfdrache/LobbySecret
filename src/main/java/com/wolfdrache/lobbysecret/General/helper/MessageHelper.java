package com.wolfdrache.lobbysecret.General.helper;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

public class MessageHelper {
    private static final String prefix = "§3§lLobby §7 >> §e";

    public static Component createComponent(String text) {
        return LegacyComponentSerializer.legacySection().deserialize(text).decoration(TextDecoration.ITALIC, false);
    }

    public static void sendMessage(Player player, String message) {
        player.sendMessage(prefix + message);
    }
    
    public static String formatNumber(int number) {
        return String.format("%03d", number);
    }

    public static String getLastOnline(OfflinePlayer offlinePlayer) {
        long lastLogin = offlinePlayer.getLastSeen();
        if (lastLogin <= 0) {
            return "Unbekannt";
        }
        LocalDateTime loginDate = LocalDateTime.ofInstant(
            Instant.ofEpochMilli(lastLogin),
            ZoneId.systemDefault()
        );
        String formattedDate = loginDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
        return formattedDate;
    }
}
