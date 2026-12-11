package com.wolfdrache.lobbysecret.leaderboard;

import com.wolfdrache.helper.Helper;
import com.wolfdrache.leaderboard.IPlayerStats;
import com.wolfdrache.leaderboard.LeaderBoardManager;
import com.wolfdrache.lobbysecret.LobbySecret;
import com.wolfdrache.serverapi.ApiService;
import com.wolfdrache.serverapi.coins.CoinService;
import com.wolfdrache.serverapi.gamemodes.IStatsManager;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class CoinLeaderBoard implements IStatsManager {
    private static CoinLeaderBoard instance;
    private final LeaderBoardManager leaderBoardManager;

    public CoinLeaderBoard () {
        this.leaderBoardManager = new LeaderBoardManager(LobbySecret.getInstance(), this::getPlayerStats, getStartLeaderBoard());
        instance = this;
    }

    private List<UUID> getStartLeaderBoard() {
        OfflinePlayer[] allOfflinePlayers = Bukkit.getOfflinePlayers();
        List<UUID> playerUUIDs = new ArrayList<>();
        for (OfflinePlayer player : allOfflinePlayers) {
            playerUUIDs.add(player.getUniqueId());
        }
        return playerUUIDs;
    }

    public void onPlayerJoin(Player player) {
        leaderBoardManager.onPlayerLoaded(player);
    }

    @Override
    public CoinPlayer getPlayerStats(OfflinePlayer player) {
        return new CoinPlayer(player);
    }

    @Override
    public void showPlayerStats(Player player, OfflinePlayer targetPlayer) {
        CoinService coinService = ApiService.getCoinService();
        player.sendMessage("§8§m------------------------------");
        player.sendMessage("§6§lCoin§7-§fStats von §e" + Helper.getPlayerRankName(targetPlayer));
        player.sendMessage("§8§m------------------------------");
        player.sendMessage("§7Coins: §6" + Helper.formatNumber(coinService.getCoins(targetPlayer)) + " Coins.");
        player.sendMessage("§7Prozentuale Coins im Umlauf: §e" + coinService.getPercentage(targetPlayer) + "%");
        player.sendMessage("§7Insgesamter Coin-Wert: §6" + Helper.formatNumber(coinService.getAllTimeCoins(targetPlayer)) + " Coins.");
        player.sendMessage("§7Prozentualer Coin-Gesamtwert: §e" + coinService.getAllTimePercentage(targetPlayer) + "%");
        player.sendMessage("§7Coins ausgegeben: §a" + Helper.formatNumber(coinService.getSpentCoins(targetPlayer)) + " Coins.");
        player.sendMessage("§7Rang: §6" + getRankForPlayer(targetPlayer));
        player.sendMessage("§8§m------------------------------");
        player.sendMessage("§7Alle Coins im Umlauf: §6" + Helper.formatNumber(coinService.getCoinsFromAllPlayers()) + " Coins.");
        player.sendMessage("§7Gesamter Coin-Wert aller Spieler: §6" + Helper.formatNumber(ApiService.getCoinService().getAllTimeCoinsFromAllPlayers()) + " Coins.");
        player.sendMessage("§8§m------------------------------");
    }

    @Override
    public void updateLeaderboard() {
        leaderBoardManager.updateLeaderboard();
    }

    @Override
    public void despawnArmorstands() {
        leaderBoardManager.removeOldArmorstands(LobbySecret.getInstance());
    }

    @Override
    public void savePlayerStats(Player player, boolean removeAfter) {
        return;
    }

    @Override
    public int getRankForPlayer(OfflinePlayer target) {
        return leaderBoardManager.getRank(target);
    }

    @Override
    public OfflinePlayer getPlayerAtRank(int rank) {
        return leaderBoardManager.getPlayerAtRank(rank);
    }

    public int getLowestRankLB() {
        return leaderBoardManager.getLowestLeaderboardRank();
    }

    @Override
    public int getPointsForRank(int rank) {
        return leaderBoardManager.getPointsOfRank(rank);
    }

    public int getLowestPointsForLeaderboard() {
        return getPointsForRank(getLowestRankLB());
    }

    public static int getRankOfPlayerStatic(OfflinePlayer player) {
        return instance.getRankForPlayer(player);
    }
}
