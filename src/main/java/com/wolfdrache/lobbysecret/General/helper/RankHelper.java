package com.wolfdrache.lobbysecret.General.helper;

import org.bukkit.entity.Player;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.model.user.User;

public class RankHelper {
    public static enum Rank {
        ADMIN, MOD, SUP, DEV, BUILDER
    }

    private static LuckPerms luckPerms;

    public static void setLuckPerms(LuckPerms luckPerms) {
        RankHelper.luckPerms = luckPerms;
    }

    public static boolean hasRank(Player p, String rank) {
        User user = luckPerms.getPlayerAdapter(Player.class).getUser(p);
        return user.getInheritedGroups(luckPerms.getContextManager().getQueryOptions(p))
            .stream().anyMatch(group ->group.getName().equalsIgnoreCase(rank));
    }
}
