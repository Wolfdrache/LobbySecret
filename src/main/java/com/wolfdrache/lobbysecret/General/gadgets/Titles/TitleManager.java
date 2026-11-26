package com.wolfdrache.lobbysecret.General.gadgets.Titles;

import com.wolfdrache.helper.Helper;
import com.wolfdrache.lobbysecret.General.achievements.AchievementHelper;
import com.wolfdrache.lobbysecret.General.manager.CoinManager;
import com.wolfdrache.lobbysecret.General.manager.FileManager;
import com.wolfdrache.lobbysecret.General.manager.LobbyManager;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TitleManager {
    private final NamespacedKey titleKey = new NamespacedKey("lobbysecret", "title");

    private final FileManager fileManager;
    private final TitleTimer titleTimer;
    private final CoinManager coinManager;
    private final LobbyManager lobbyManager;

    private final List<LobbyTitle> availableTitles;
    private final Map<Player, PlayerTitles> playerTitlesMap = new HashMap<>();

    public TitleManager(FileManager fileManager, TitleTimer titleTimer, CoinManager coinManager, LobbyManager lobbyManager) {
        this.fileManager = fileManager;
        this.titleTimer = titleTimer;
        this.coinManager = coinManager;
        this.lobbyManager = lobbyManager;
        this.availableTitles = fileManager.loadTitles();
    }

    public List<LobbyTitle> getAvailableTitles() {
        return availableTitles;
    }

    public PlayerTitles getPlayerTitles(OfflinePlayer player) {
        if (player instanceof Player && playerTitlesMap.containsKey(player)) {
            return playerTitlesMap.get(player);
        }
        return fileManager.loadPlayerTitles(player, availableTitles);
    }

    public void loadPlayerTitles(Player player) {
        PlayerTitles playerTitles = fileManager.loadPlayerTitles(player, availableTitles);
        playerTitlesMap.put(player, playerTitles);
    }

    public void savePlayerTitles(Player player, boolean removeAfter) {
        PlayerTitles playerTitles = playerTitlesMap.get(player);
        if (playerTitles != null) {
            fileManager.savePlayerTitles(player, playerTitles);
            if (removeAfter) {
                playerTitlesMap.remove(player);
                if (playerTitles.titleArmorStand != null) {
                    playerTitles.titleArmorStand.remove();
                }
            }
        }
    }

    public void deselectTitle(Player player) {
        PlayerTitles playerTitles = playerTitlesMap.get(player);
        if (playerTitles != null) {
            playerTitles.selectedTitle = null;
            if (playerTitles.titleArmorStand != null) {
                playerTitles.titleArmorStand.remove();
                playerTitles.titleArmorStand = null;
            }
        }
        savePlayerTitles(player, false);
    }

    public void selectTitle(Player player, LobbyTitle title) {
        PlayerTitles playerTitles = playerTitlesMap.get(player);
        playerTitles.selectedTitle = title;
        summonSelectedTitle(player);
        savePlayerTitles(player, false);
    }

    public void summonSelectedTitle(Player player) {
        if (lobbyManager.isOutOfLobby(player.getLocation())) return;
        PlayerTitles playerTitles = playerTitlesMap.get(player);
        if (playerTitles.selectedTitle != null) {
            if (playerTitles.titleArmorStand == null || playerTitles.titleArmorStand.isDead()) {
                ArmorStand armorStand = player.getWorld().spawn(player.getLocation().add(0, 2, 0), ArmorStand.class);
                armorStand.setVisible(false);
                armorStand.setGravity(false);
                armorStand.setInvulnerable(true);
                armorStand.setCustomNameVisible(true);
                armorStand.setMarker(true);
                armorStand.setSmall(true);
                armorStand.getPersistentDataContainer().set(titleKey, PersistentDataType.STRING, player.getUniqueId().toString());
                playerTitles.titleArmorStand = armorStand;

                titleTimer.start(player, armorStand);
            }
            playerTitles.titleArmorStand.customName(Helper.createComponent(playerTitles.selectedTitle.displayName));
        }
    }

    public void buyTitle(Player player, LobbyTitle title) {
        if (coinManager.spendCoins(player, title.price)) {
            PlayerTitles playerTitles = playerTitlesMap.get(player);
            playerTitles.boughtTitles.add(title);
            savePlayerTitles(player, false);
            AchievementHelper.UpdateAchievementProgress(player, 0, AchievementHelper.AchievementType.TITLES);
        }
    }

    public Entity getTitleEntity(Player player) {
        PlayerTitles playerTitles = playerTitlesMap.get(player);
        if (playerTitles != null) {
            return playerTitles.titleArmorStand;
        }
        return null;
    }

    public boolean isDisplayTitle(Entity entity) {
        return entity.getPersistentDataContainer().has(titleKey, PersistentDataType.STRING);
    }

    public Integer getAmountBoughtTitle(OfflinePlayer p) {
        if (p instanceof Player) {
            if (((Player) p).hasPermission("lobby.alltitles")) {
                return getAmountBuyableTitle();
            }
        }
        PlayerTitles playerTitles = getPlayerTitles(p);
        int i = 0;
        if (playerTitles != null) {
            for (LobbyTitle title : playerTitles.boughtTitles) {
                if (title != null) {
                    if (title.price > 0) {
                        i++;
                    }
                }
            }
        }
        return i;
    }

    public Integer getAmountBuyableTitle() {
        int i = 0;
        for (LobbyTitle title : availableTitles) {
            if (title != null) {
                if (title.price > 0) {
                    i++;
                }
            }
        }
        return i;
    }
}
