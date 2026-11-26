package com.wolfdrache.lobbysecret.General.helper;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import com.wolfdrache.helper.Helper;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;

public class MessageHelper {
    public enum Prefix {
        LOBBY("§3§lLobby §7» §e"),
        DISCORD("§5§lDiscord §7» §r"),
        TEAM("§6§lTEAM §7» §r");

        public final String prefix;

        Prefix(String prefix) {
            this.prefix = prefix;
        }
    }

    public static void sendMessage(Player player, String message) {
        player.sendMessage(Prefix.LOBBY.prefix + message);
    }

    public static void sendMessage(Player player, Prefix prefix, String message) {
        player.sendMessage(prefix.prefix + message);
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
        return loginDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
    }

    public static void sendDiscordLink(Player player, String discordLink) {
        player.sendMessage(Prefix.DISCORD.prefix + "§7Wir haben auch einen §eDiscord Server§7!");
        Component message = Helper.createComponent(Prefix.DISCORD.prefix + "§7Klicke ")
            .append(Helper.createComponent("§5§l§nhier")
                .clickEvent(ClickEvent.openUrl(discordLink))
                .hoverEvent(HoverEvent.showText(Helper.createComponent("§fKlicke, um weitergeleitet\nzu werden!"))))
            .append(Helper.createComponent("§7, um dich zu verbinden!"));
        player.sendMessage(message);
    }

    public static void sendTeamMessage(Player player, String message) {
        String fullMessage = Prefix.TEAM.prefix + Helper.getPlayerRankName(player) + "§8: §r" + message;
        for (Player teamMember : new ArrayList<>(Bukkit.getOnlinePlayers().stream().filter(p -> p.hasPermission("team.team")).toList())) {
            teamMember.sendMessage(fullMessage);
        }
    }

    public static String percentageBar(int percentage, int sections) {
        StringBuilder bar = new StringBuilder();
        for (int i = 0; i < sections; i++) {
            if (i < percentage/(100/sections)) {
                bar.append("§a■");
            } else {
                bar.append("§7■");
            }
        }
        return bar.toString();
    }

    public static int getPercentage(int allProgress, int allNeeded) {
        if (allNeeded == 0) {
            return 0;
        }
        return (int) Math.round((double) allProgress / allNeeded * 100);
    }
}
