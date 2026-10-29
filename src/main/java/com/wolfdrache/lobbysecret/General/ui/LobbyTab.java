package com.wolfdrache.lobbysecret.General.ui;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import org.bukkit.Bukkit;
import org.bukkit.World;

import com.wolfdrache.lobbysecret.LobbySecret;
import com.wolfdrache.lobbysecret.General.helper.MessageHelper;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.RenderType;
import org.bukkit.scoreboard.Scoreboard;


public class LobbyTab {
    public static void updateTab(World world) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            for (Player otherPlayer : Bukkit.getOnlinePlayers()) {
                if (otherPlayer == player) continue;
                if (!player.getWorld().equals(otherPlayer.getWorld())) {
                    player.hidePlayer(LobbySecret.getInstance(), otherPlayer);
                }
            }
        }
        Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
        Objective objective = scoreboard.getObjective("ping");
        if (objective == null) {
            objective = scoreboard.registerNewObjective(
                    "ping", 
                    Criteria.DUMMY,
                    Component.text("Ping"),
                    RenderType.INTEGER
            );
        }

        objective.setDisplaySlot(DisplaySlot.PLAYER_LIST);

        int onlinePlayers = Bukkit.getOnlinePlayers().size();
        int maxPlayers = Bukkit.getMaxPlayers();
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Europe/Berlin"));
        String date = now.toLocalDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
        String time = now.toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm:ss"));

        Component header = MessageHelper.createComponent("§6§lPixelGames§7§l.§e§leu §8| §7§lSpieler §aonline§8: §f" + onlinePlayers + "§7/" +  maxPlayers + "\n");
        Component footer = MessageHelper.createComponent("\n§7§lDatum: §e" + date + " §8| §7§lUhrzeit: §e" + time +
            "\n§d§lDiscord§7§l: §7nutze §6/discord"
        );

        for (Player player : world.getPlayers()) {
            player.sendPlayerListHeaderAndFooter(header, footer);
            int playerPing = player.getPing();
            player.playerListName(MessageHelper.createComponent("§7" + player.getName()));
            objective.getScore(player.getName()).setScore(playerPing);
        }
    }
}
