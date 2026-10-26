package com.wolfdrache.lobbysecret.LobbySecrets.commands;

import java.util.List;

import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;

import com.wolfdrache.lobbysecret.General.manager.FileManager;
import com.wolfdrache.lobbysecret.LobbySecrets.helper.NpcHelper;

public class NpcReloadCommand implements TabExecutor {
    private final FileManager fileManager;

    public NpcReloadCommand(FileManager fileManager) {
        this.fileManager = fileManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        Location npcLocation = fileManager.getNpcLocation();
        NpcHelper.removeAllSummonedNpcs();
        NpcHelper.summonArmorStandNpc(npcLocation);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        // Implement tab completion logic here
        return List.of();
    }

}
