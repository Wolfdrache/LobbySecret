package com.wolfdrache.lobbysecret.General.commands;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

import com.wolfdrache.lobbysecret.General.items.NavItems;
import com.wolfdrache.lobbysecret.General.teamMenu.teamui.builder.BuilderToolsGui;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import com.wolfdrache.lobbysecret.General.teamMenu.teamui.*;

public class TeamToolCommand implements TabExecutor {
    private enum TeamOption {
        BUILDER ("team.builder", player -> { BuilderToolsGui.open(player); return null; }),
        DEV ("team.dev", player -> { DevToolsGui.open(player); return null; }),
        MOD ("team.mod", player -> { ModSupToolsGui.open(player); return null; }),
        SUP ("team.sup", player -> { ModSupToolsGui.open(player); return null; }),
        ADMIN ("team.admin", player -> { AdminToolsGui.open(player); return null; }),
        TEAM ("team.team", player -> { TeamMenuGui.open(player); return null; }),
        ITEM ("team.team", player -> { player.getInventory().addItem(NavItems.TEAM_MENU_ITEM.clone()); return null; });

        public final String permission;
        public final Function<Player, Void> action;
        TeamOption(String permission, Function<Player, Void> action) {
            this.permission = permission;
            this.action = action;
        }
    }
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }
        if (args.length == 0) {
            TeamMenuGui.open(player);
            return true;
        }
        String teamOption = args[0].toUpperCase();
        try {
            TeamOption option = TeamOption.valueOf(teamOption);
            if (player.hasPermission(option.permission)) {
                option.action.apply(player);
            } else {
                player.sendMessage("You do not have permission to use this option.");
            }
        } catch (IllegalArgumentException e) {
            player.sendMessage("Invalid team option.");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!(sender instanceof Player player)) {
            return List.of();
        }
        if (args.length == 1) {
            String partial = args[0].toUpperCase();
            return Stream.of(TeamOption.values())
                .filter(value -> player.hasPermission(value.permission))
                .map(Enum::name)
                .filter(name -> name.startsWith(partial))
                .toList();
        }
        return List.of();
    }
}
