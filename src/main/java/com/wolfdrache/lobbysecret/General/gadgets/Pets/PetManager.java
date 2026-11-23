package com.wolfdrache.lobbysecret.General.gadgets.Pets;

import com.wolfdrache.helper.Helper;
import com.wolfdrache.lobbysecret.General.manager.LobbyManager;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.*;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashMap;
import java.util.Map;

public class PetManager {
    private static class PetData {
        public Pets pet;
        public Entity petEntity;
        public PetData (Pets pet, Entity petEntity) {
            this.pet = pet;
            this.petEntity = petEntity;
        }
    }
    private final NamespacedKey petKey = new NamespacedKey("lobbysecret", "pet");
    private final Map<Player, PetData> playerPets = new HashMap<>();

    private final LobbyManager lobbyManager;
    private final PetFollowTimer petFollowTimer;

    public PetManager(LobbyManager lobbyManager, PetFollowTimer petFollowTimer) {
        this.lobbyManager = lobbyManager;
        this.petFollowTimer = petFollowTimer;
    }

    public void setPet(Player player, Pets pet) {
        if (lobbyManager.isOutOfLobby(player.getLocation())) {
            return;
        }
        if (playerPets.containsKey(player)) {
            if (playerPets.get(player).pet == pet) {
                if (playerPets.get(player).petEntity != null && !playerPets.get(player).petEntity.isDead()) {
                    playerPets.get(player).petEntity.remove();
                    return;
                }
            }
            removePet(player);
        }
        playerPets.put(player, new PetData(pet, null));
        spawnSelectedPet(player);
    }

    public void removePet(Player player) {
        if (playerPets.containsKey(player)) {
            PetData petData = playerPets.get(player);
            if (petData.petEntity != null && !petData.petEntity.isDead()) {
                if (petData.petEntity instanceof Mob mob) {
                    petFollowTimer.stop(mob);
                }
                petData.petEntity.remove();
            }
            playerPets.remove(player);
        }
    }

    public void spawnSelectedPet(Player player) {
        if (lobbyManager.isOutOfLobby(player.getLocation())) {
            return;
        }
        if (playerPets.containsKey(player)) {
            PetData petData = playerPets.get(player);
            if (petData.petEntity == null || petData.petEntity.isDead()) {
                Entity petEntity = player.getWorld().spawnEntity(player.getLocation(), petData.pet.entityType);
                petEntity.setInvulnerable(true);
                petEntity.customName(Helper.createComponent(Helper.getPlayerRankName(player)));
                petEntity.getPersistentDataContainer().set(petKey, PersistentDataType.STRING, player.getUniqueId().toString());
                if (petEntity instanceof LivingEntity livingEntity) {
                    livingEntity.setRemoveWhenFarAway(false);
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
    }

    public boolean isPet(Entity entity) {
        return entity.getPersistentDataContainer().has(petKey, PersistentDataType.STRING);
    }

    public Entity getPlayerPet(Player player) {
        if (playerPets.containsKey(player)) {
            return playerPets.get(player).petEntity;
        }
        return null;
    }
}
