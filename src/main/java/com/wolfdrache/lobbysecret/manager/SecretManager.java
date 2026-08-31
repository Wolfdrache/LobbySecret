package com.wolfdrache.lobbysecret.manager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.World;
import org.bukkit.entity.Player;

import com.wolfdrache.lobbysecret.models.LobbySecretData;
import com.wolfdrache.lobbysecret.models.PlayerSecret;

public class SecretManager {
    private final FileManager fileManager;
    private final CoinManager coinManager;

    public final World world;
    public final List<LobbySecretData> secrets = new ArrayList<>();
    public final Map<Player, PlayerSecret> playerSecrets = new HashMap<>();

    public SecretManager(FileManager fileManager, CoinManager coinManager) {
        this.fileManager = fileManager;
        this.coinManager = coinManager;
        this.world = fileManager.getSecretsWorld();

        this.secrets.addAll(fileManager.loadSecrets());
    }

    public void loadPlayerSecrets(Player player) {
        PlayerSecret playerSecret = fileManager.loadPlayerSecret(player, secrets);
        playerSecrets.put(player, playerSecret);
    }

    public void savePlayerSecrets(Player player) {
        PlayerSecret playerSecret = playerSecrets.get(player);
        if (playerSecret != null) {
            fileManager.savePlayerSecret(player, playerSecret);
        }
    }

    public void playerFoundSecret(Player player, LobbySecretData secret) {
        PlayerSecret playerSecret = playerSecrets.get(player);
        if (playerSecret != null && !playerSecret.foundSecrets().contains(secret)) {
            playerSecret.foundSecrets().add(secret);
            coinManager.rewardPlayer(player, secret);
        }
    }
}
