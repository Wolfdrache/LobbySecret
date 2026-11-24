package com.wolfdrache.lobbysecret.leaderboard;

import com.wolfdrache.leaderboard.IPlayerStats;
import com.wolfdrache.lobbysecret.General.manager.CoinManager;
import org.bukkit.OfflinePlayer;

public class CoinPlayer implements IPlayerStats {
    private final OfflinePlayer player;

    public CoinPlayer(OfflinePlayer player) {
        this.player = player;
    }

    @Override
    public int getPoints() {
        return CoinManager.getCoinService().getAllTimeCoins(player);
    }

    @Override
    public String getPointsStatistics() {
        return CoinManager.getCoinService().getAllTimePercentage(player) + "%";
    }
}
