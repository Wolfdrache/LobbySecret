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
import com.wolfdrache.lobbysecret.General.items.NavItems;
import java.util.function.Function;
import com.wolfdrache.lobbysecret.General.ui.LobbyBossBar;

public class LobbyManager {
    private final FileManager fileManager;

    private final Set<Player> buildModePlayers = new HashSet<>();
    private final Map<Integer, ItemStack> teleporterItems = new HashMap<>();

    private final Map<Integer, Function<Player, ItemStack>> teamHotbar = Map.of(
        0, player -> NavItems.TELEPORTER_ITEM,
        1, player -> NavItems.MUSIC_ITEM,
        3, player -> NavItems.NICK_ITEM(player),
        4, player -> NavItems.TEAM_MENU_ITEM,
        5, player -> NavItems.GADGETS_ITEM,
        7, player -> NavItems.PROFILE_ITEM(player),
        8, player -> NavItems.LOBBY_SETTINGS_ITEM
    );
    private final Map<Integer, Function<Player, ItemStack>> defaultHotbar = Map.of(
        0, player -> NavItems.TELEPORTER_ITEM,
        1, player -> NavItems.DISCORD_ITEM,
        3, player -> NavItems.MUSIC_ITEM,
        5, player -> NavItems.GADGETS_ITEM,
        7, player -> NavItems.PROFILE_ITEM(player),
        8, player -> NavItems.LOBBY_SETTINGS_ITEM
    );
    private final Map<Integer, Function<Player, ItemStack>> vipHotbar = Map.of(
        0, player -> NavItems.TELEPORTER_ITEM,
        1, player -> NavItems.DISCORD_ITEM,
        3, player -> NavItems.NICK_ITEM(player),
        4, player -> NavItems.MUSIC_ITEM,
        5, player -> NavItems.GADGETS_ITEM,
        7, player -> NavItems.PROFILE_ITEM(player),
        8, player -> NavItems.LOBBY_SETTINGS_ITEM
    );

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
        if (player.hasPermission("team.team")) {
            for (Map.Entry<Integer, Function<Player, ItemStack>> entry : teamHotbar.entrySet()) {
                player.getInventory().setItem(entry.getKey(), entry.getValue().apply(player));
            }
        } else if (player.hasPermission("team.vip")) {
            for (Map.Entry<Integer, Function<Player, ItemStack>> entry : vipHotbar.entrySet()) {
                player.getInventory().setItem(entry.getKey(), entry.getValue().apply(player));
            }
        } else {
            for (Map.Entry<Integer, Function<Player, ItemStack>> entry : defaultHotbar.entrySet()) {
                player.getInventory().setItem(entry.getKey(), entry.getValue().apply(player));
            }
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
        player.setExp(1.0f);
    }

    public Map<Integer, ItemStack> getTeleporterItems() {
        return teleporterItems;
    }

    public void removeFromBuildMode(Player player) {
        if (buildModePlayers.contains(player)) {
            buildModePlayers.remove(player);
            MessageHelper.sendMessage(player, "§7Du bist nicht mehr im §cBaumodus§7."); 
            LobbyBossBar.hideBuildModeBossBar(player);
        }
    }
    
}
