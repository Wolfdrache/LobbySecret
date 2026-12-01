package com.wolfdrache.lobbysecret.General.teamMenu;

import com.wolfdrache.helper.Helper;
import com.wolfdrache.lobbysecret.General.helper.MessageHelper;
import com.wolfdrache.lobbysecret.General.manager.FileManager;
import com.wolfdrache.lobbysecret.General.teamMenu.TeamMenuItems.JoinMessageVisibility;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class TeamMenuManager {
    public static class TeamMemberConfig {
        public JoinMessageVisibility admin;
        public JoinMessageVisibility mod;
        public JoinMessageVisibility sup;
        public JoinMessageVisibility dev;
        public JoinMessageVisibility builder;

        public TeamMemberConfig(JoinMessageVisibility admin, JoinMessageVisibility mod, JoinMessageVisibility sup, JoinMessageVisibility dev, JoinMessageVisibility builder) {
            this.admin = admin;
            this.mod = mod;
            this.sup = sup;
            this.dev = dev;
            this.builder = builder;
        }
    }

    private final FileManager fileManager;

    public TeamMenuManager(FileManager fileManager) {
        this.fileManager = fileManager;
    }

    public void sentTeamMemberOnlineStatusMessage(Player player, boolean joined) {
        List<Player> teamMembers = new ArrayList<>(Bukkit.getOnlinePlayers().stream()
                .filter(p -> p.hasPermission("team.team"))
                .toList());
        for (Player teamMember : teamMembers) {
            if (teamMember.equals(player)) continue;
            TeamMemberConfig config = getConfig(teamMember);
            assert config != null;
            boolean showMessage = false;
            if (player.hasPermission("team.admin")) {
                if (config.admin == JoinMessageVisibility.ON) showMessage = true;
            }
            else if (player.hasPermission("team.mod")) {
                if (config.mod == JoinMessageVisibility.ON) showMessage = true;
            }
            else if (player.hasPermission("team.sup")) {
                if (config.sup == JoinMessageVisibility.ON) showMessage = true;
            }
            else if (player.hasPermission("team.dev")) {
                if (config.dev == JoinMessageVisibility.ON) showMessage = true;
            }
            else if (player.hasPermission("team.builder")) {
                if (config.builder == JoinMessageVisibility.ON) showMessage = true;
            }
            if (!showMessage) continue;
            MessageHelper.sendMessage(teamMember, MessageHelper.Prefix.TEAM, Helper.getPlayerRankName(player) + "§7 ist nun " + (joined ? "§aonline" : "§coffline") + "§7.");
        }
    }

    public TeamMemberConfig getConfig(Player teamMember) {
        return fileManager.loadTeamMemberConfig(teamMember);
    }

    public void saveConfig(Player teamMember, TeamMemberConfig config) {
        fileManager.saveTeamMemberConfig(teamMember, config);
    }

    public void toggleJoinMessageVisibility(Player player, TeamMenuItems.RankKey rankKey) {
        TeamMemberConfig config = getConfig(player);
        if (config == null) return;
        switch (rankKey) {
            case Admin -> config.admin = (config.admin == JoinMessageVisibility.ON) ? JoinMessageVisibility.OFF : JoinMessageVisibility.ON;
            case Mod -> config.mod = (config.mod == JoinMessageVisibility.ON) ? JoinMessageVisibility.OFF : JoinMessageVisibility.ON;
            case Sup -> config.sup = (config.sup == JoinMessageVisibility.ON) ? JoinMessageVisibility.OFF : JoinMessageVisibility.ON;
            case Dev -> config.dev = (config.dev == JoinMessageVisibility.ON) ? JoinMessageVisibility.OFF : JoinMessageVisibility.ON;
            case Builder -> config.builder = (config.builder == JoinMessageVisibility.ON) ? JoinMessageVisibility.OFF : JoinMessageVisibility.ON;
        }
        saveConfig(player, config);
    }
}
