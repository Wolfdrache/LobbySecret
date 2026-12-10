package com.wolfdrache.lobbysecret.leaderboard;

import com.wolfdrache.leaderboard.LeaderBoardManager;
import com.wolfdrache.lobbysecret.LobbySecret;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class CoinLeaderBoard {
    private static CoinLeaderBoard instance;
    private final LeaderBoardManager leaderBoardManager;

    public CoinLeaderBoard () {
        this.leaderBoardManager = new LeaderBoardManager(LobbySecret.getInstance(), this::getPlayerData, getStartLeaderBoard());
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

    public CoinPlayer getPlayerData(OfflinePlayer player) {
        return new CoinPlayer(player);
    }

    public void updateLeaderboard() {
        leaderBoardManager.updateLeaderboard();
    }

    public void despawnArmorstands() {
        leaderBoardManager.removeOldArmorstands(LobbySecret.getInstance());
    }

    public int getLowestRankLB() {
        return leaderBoardManager.getLowestLeaderboardRank();
    }

    public int getPointsForRank(int rank) {
        return leaderBoardManager.getPointsOfRank(rank);
    }

    public int getLowestPointsForLeaderboard() {
        return getPointsForRank(getLowestRankLB());
    }

    public int getRankOfPlayer(OfflinePlayer player) {
        return leaderBoardManager.getRank(player);
    }
    public static int getRankOfPlayerStatic(OfflinePlayer player) {
        return instance.getRankOfPlayer(player);
    }
}
