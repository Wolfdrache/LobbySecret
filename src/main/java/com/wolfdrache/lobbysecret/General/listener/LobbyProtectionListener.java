package com.wolfdrache.lobbysecret.General.listener;

import com.wolfdrache.lobbysecret.General.gadgets.Pets.PetManager;
import com.wolfdrache.lobbysecret.General.gadgets.Titles.TitleManager;
import com.wolfdrache.lobbysecret.General.teamMenu.TeamMenuManager;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Statistic;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.*;

import com.wolfdrache.lobbysecret.General.manager.LobbyManager;
import com.wolfdrache.lobbysecret.General.ui.LobbyBossBar;
import com.wolfdrache.lobbysecret.General.ui.LobbyScoreBoard;
import com.wolfdrache.lobbysecret.LobbySecret;
import com.wolfdrache.lobbysecret.General.lobbyConfig.LobbyConfigManager;
import com.wolfdrache.lobbysecret.General.manager.FileManager;

public class LobbyProtectionListener implements Listener {
    private final LobbyManager lobbyManager;
    private final FileManager fileManager;
    private final LobbyScoreBoard lobbyScoreBoard;
    private final LobbyConfigManager lobbyConfigManager;
    private final PetManager petManager;
    private final TitleManager titleManager;
    private final TeamMenuManager teamMenuManager;

    public LobbyProtectionListener(LobbyManager lobbyManager, FileManager fileManager, LobbyScoreBoard lobbyScoreBoard, LobbyConfigManager lobbyConfigManager, PetManager petManager, TitleManager titleManager, TeamMenuManager teamMenuManager) {
        this.lobbyManager = lobbyManager;
        this.fileManager = fileManager;
        this.lobbyScoreBoard = lobbyScoreBoard;
        this.lobbyConfigManager = lobbyConfigManager;
        this.petManager = petManager;
        this.titleManager = titleManager;
        this.teamMenuManager = teamMenuManager;
    }

    @EventHandler 
    public void onLobbyDamage(EntityDamageEvent event) {
        Location loc = event.getEntity().getLocation();
        if (lobbyManager.isOutOfLobby(loc)) return;
        if (event instanceof EntityDamageByEntityEvent byEntityEvent) {
            if (byEntityEvent.getDamager() instanceof Player damager) {
                if (lobbyManager.isInBuildMode(damager)) return;
            }
        }
        event.setCancelled(true);
    }

