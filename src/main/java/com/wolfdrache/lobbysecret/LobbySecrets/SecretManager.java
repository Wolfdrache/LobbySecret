package com.wolfdrache.lobbysecret.LobbySecrets;

import java.util.*;

import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.block.sign.Side;
import org.bukkit.entity.Player;

import com.wolfdrache.helper.Helper;
import com.wolfdrache.lobbysecret.General.helper.MessageHelper;
import com.wolfdrache.lobbysecret.General.manager.CoinManager;
import com.wolfdrache.lobbysecret.General.manager.FileManager;
import com.wolfdrache.lobbysecret.LobbySecrets.models.LobbySecretData;
import com.wolfdrache.lobbysecret.LobbySecrets.models.PlayerSecret;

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

        loadAllSigns();
    }

    private void loadAllSigns() {
        for (LobbySecretData secret : secrets) {
            loadSign(secret);
        }
    }

    private void loadSign(LobbySecretData secret) {
        Block block = world.getBlockAt(secret.location());
        if (!(block.getState() instanceof Sign)) {
            world.getBlockAt(secret.location()).setType(Material.SPRUCE_SIGN);
        }
        Sign sign = (Sign) world.getBlockAt(secret.location()).getState();
        sign.getSide(Side.FRONT).line(0, Helper.createComponent("§f§k-§f----------§k-"));
        sign.getSide(Side.FRONT).line(1, Helper.createComponent("§bSecret §e#" + MessageHelper.formatNumber(secret.number())));
        sign.getSide(Side.FRONT).line(2, Helper.createComponent("§a" + secret.name()));
        sign.getSide(Side.FRONT).line(3, Helper.createComponent("§f§k-§f----------§k-"));
        sign.update();
    }

    public void loadPlayerSecrets(Player player) {
        PlayerSecret playerSecret = fileManager.loadPlayerSecret(player, secrets);
        playerSecrets.put(player, playerSecret);
    }

    public PlayerSecret getPlayerSecrets(OfflinePlayer player) {
        if (player instanceof Player && playerSecrets.containsKey(player)) {
            return playerSecrets.get(player);
        } else {
            return fileManager.loadPlayerSecret(player, secrets);
        }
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

    public int getNextSecretNumber() {
        return secrets.stream().mapToInt(LobbySecretData::number).max().orElse(0) + 1;
    }

    public void addNewSecret(LobbySecretData secret) {
        secret.location().setWorld(world);
        secrets.add(secret);
        secrets.sort(Comparator.comparingInt(LobbySecretData::number));
        loadSign(secret);
        fileManager.saveNewSecret(secret);
    }
}
