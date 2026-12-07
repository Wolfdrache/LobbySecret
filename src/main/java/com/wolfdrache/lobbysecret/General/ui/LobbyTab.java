package com.wolfdrache.lobbysecret.General.ui;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.wolfdrache.lobbysecret.General.gadgets.Pets.PetManager;
import com.wolfdrache.lobbysecret.General.gadgets.Titles.TitleManager;
import org.bukkit.Bukkit;
import org.bukkit.World;

import com.wolfdrache.friends.FriendsService;
import com.wolfdrache.helper.Helper;
import com.wolfdrache.lobbysecret.LobbySecret;
import com.wolfdrache.lobbysecret.General.lobbyConfig.LobbyConfigManager;
import com.wolfdrache.lobbysecret.General.lobbyConfig.PlayerLobbyConfig;
import com.wolfdrache.party.api.PartyService;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;


public class LobbyTab {
    private final LobbyConfigManager lobbyConfigManager;
    private final FriendsService friendsService;
    private final PartyService partyService;
    private final PetManager petManager;
    private final TitleManager titleManager;

    public LobbyTab(LobbyConfigManager lobbyConfigManager, FriendsService friendsService, PartyService partyService, PetManager petManager, TitleManager titleManager) {
        this.lobbyConfigManager = lobbyConfigManager;
        this.friendsService = friendsService;
        this.partyService = partyService;
        this.petManager = petManager;
        this.titleManager = titleManager;
    }

    public void updateTab(World world) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            for (Player otherPlayer : Bukkit.getOnlinePlayers()) {
                if (otherPlayer == player) continue;
                if (!player.getWorld().equals(otherPlayer.getWorld())) {
                    player.hidePlayer(LobbySecret.getInstance(), otherPlayer);
                }
            }
        }

        int onlinePlayers = Bukkit.getOnlinePlayers().size();
        int maxPlayers = Bukkit.getMaxPlayers();
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Europe/Berlin"));
        String date = now.toLocalDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
        String time = now.toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm:ss"));

        Component header = Helper.createComponent("§6§lPixelGames§7§l.§c§lzap§7§l.§e§lcluod §8| §7§lSpieler §aonline§8: §f" + onlinePlayers + "§7/" +  maxPlayers + "\n");
        Component footer = Helper.createComponent("\n§7§lDatum: §e" + date + " §8| §7§lUhrzeit: §e" + time +
            "\n§d§lDiscord§7§l: §7nutze §6/discord"
        );

        for (Player player : world.getPlayers()) {
            player.sendPlayerListHeaderAndFooter(header, footer);
            
            // Keep the tab-list ping objective in sync for every visible lobby player.
            Scoreboard playerScoreboard = player.getScoreboard();
            Objective pingObj = playerScoreboard.getObjective("ping");
            if (pingObj != null) {
                for (Player listedPlayer : world.getPlayers()) {
                    pingObj.getScore(listedPlayer.getName()).setScore(listedPlayer.getPing());
                }
            }
            PlayerLobbyConfig playerConfig = lobbyConfigManager.getPlayerLobbyConfig(player);
            List<Player> playersToShow = world.getPlayers();
            switch (playerConfig.playerVisibility) {
                case FRIENDS:
                    playersToShow.removeIf(otherPlayer -> !friendsService.areFriends(player, otherPlayer));
                    break;
                case PARTY:
                    playersToShow.removeIf(otherPlayer -> !partyService.areSameParty(player, otherPlayer));
                    break;
                case ALL:
                    break;
                case NONE:
                    playersToShow.clear();
                    break;
                case TEAM:
                    playersToShow.removeIf(otherPlayer -> !otherPlayer.hasPermission("team.team"));
                    break;
                case PARTY_FRIENDS:
                    playersToShow.removeIf(otherPlayer -> !partyService.areSameParty(player, otherPlayer) && !friendsService.areFriends(player, otherPlayer));
                    break;
            }
            for (Player otherPlayer : world.getPlayers()) {
                if (otherPlayer == player) continue;
                if (!playersToShow.contains(otherPlayer)) {
                    player.hidePlayer(LobbySecret.getInstance(), otherPlayer);
                    Entity pet = petManager.getPetForPlayer(otherPlayer);
                    if (pet != null) {
                        player.hideEntity(LobbySecret.getInstance(), pet);
                    }
                    Entity titleEntity = titleManager.getTitleEntity(otherPlayer);
                    if (titleEntity != null) {
                        player.hideEntity(LobbySecret.getInstance(), titleEntity);
                    }
                } else {
                    player.showPlayer(LobbySecret.getInstance(), otherPlayer);
                    Entity pet = petManager.getPetForPlayer(otherPlayer);
                    if (pet != null) {
                        player.showEntity(LobbySecret.getInstance(), pet);
                    }
                    Entity titleEntity = titleManager.getTitleEntity(otherPlayer);
                    if (titleEntity != null) {
                        player.showEntity(LobbySecret.getInstance(), titleEntity);
                    }
                }
            }
        }
    }
}
