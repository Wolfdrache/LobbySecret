package com.wolfdrache.lobbysecret.General.helper;

import org.bukkit.entity.Player;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

public class MessageHelper {
    private static final String prefix = "§3§lLobby §7 >> §e";

    public static Component createComponent(String text) {
        return LegacyComponentSerializer.legacySection().deserialize(text);
    }

    public static void sendMessage(Player player, String message) {
        player.sendMessage(prefix + message);
    }
    
    public static String formatNumber(int number) {
        return String.format("%03d", number);
    }
}
