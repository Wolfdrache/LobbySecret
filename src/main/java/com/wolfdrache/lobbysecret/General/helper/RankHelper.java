package com.wolfdrache.lobbysecret.General.helper;

import org.bukkit.entity.Player;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.model.user.User;

public class RankHelper {
    public static enum Rank {
        ADMIN ("§4"),
        MOD ("§2"),
        SUP ("§a"),
        DEV ("§9"),
        BUILDER ("§e");

        public final String rankColor;
        Rank(String rankColor) {
            this.rankColor = rankColor;
        }
    }

    private static LuckPerms luckPerms;

    public static void setLuckPerms(LuckPerms luckPerms) {
        RankHelper.luckPerms = luckPerms;
    }

    public static String getRankPrefix(Player player) {
        return luckPerms.getPlayerAdapter(Player.class).getUser(player)
                .getCachedData().getMetaData().getPrefix().replace("&", "§");
    }

    public static boolean hasRank(Player p, String rank) {
        User user = luckPerms.getPlayerAdapter(Player.class).getUser(p);
        return user.getInheritedGroups(luckPerms.getContextManager().getQueryOptions(p))
            .stream().anyMatch(group ->group.getName().equalsIgnoreCase(rank));
    }

    public static String getRankColor(Player p) {
        for (Rank r : Rank.values()) {
            if (hasRank(p, r.name())) {
                return r.rankColor;
            }
        }
        return "§7";
    }

    public static String getRank(Player player) {
        String playerGroup = luckPerms.getUserManager().getUser(player.getUniqueId()).getPrimaryGroup();
        String rankName = luckPerms.getGroupManager().getGroup(playerGroup).getDisplayName();
        return rankName != null ? rankName.replace("&", "§") : playerGroup;
    }
}
