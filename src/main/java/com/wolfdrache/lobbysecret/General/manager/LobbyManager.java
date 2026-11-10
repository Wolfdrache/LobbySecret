package com.wolfdrache.lobbysecret.General.manager;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.wolfdrache.lobbysecret.General.helper.MessageHelper;
import com.wolfdrache.lobbysecret.General.helper.RankHelper;
import com.wolfdrache.lobbysecret.General.items.NavItems;
import com.wolfdrache.lobbysecret.General.ui.LobbyBossBar;

public class LobbyManager {
    private final FileManager fileManager;

    private final Set<Player> buildModePlayers = new HashSet<>();
    private final Map<Integer, ItemStack> teleporterItems = new HashMap<>();

    public LobbyManager(FileManager fileManager) {
        this.fileManager = fileManager;
        teleporterItems.putAll(fileManager.getTeleporterItems());
    }

    public boolean isInLobby(Location location) {
        return location.getWorld().getName().equalsIgnoreCase("world");
    }

    public void toggleBuildMode(Player player) {
        if (!isInLobby(player.getLocation())) return;
        if (buildModePlayers.contains(player)) {
            buildModePlayers.remove(player);
            player.setGameMode(GameMode.ADVENTURE);
            giveLobbyItems(player);
            MessageHelper.sendMessage(player, "§7Du bist nicht mehr im §cBaumodus§7."); 
            LobbyBossBar.hideBuildModeBossBar(player);
        } else {
            buildModePlayers.add(player);
            player.setGameMode(GameMode.CREATIVE);
            player.getInventory().clear();
            MessageHelper.sendMessage(player, "§7Du bist nun im §aBaumodus§7."); 
            LobbyBossBar.showBuildModeBossBar(player);
        }
    }

    public boolean isInBuildMode(Player player) {
        return buildModePlayers.contains(player);
    }

    public void giveLobbyItems(Player player) {
        player.getInventory().clear();
        player.getInventory().setItem(0, NavItems.TELEPORTER_ITEM);
        player.getInventory().setItem(2, NavItems.DISCORD_ITEM);
        player.getInventory().setItem(4, NavItems.PROFILE_ITEM(player));
        if (RankHelper.hasRank(player, "team")) {
            player.getInventory().setItem(8, NavItems.TEAM_MENU_ITEM);
        }
    }

    public void teleportToLobby(Player player) {
        Location lobbyLocation = fileManager.getLobbySpawn();
        if (lobbyLocation != null) {
            player.teleport(lobbyLocation);
        }
        if (isInBuildMode(player)) {
            buildModePlayers.remove(player);
        }
        player.setGameMode(GameMode.ADVENTURE);
        giveLobbyItems(player);
        player.setLevel(0);
        player.setExp(1);
    }

    public Map<Integer, ItemStack> getTeleporterItems() {
        return teleporterItems;
    }
    
}
