package com.wolfdrache.lobbysecret.LobbySecrets.commands;

import java.util.List;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import com.wolfdrache.lobbysecret.LobbySecrets.ui.LobbySecretGui;

public class LobbySecretCommand implements TabExecutor {
    private final LobbySecretGui lobbySecretGui;

    public LobbySecretCommand(LobbySecretGui lobbySecretGui) {
        this.lobbySecretGui = lobbySecretGui;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player player) {
            lobbySecretGui.open(player, 0);
            return true;
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        return List.of();
    }
}
