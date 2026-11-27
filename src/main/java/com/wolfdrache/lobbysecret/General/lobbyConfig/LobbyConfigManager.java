package com.wolfdrache.lobbysecret.General.lobbyConfig;

import com.wolfdrache.serverapi.configuration.ConfigurationService;
import org.bukkit.entity.Player;

import com.wolfdrache.lobbysecret.General.lobbyConfig.LobbyConfigItems.LobbyConfigType;
import com.wolfdrache.lobbysecret.General.lobbyConfig.LobbyConfigItems.PlayerVisibility;
import com.wolfdrache.lobbysecret.General.lobbyConfig.LobbyConfigItems.ScoreBoardVisibility;
import com.wolfdrache.lobbysecret.General.manager.FileManager;

import java.util.HashMap;
import java.util.Map;

public class LobbyConfigManager {
    private final FileManager fileManager;
    private final ConfigurationService configurationService;

    private final Map<Player, PlayerLobbyConfig> playerConfigs = new HashMap<>();

    public LobbyConfigManager(FileManager fileManager, ConfigurationService configurationService) {
        this.fileManager = fileManager;
        this.configurationService = configurationService;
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
    
    public void rotatePlayerLobbyConfigType(Player player, LobbyConfigType type, boolean forward) {
        PlayerLobbyConfig config = getPlayerLobbyConfig(player);
        switch (type) {
            case PLAYER_VISIBILITY:
                config.playerVisibility = PlayerVisibility.values()[(config.playerVisibility.ordinal() + (forward ? 1 : PlayerVisibility.values().length - 1)) % PlayerVisibility.values().length];
                break;
            case SCOREBOARD_VISIBILITY:
                config.scoreBoardVisibility = ScoreBoardVisibility.values()[(config.scoreBoardVisibility.ordinal() + (forward ? 1 : ScoreBoardVisibility.values().length - 1)) % ScoreBoardVisibility.values().length];
                break;
        }
        fileManager.savePlayerLobbyConfig(player, config);
    }

    public void rotatePlayerApiConfigType(Player player, ConfigurationService.ConfigurationKey key, boolean forward) {
        configurationService.rotateStatus(player, key, forward);
    }
}
