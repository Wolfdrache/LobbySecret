package com.wolfdrache.lobbysecret.leaderboard;

import com.wolfdrache.lobbysecret.General.achievements.AchievementHelper;
import com.wolfdrache.serverapi.coins.CoinUpdateEvent;
import org.bukkit.OfflinePlayer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class CoinUpdateListener implements Listener {
    private final CoinLeaderBoard coinLeaderBoard;

    public CoinUpdateListener(CoinLeaderBoard coinLeaderBoard) {
        this.coinLeaderBoard = coinLeaderBoard;
    }

    @EventHandler
    public void onCoinUpdate(CoinUpdateEvent event) {
        OfflinePlayer player = event.getPlayer();
        AchievementHelper.UpdateAchievementProgress(player, 0, AchievementHelper.AchievementType.COINS);
        AchievementHelper.UpdateAchievementProgress(player, 0, AchievementHelper.AchievementType.COINS_SPENT);
        AchievementHelper.UpdateAchievementProgress(player, 0, AchievementHelper.AchievementType.COIN_VALUE);
        if (event.getUpdateType() == CoinUpdateEvent.UpdateType.SPEND) return;
        coinLeaderBoard.updateLeaderboard();
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        coinLeaderBoard.onPlayerJoin(event.getPlayer());
    }
}
