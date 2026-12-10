package com.wolfdrache.lobbysecret.leaderboard;

import com.wolfdrache.helper.Helper;
import com.wolfdrache.serverapi.ApiService;
import com.wolfdrache.serverapi.coins.CoinService;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class CoinStatsCommand implements TabExecutor {
    private final CoinLeaderBoard coinLeaderBoard;

    public CoinStatsCommand (CoinLeaderBoard coinLeaderBoard) {
        this.coinLeaderBoard = coinLeaderBoard;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }

        NumberFormat format = NumberFormat.getInstance(Locale.GERMANY);

        OfflinePlayer targetPlayer;
        if (args.length == 0) {
            targetPlayer = player;
        } else {
            String playerName = args[0];
            targetPlayer = player.getServer().getOfflinePlayer(playerName);
        }
        if (!targetPlayer.hasPlayedBefore()) {
            player.sendMessage("§7Spieler wurde nicht gefunden.");
            return true;
        }
        CoinService coinService = ApiService.getCoinService();
        player.sendMessage("§8§m------------------------------");
        player.sendMessage("§6§lCoin§7-§fStats von §e" + Helper.getPlayerRankName(targetPlayer));
        player.sendMessage("§8§m------------------------------");
        player.sendMessage("§7Coins: §6" + format.format(coinService.getCoins(targetPlayer)) + " Coins.");
        player.sendMessage("§7Prozentuale Coins im Umlauf: §e" + coinService.getPercentage(targetPlayer) + "%");
        player.sendMessage("§7Insgesamter Coin-Wert: §6" + format.format(coinService.getAllTimeCoins(targetPlayer)) + " Coins.");
        player.sendMessage("§7Prozentualer Coin-Gesamtwert: §e" + coinService.getAllTimePercentage(targetPlayer) + "%");
        player.sendMessage("§7Coins ausgegeben: §a" + format.format(coinService.getSpentCoins(targetPlayer)) + " Coins.");
        player.sendMessage("§7Rang: §6" + coinLeaderBoard.getRankOfPlayer(targetPlayer));
        player.sendMessage("§8§m------------------------------");
        player.sendMessage("§7Alle Coins im Umlauf: §6" + format.format(coinService.getCoinsFromAllPlayers()) + " Coins.");
        player.sendMessage("§7Gesamter Coin-Wert aller Spieler: §6" + format.format(ApiService.getCoinService().getAllTimeCoinsFromAllPlayers()) + " Coins.");
        player.sendMessage("§8§m------------------------------");
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        return List.of();
    }
}
