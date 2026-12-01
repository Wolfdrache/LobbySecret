package com.wolfdrache.lobbysecret.General.gadgets.Pets;

import com.wolfdrache.helper.Helper;
import com.wolfdrache.lobbysecret.General.achievements.AchievementHelper;
import com.wolfdrache.lobbysecret.General.manager.CoinManager;
import com.wolfdrache.lobbysecret.General.manager.FileManager;
import com.wolfdrache.lobbysecret.General.manager.LobbyManager;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.*;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashMap;
import java.util.Map;

public class PetManager {
    private final NamespacedKey petKey = new NamespacedKey("lobbysecret", "pet");
    private final Map<Player, PlayerPets> playerPets = new HashMap<>();
    private final Map<Pets, Integer> petPrices = new HashMap<>();

    private final LobbyManager lobbyManager;
    private final PetFollowTimer petFollowTimer;
    private final FileManager fileManager;
    private final CoinManager coinManager;

    public PetManager(LobbyManager lobbyManager, PetFollowTimer petFollowTimer, FileManager fileManager, CoinManager coinManager) {
        this.lobbyManager = lobbyManager;
        this.petFollowTimer = petFollowTimer;
        this.fileManager = fileManager;
        this.coinManager = coinManager;
        for (Pets pet : Pets.values()) {
            petPrices.put(pet, fileManager.getPetPrice(pet));
        }
    }

    public void setPet(Player player, Pets pet) {
        if (lobbyManager.isOutOfLobby(player.getLocation())) {
            return;
        }
        PlayerPets playerPetData = playerPets.get(player);
        if (playerPetData.selectedPet == pet) {
            if (playerPetData.petEntity != null && !playerPetData.petEntity.isDead()) {
                removePet(player);
                return;
            }
        }
        removePet(player);
        playerPetData.selectedPet = pet;
        spawnSelectedPet(player);
        savePlayerPets(player, false);
    }

    public void loadPlayerPets(Player player) {
        PlayerPets playerPetData = fileManager.loadPlayerPets(player);
        playerPets.put(player, playerPetData);
    }

    public void savePlayerPets(Player player, boolean removeAfter) {
        PlayerPets playerPetData = playerPets.get(player);
        if (playerPetData != null) {
            fileManager.savePlayerPets(player, playerPetData);
            if (removeAfter) {
                removePet(player);
                playerPets.remove(player);
            }
        }
    }

    public void buyPet(Player player, Pets pet) {
        int price = petPrices.get(pet);
        if (coinManager.spendCoins(player, price)) {
            PlayerPets playerPetData = playerPets.get(player);
            playerPetData.boughtPets.add(pet);
            savePlayerPets(player, false);
            AchievementHelper.UpdateAchievementProgress(player, 0, AchievementHelper.AchievementType.PETS);
        }
    }

    public void removePet(Player player) {
        PlayerPets petData = playerPets.get(player);
        if (petData.petEntity != null && !petData.petEntity.isDead()) {
            petFollowTimer.stop(player);
            petData.petEntity.remove();
        }
        petData.selectedPet = null;
        savePlayerPets(player, false);
    }

    public void spawnSelectedPet(Player player) {
        if (lobbyManager.isOutOfLobby(player.getLocation())) {
            return;
        }
        PlayerPets petData = playerPets.get(player);
        if (petData == null) return;
        if (petData.selectedPet == null) return;
        if (petData.petEntity == null || petData.petEntity.isDead()) {
            Entity petEntity = player.getWorld().spawnEntity(player.getLocation(), petData.selectedPet.entityType);
            petEntity.setInvulnerable(true);
            petEntity.customName(Helper.createComponent(Helper.getPlayerRankName(player)));
            petEntity.getPersistentDataContainer().set(petKey, PersistentDataType.STRING, player.getUniqueId().toString());
            if (petEntity instanceof LivingEntity livingEntity) {
                livingEntity.setRemoveWhenFarAway(false);
                livingEntity.setCollidable(false);
            }
            if (petEntity instanceof Mob mob) {
                petFollowTimer.start(mob, player);
            }
            if (petEntity instanceof Zombie zombie) {
                zombie.setShouldBurnInDay(false);
            } else if (petEntity instanceof Skeleton skeleton) {
                skeleton.setShouldBurnInDay(false);
            } else if (petEntity instanceof Hoglin hoglin) {
                hoglin.setImmuneToZombification(true);
            } else if (petEntity instanceof Piglin piglin) {
                piglin.setImmuneToZombification(true);
            }
            petData.petEntity = petEntity;
        }
    }

    public boolean isPet(Entity entity) {
        return entity.getPersistentDataContainer().has(petKey, PersistentDataType.STRING);
    }

    public Entity getPetForPlayer(Player player) {
        if (playerPets.containsKey(player)) {
            return playerPets.get(player).petEntity;
        }
        return null;
    }

    public PlayerPets getPlayerPets(OfflinePlayer player) {
        if (player instanceof Player && playerPets.containsKey(player)) {
            return playerPets.get(player);
        }
        return fileManager.loadPlayerPets(player);
    }

    public int getPetPrice(Pets pet) {
        return petPrices.getOrDefault(pet, 1000);
    }

    public int getAmountBoughtPets(OfflinePlayer player) {
        if (player instanceof Player) {
            if (((Player) player).hasPermission("lobby.allpets")) {
                return getAmountBuyablePets();
            }
        }
        PlayerPets playerPets = getPlayerPets(player);
        int i = 0;
        if (playerPets != null) {
            for (Pets pet : playerPets.boughtPets) {
                if (pet != null) {
                    if (getPetPrice(pet) > 0) {
                        i++;
                    }
                }
            }
        }
        return i;
    }

    public int getAmountBuyablePets() {
        int i = 0;
        for (Pets pet : Pets.values()) {
            if (pet != null) {
                if (getPetPrice(pet) > 0) {
                    i++;
                }
            }
        }
        return i;
    }
}
