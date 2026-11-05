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
import com.wolfdrache.lobbysecret.General.helper.RankHelper;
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

    public LobbyScoreBoard(CoinManager coinManager) {
        this.coinManager = coinManager;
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

        data.rank.suffix(MessageHelper.createComponent(RankHelper.getRankPrefix(player)));
        data.coins.suffix(MessageHelper.createComponent("§e" + coinManager.getCoins(player)));
        data.playTime.suffix(MessageHelper.createComponent("§d" + getPlayTime(player)));
        data.playerCount.suffix(MessageHelper.createComponent(getPlayerCount()));
        data.date.suffix(MessageHelper.createComponent("§b" + getDate()));
    }

    private String getDate() {
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Europe/Berlin"));
        return now.toLocalDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
    }

    // private String getRank(Player player) {
    //     User user = LobbySecret.getLuckPerms().getPlayerAdapter(Player.class).getUser(player);
    //     String prefix = user.getCachedData().getMetaData().getPrefix();
    //     return prefix != null ? prefix.replace("&", "§") : "";
    //     // String playerGroup = luckPerms.getUserManager().getUser(player.getUniqueId()).getPrimaryGroup();
    //     // String rankName = luckPerms.getGroupManager().getGroup(playerGroup).getDisplayName();
    //     // return rankName != null ? rankName.replace("&", "§") : playerGroup;
    // }

    private String getPlayTime(Player player) {
        long playTime = player.getStatistic(org.bukkit.Statistic.PLAY_ONE_MINUTE);
        long seconds = playTime / 20;  // Convert ticks to seconds
        long minutes = seconds / 60;
        long hours = minutes / 60;
        return hours + " §7Std.";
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

        Objective objective = board.registerNewObjective("lobby", Criteria.DUMMY, MessageHelper.createComponent("§6§lPixelGames§7§l.§e§leu"));
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);

        int score = 15;
        objective.getScore("§7§m                         ").setScore(score--);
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
        objective.getScore("§7§m                         §r").setScore(score--);

        // Add ping objective for player list display
        Objective pingObj = board.registerNewObjective(
                "ping",
                Criteria.DUMMY,
                MessageHelper.createComponent("Ping"),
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
        team.prefix(MessageHelper.createComponent(prefix));
        team.suffix(MessageHelper.createComponent(""));
        team.addEntry(entry);

        objective.getScore(entry).setScore(score);
        return team;
    }
}