    @EventHandler 
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        if (lobbyManager.isOutOfLobby(player.getLocation())) return;
        if (lobbyManager.isInBuildMode(player)) return;
        event.setCancelled(true);
    }

    @EventHandler 
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (lobbyManager.isOutOfLobby(player.getLocation())) return;
        if (lobbyManager.isInBuildMode(player)) return;
        event.setCancelled(true);
    }

    @EventHandler 
    public void onPlayerJoin(PlayerJoinEvent event) {
        event.joinMessage(null);
        Player player = event.getPlayer();
        lobbyManager.teleportToLobby(player);
        LobbyBossBar.showCurrentBossBar(player);
        player.setMaximumAir(300);
        player.setRemainingAir(player.getMaximumAir());
        int playTime = fileManager.getPlayTime(player);
        player.setStatistic(Statistic.PLAY_ONE_MINUTE, playTime);
        lobbyConfigManager.loadPlayerLobbyConfig(player);
        petManager.loadPlayerPets(player);
        petManager.spawnSelectedPet(player);
        titleManager.loadPlayerTitles(player);
        titleManager.summonSelectedTitle(player);
        if (player.hasPermission("team.team")) {
            teamMenuManager.sentTeamMemberOnlineStatusMessage(player, true);
        }
    }

    @EventHandler 
    public void onPlayerQuit(PlayerQuitEvent event) {
        event.quitMessage(null);
        Player player = event.getPlayer();
        lobbyScoreBoard.removeScoreBoard(player);
        if (lobbyManager.isInBuildMode(player)) {
            lobbyManager.toggleBuildMode(player);
        }
        LobbyBossBar.hideCurrentBossBar(player);
        fileManager.savePlayTime(player);
        lobbyConfigManager.savePlayerLobbyConfig(player, true);
        petManager.savePlayerPets(player, true);
        titleManager.savePlayerTitles(player, true);
        titleManager.deselectTitle(player);
        if (player.hasPermission("team.team")) {
            teamMenuManager.sentTeamMemberOnlineStatusMessage(player, false);
        }
    }

    @EventHandler 
    public void onFoodLevelChange(FoodLevelChangeEvent event) {
        if (event.getEntity() instanceof Player player) {
            if (lobbyManager.isOutOfLobby(player.getLocation())) return;
            event.setCancelled(true);
            player.setFoodLevel(20);
            player.setSaturation(20);
        }
    }

    @EventHandler 
    public void onAirLevelChange(EntityAirChangeEvent event) {
        Entity entity = event.getEntity();
        if (lobbyManager.isOutOfLobby(event.getEntity().getLocation())) return;

        if (entity instanceof Player player) {
            if (event.getAmount() < player.getRemainingAir()) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onEntityExplosion(EntityExplodeEvent event) {
        if (lobbyManager.isOutOfLobby(event.getLocation())) return;
        event.blockList().clear();
    }

    @EventHandler 
    public void onBlockExplode(BlockExplodeEvent event) {
        if (lobbyManager.isOutOfLobby(event.getBlock().getLocation())) return;
        event.blockList().clear();
    }

    @EventHandler 
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        if (lobbyManager.isOutOfLobby(player.getLocation())) return;
        Location lobbySpawn = fileManager.getLobbySpawn();
        if (lobbySpawn != null) {
            event.setRespawnLocation(lobbySpawn);
        }
        lobbyManager.giveLobbyItems(player);
    }

    @EventHandler 
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getWhoClicked() instanceof Player player) {
            if (lobbyManager.isOutOfLobby(player.getLocation())) return;
            if (lobbyManager.isInBuildMode(player)) return;
            event.setCancelled(true);
        }
    }

    @EventHandler 
    public void onItemDrop(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        if (lobbyManager.isOutOfLobby(player.getLocation())) return;
        if (lobbyManager.isInBuildMode(player)) return;
        event.setCancelled(true);
    }

    @EventHandler
    public void onPlayerPickupItem(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (lobbyManager.isOutOfLobby(player.getLocation())) return;
        if (lobbyManager.isInBuildMode(player)) return;
        event.setCancelled(true);
    }

    @EventHandler 
    public void onEntityTarget(EntityTargetEvent event) {
        if (lobbyManager.isOutOfLobby(event.getEntity().getLocation())) return;
        event.setCancelled(true);
    }

    @EventHandler 
    public void onPlayerWorldChangeLobby(PlayerChangedWorldEvent event) {
        Player player = event.getPlayer();
        for (Player otherPlayer : player.getWorld().getPlayers()) {
            if (otherPlayer == player) continue;
            player.showPlayer(LobbySecret.getInstance(), otherPlayer);
            otherPlayer.showPlayer(LobbySecret.getInstance(), player);
        }
        if (lobbyManager.isOutOfLobby(player.getLocation())) {
            LobbyBossBar.hideCurrentBossBar(player);
            lobbyScoreBoard.removeScoreBoard(player);
            if (lobbyManager.isInBuildMode(player)) {
                lobbyManager.removeFromBuildMode(player);
            }
            return;
        }
        player.setGameMode(GameMode.ADVENTURE);
        lobbyManager.giveLobbyItems(player);
        player.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
        player.setLevel(0);
        player.setExp(1.0f);
        LobbyBossBar.showCurrentBossBar(player);
        petManager.spawnSelectedPet(player);
        titleManager.summonSelectedTitle(player);
    }

    @EventHandler (priority = EventPriority.HIGHEST)
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        Player sender = event.getPlayer();

        event.getRecipients().removeIf(recipient ->
            !recipient.getWorld().equals(sender.getWorld())
        );
    }

    @EventHandler
    public void onMobSpawn(CreatureSpawnEvent event) {
        if (event.getSpawnReason() == CreatureSpawnEvent.SpawnReason.CUSTOM) return;
        if (event.getEntityType() == EntityType.ARMOR_STAND) return;
        event.setCancelled(true);
    }

    @EventHandler
    public void handSwap (PlayerSwapHandItemsEvent event) {
        Player player = event.getPlayer();
        if (lobbyManager.isOutOfLobby(player.getLocation())) return;
        if (lobbyManager.isInBuildMode(player)) return;
        event.setCancelled(true);
    }
}
