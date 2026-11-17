package com.wolfdrache.lobbysecret.General.lobbyConfig;

import org.bukkit.entity.Player;

import com.wolfdrache.lobbysecret.General.lobbyConfig.LobbyConfigItems.LobbyConfigType;
import com.wolfdrache.lobbysecret.General.lobbyConfig.LobbyConfigItems.PlayerVisibility;
import com.wolfdrache.lobbysecret.General.lobbyConfig.LobbyConfigItems.ScoreBoardVisibility;
import com.wolfdrache.lobbysecret.General.manager.FileManager;

import java.util.HashMap;
import java.util.Map;

public class LobbyConfigManager {
    private final FileManager fileManager;

    private final Map<Player, PlayerLobbyConfig> playerConfigs = new HashMap<>();

    public LobbyConfigManager(FileManager fileManager) {
        this.fileManager = fileManager;
    }

    public PlayerLobbyConfig getPlayerLobbyConfig(Player player) {
        PlayerLobbyConfig config = playerConfigs.get(player);
        if (config == null) {
            loadPlayerLobbyConfig(player);
            config = playerConfigs.get(player);
        }
        return config;
    }

    public void loadPlayerLobbyConfig(Player player) {
        PlayerLobbyConfig config = fileManager.loadPlayerLobbyConfig(player);
        playerConfigs.put(player, config);
    }

    public void savePlayerLobbyConfig(Player player, boolean removeAfter) {
        PlayerLobbyConfig config = getPlayerLobbyConfig(player);
        fileManager.savePlayerLobbyConfig(player, config);
        if (removeAfter) {
            playerConfigs.remove(player);
        }
    }
    
    public void rotatePlayerLobbyConfigType(Player player, LobbyConfigType type) {
        PlayerLobbyConfig config = getPlayerLobbyConfig(player);
        switch (type) {
            case PLAYER_VISIBILITY:
                config.playerVisibility = PlayerVisibility.values()[(config.playerVisibility.ordinal() + 1) % PlayerVisibility.values().length];
                break;
            case SCOREBOARD_VISIBILITY:
                config.scoreBoardVisibility = ScoreBoardVisibility.values()[(config.scoreBoardVisibility.ordinal() + 1) % ScoreBoardVisibility.values().length];
                break;
        }
        fileManager.savePlayerLobbyConfig(player, config);
    }
}
