package com.wolfdrache.lobbysecret.General.ui;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import org.bukkit.Bukkit;
import org.bukkit.World;

import com.wolfdrache.lobbysecret.General.helper.MessageHelper;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;


public class LobbyTab {
    public static void updateTab(World world) {
        int onlinePlayers = Bukkit.getOnlinePlayers().size();
        int maxPlayers = Bukkit.getMaxPlayers();
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Europe/Berlin"));
        String date = now.toLocalDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
        String time = now.toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm:ss"));

        Component footer = MessageHelper.createComponent("\n§7§lDatum: §e" + date + " §8| §7§lUhrzeit: §e" + time +
            "\n§d§lDiscord§7§l: §7nutze §6/discord"
        );
        Component header = MessageHelper.createComponent("§7§lSpieler: §e" + onlinePlayers + " §8| §7§lMaximal: §e" + maxPlayers + "\n");

        for (Player player : world.getPlayers()) {
            player.sendPlayerListHeaderAndFooter(header, footer);
        }
    }
}
