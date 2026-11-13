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
    private static final String prefix = "§3§lLobby §7» §e";
    private static final String discordPrefix = "§5§lDiscord §7» §r";
    private static final String teamPrefix = "§6§lTEAM §7» §r";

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

    public static void sendDiscordLink(Player player, String discordLink) {
        player.sendMessage(discordPrefix + "§7Wir haben auch einen §eDiscord Server§7!");
        Component message = Helper.createComponent(discordPrefix + "§7Klicke ")
            .append(Helper.createComponent("§5§l§nhier")
                .clickEvent(ClickEvent.openUrl(discordLink))
                .hoverEvent(HoverEvent.showText(Helper.createComponent("§fKlicke, um weitergeleitet\nzu werden!"))))
            .append(Helper.createComponent("§7, um dich zu verbinden!"));
        player.sendMessage(message);
    }

    public static void sendTeamMessage(Player player, String message) {
        String fullMessage = teamPrefix + Helper.getPlayerRankName(player) + "§8: §r" + message;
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
