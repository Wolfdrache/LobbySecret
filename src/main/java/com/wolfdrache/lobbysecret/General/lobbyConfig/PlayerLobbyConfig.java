package com.wolfdrache.lobbysecret.General.lobbyConfig;

import com.wolfdrache.lobbysecret.General.lobbyConfig.LobbyConfigItems.PlayerVisibility;
import com.wolfdrache.lobbysecret.General.lobbyConfig.LobbyConfigItems.ScoreBoardVisibility;

public class PlayerLobbyConfig {
    public PlayerVisibility playerVisibility;
    public ScoreBoardVisibility scoreBoardVisibility;

    public PlayerLobbyConfig(PlayerVisibility playerVisibility, ScoreBoardVisibility scoreBoardVisibility) {
        this.playerVisibility = playerVisibility;
        this.scoreBoardVisibility = scoreBoardVisibility;
    }
}
