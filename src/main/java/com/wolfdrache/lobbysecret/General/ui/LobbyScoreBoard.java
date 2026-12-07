package com.wolfdrache.lobbysecret.General.ui;

import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.Statistic;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import com.wolfdrache.helper.Helper;
import com.wolfdrache.lobbysecret.General.lobbyConfig.LobbyConfigItems.ScoreBoardVisibility;
import com.wolfdrache.lobbysecret.General.lobbyConfig.LobbyConfigManager;
import com.wolfdrache.lobbysecret.General.lobbyConfig.PlayerLobbyConfig;
import com.wolfdrache.lobbysecret.General.manager.CoinManager;

public class LobbyScoreBoard {
    public static class ScoreboardData {
        public Team rank;
        public Team coins;
        public Team playTime;
        public Team playerCount;
        public Team date;
        public Objective pingObjective;
    }
    private final Map<Player, ScoreboardData> boards = new HashMap<>();
    private final CoinManager coinManager;
    private final LobbyConfigManager lobbyConfigManager;
    private final NumberFormat format = NumberFormat.getInstance(Locale.GERMANY);

    public LobbyScoreBoard(CoinManager coinManager, LobbyConfigManager lobbyConfigManager) {
        this.coinManager = coinManager;
        this.lobbyConfigManager = lobbyConfigManager;
    }

    public void updateScoreBoard(World world) {
        for (Player player : world.getPlayers()) {
            PlayerLobbyConfig playerConfig = lobbyConfigManager.getPlayerLobbyConfig(player);
            if (playerConfig.scoreBoardVisibility == ScoreBoardVisibility.OFF) {
                if (boards.containsKey(player)) {
                    removeScoreBoard(player);
                }
                continue;
            }
            updateScoreboardForPlayer(player);
        }
    }

    public void removeScoreBoard(Player player) {
        boards.remove(player);
        player.setScoreboard(player.getServer().getScoreboardManager().getNewScoreboard());
    }

    private void updateScoreboardForPlayer(Player player) {
        ScoreboardData data = boards.get(player);
        if (data == null) {
            createScoreboard(player);
            data = boards.get(player);
        }

        data.rank.suffix(Helper.createComponent(Helper.getRankDisplayName(player)));
        data.coins.suffix(Helper.createComponent("§e" + format.format(coinManager.getCoins(player))));
        data.playTime.suffix(Helper.createComponent("§d" + getPlayTime(player)));
        data.playerCount.suffix(Helper.createComponent(getPlayerCount()));
        data.date.suffix(Helper.createComponent("§b" + getDate()));
    }

    private String getDate() {
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Europe/Berlin"));
        return now.toLocalDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
    }

    private String getPlayTime(Player player) {
        long playTime = player.getStatistic(Statistic.PLAY_ONE_MINUTE);
        long seconds = playTime / 20;  // Convert ticks to seconds
        long minutes = seconds / 60;
        long hours = minutes / 60;
        return format.format(hours) + " §7Std.";
    }

    private String getPlayerCount() {
        return "§a" + Bukkit.getOnlinePlayers().size() + "§8/§7" + Bukkit.getMaxPlayers();
    }

    private void createScoreboard(Player player) {
        if (boards.containsKey(player)) {
            return; // Scoreboard already exists for this player
        }
        ScoreboardData data = new ScoreboardData();

        Scoreboard board = Bukkit.getScoreboardManager().getNewScoreboard();

        Objective objective = board.registerNewObjective("lobby", Criteria.DUMMY, Helper.createComponent("§6PixelGames§7.§czap§7.§ecluod"));
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);

        int score = 15;
        objective.getScore("§7§m                  ").setScore(score--);
        objective.getScore("§7Dein Rang§8:").setScore(score--);
        data.rank = registerLine(board, objective, "rank", "§1", "§7§l➜ ", score--);
        objective.getScore(" ").setScore(score--);
        objective.getScore("§7Deine Coins§8:").setScore(score--);
        data.coins = registerLine(board, objective, "coins", "§2", "§7§l➜ ", score--);
        objective.getScore("  ").setScore(score--);
        objective.getScore("§7Spielzeit§8:").setScore(score--);
        data.playTime = registerLine(board, objective, "playTime", "§3", "§7§l➜ ", score--);
        objective.getScore("   ").setScore(score--);
        objective.getScore("§7Spieler§8:").setScore(score--);
        data.playerCount = registerLine(board, objective, "playerCount", "§4", "§7§l➜ ", score--);
        objective.getScore("    ").setScore(score--);
        data.date = registerLine(board, objective, "date", "§5", "§7§l➜ ", score--);
        objective.getScore("§7§m                  §r").setScore(score--);

        // Add ping objective for player list display
        Objective pingObj = board.registerNewObjective(
                "ping",
                Criteria.DUMMY,
                Helper.createComponent("Ping"),
                org.bukkit.scoreboard.RenderType.INTEGER
        );
        pingObj.setDisplaySlot(DisplaySlot.PLAYER_LIST);
        data.pingObjective = pingObj;

        player.setScoreboard(board);
        boards.put(player, data);
    }

    private Team registerLine(Scoreboard board, Objective objective,
                String teamName, String entry, String prefix, int score) {

        Team team = board.registerNewTeam(teamName);
        team.prefix(Helper.createComponent(prefix));
        team.suffix(Helper.createComponent(""));
        team.addEntry(entry);

        objective.getScore(entry).setScore(score);
        return team;
    }
}
