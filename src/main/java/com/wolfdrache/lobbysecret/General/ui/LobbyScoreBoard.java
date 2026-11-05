package com.wolfdrache.lobbysecret.General.ui;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import com.wolfdrache.lobbysecret.General.helper.MessageHelper;
import com.wolfdrache.lobbysecret.General.manager.CoinManager;

import net.luckperms.api.LuckPerms;

public class LobbyScoreBoard {
    public static class ScoreboardData {
        public Team rank;
        public Team coins;
        public Team playTime;
        public Team playerCount;
        public Team date;
    }
    private final LuckPerms luckPerms;
    private final Map<Player, ScoreboardData> boards = new HashMap<>();
    private final CoinManager coinManager;

    public LobbyScoreBoard(CoinManager coinManager, LuckPerms luckPerms) {
        this.coinManager = coinManager;
        this.luckPerms = luckPerms;
    }

    public void updateScoreBoard(World world) {
        for (Player player : world.getPlayers()) {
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

        data.rank.suffix(MessageHelper.createComponent(getRank(player)));
        data.coins.suffix(MessageHelper.createComponent("" + coinManager.getCoins(player)));
        data.playTime.suffix(MessageHelper.createComponent(getPlayTime(player)));
        data.playerCount.suffix(MessageHelper.createComponent(getPlayerCount()));
        data.date.suffix(MessageHelper.createComponent(getDate()));
    }

    private String getDate() {
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Europe/Berlin"));
        return now.toLocalDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
    }

    private String getRank(Player player) {
        return luckPerms.getUserManager().getUser(player.getUniqueId()).getPrimaryGroup();
    }

    private String getPlayTime(Player player) {
        long playTime = player.getStatistic(org.bukkit.Statistic.PLAY_ONE_MINUTE);
        long days = playTime / (60 * 24);
        long hours = (playTime / 60) % 24;
        long minutes = (playTime % 60);
        return String.format("%03d:%02d:%02d", days, hours, minutes);
    }

    private String getPlayerCount() {
        return Bukkit.getOnlinePlayers().size() + "§8/§7" + Bukkit.getMaxPlayers();
    }

    private void createScoreboard(Player player) {
        if (boards.containsKey(player)) {
            return; // Scoreboard already exists for this player
        }
        ScoreboardData data = new ScoreboardData();

        Scoreboard board = Bukkit.getScoreboardManager().getNewScoreboard();

        Objective objective = board.registerNewObjective("lobby", Criteria.DUMMY, MessageHelper.createComponent("§6§lPixelGames§7§l.§e§leu"));
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);

        int score = 15;
        objective.getScore("§7§m               ").setScore(score--);
        objective.getScore("§7Dein Rang§8:").setScore(score--);
        data.rank = registerLine(board, objective, "rank", "§1", "§7§l➜ ", score--);
        objective.getScore(" ").setScore(score--);
        objective.getScore("§7Deine Coins§8:").setScore(score--);
        data.coins = registerLine(board, objective, "coins", "§2", "§7§l➜ §e", score--);
        objective.getScore("  ").setScore(score--);
        objective.getScore("§7Spielzeit§8:").setScore(score--);
        data.playTime = registerLine(board, objective, "playTime", "§3", "§7§l➜ §d", score--);
        objective.getScore("   ").setScore(score--);
        objective.getScore("§7Spieler§8:").setScore(score--);
        data.playerCount = registerLine(board, objective, "playerCount", "§4", "§7§l➜ §a", score--);
        objective.getScore("    ").setScore(score--);
        data.date = registerLine(board, objective, "date", "§5", "§7§l➜ §b", score--);
        objective.getScore("§7§m               §r").setScore(score--);

        player.setScoreboard(board);
        boards.put(player, data);
    }

    private Team registerLine(Scoreboard board, Objective objective,
                String teamName, String entry, String prefix, int score) {

        Team team = board.registerNewTeam(teamName);
        team.prefix(MessageHelper.createComponent(prefix));
        team.suffix(MessageHelper.createComponent(""));
        team.addEntry(entry);

        objective.getScore(entry).setScore(score);
        return team;
    }
}
