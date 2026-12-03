package com.wolfdrache.lobbysecret.General.listener;

import com.wolfdrache.lobbysecret.General.gadgets.helper.GadgetsGuiHelper;
import com.wolfdrache.lobbysecret.General.gadgets.helper.GadgetsGuiListener;
import com.wolfdrache.lobbysecret.LobbySecrets.helper.NpcHelper;
import org.bukkit.block.Block;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import com.wolfdrache.lobbysecret.General.helper.ItemHelper;
import com.wolfdrache.lobbysecret.General.helper.MessageHelper;
import com.wolfdrache.lobbysecret.General.items.NavItems;
import com.wolfdrache.lobbysecret.General.lobbyConfig.LobbyConfigGui;
import com.wolfdrache.lobbysecret.General.manager.FileManager;
import com.wolfdrache.lobbysecret.General.manager.LobbyManager;
import com.wolfdrache.lobbysecret.General.ui.TeleporterGui;
import com.wolfdrache.lobbysecret.General.teamMenu.teamui.TeamMenuGui;
import com.wolfdrache.lobbysecret.LobbySecrets.helper.LobbyInvHelper.LobbyInvType;
import com.wolfdrache.lobbysecret.LobbySecrets.listener.LobbyGuiListener;

public class InteractionListener implements Listener {
    private final LobbyManager lobbyManager;
    private final TeleporterGui teleporterGui;
    private final LobbyGuiListener lobbyGuiListener;
    private final LobbyConfigGui lobbyConfigGui;
    private final GadgetsGuiListener gadgetsGuiListener;
    private final FileManager fileManager;

    public InteractionListener(LobbyManager lobbyManager, TeleporterGui teleporterGui, LobbyGuiListener lobbyGuiListener, LobbyConfigGui lobbyConfigGui, GadgetsGuiListener gadgetsGuiListener, FileManager fileManager) {
        this.lobbyManager = lobbyManager;
        this.teleporterGui = teleporterGui;
        this.lobbyGuiListener = lobbyGuiListener;
        this.lobbyConfigGui = lobbyConfigGui;
        this.gadgetsGuiListener = gadgetsGuiListener;
        this.fileManager = fileManager;
    }

    @EventHandler 
    public void onItemInteract(PlayerInteractEvent event) {
        if (event.getAction() == Action.LEFT_CLICK_AIR || event.getAction() == Action.LEFT_CLICK_BLOCK) return;
        ItemStack item = event.getItem();
        if (item == null) return;
        Player player = event.getPlayer();
        if (item.isSimilar(NavItems.TEAM_MENU_ITEM)) {
            event.setCancelled(true);
            TeamMenuGui.open(player);
            return;
        }
        if (lobbyManager.isOutOfLobby(player.getLocation())) return;
        if (lobbyManager.isInBuildMode(player)) return;
        if (item.equals(NavItems.TELEPORTER_ITEM)) {
            teleporterGui.open(player);
        } else if (ItemHelper.isNavItem(item, NavItems.NavMode.PROFILE)) {
            lobbyGuiListener.openGui(LobbyInvType.PROFILE, player, 0);
        } else if (item.equals(NavItems.DISCORD_ITEM)) {
            String discordLink = fileManager.getDiscordLink();
            MessageHelper.sendDiscordLink(player, discordLink);
        } else if (item.equals(NavItems.LOBBY_SETTINGS_ITEM)) {
            lobbyConfigGui.open(player);
        } else if (item.equals(NavItems.GADGETS_ITEM)) {
            gadgetsGuiListener.openGui(player, 0, GadgetsGuiHelper.Gadgets.Pets);
        } else if (item.equals(NavItems.NICK_ITEM(player))) {
            MessageHelper.sendMessage(player, "§cNick noch nicht implementiert.");
        } else if (item.equals(NavItems.MUSIC_ITEM)) {
            MessageHelper.sendMessage(player, "§cMusik noch nicht implementiert.");
        }
    }

    @EventHandler 
    public void onEntityInteract(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        if (event.getRightClicked() instanceof ArmorStand armorStand) {
            if (armorStand.getScoreboardTags().contains(NpcHelper.npcTag)) {
                return;
            }
        }
        if (lobbyManager.isOutOfLobby(player.getLocation())) return;
        if (lobbyManager.isInBuildMode(player)) return;
        event.setCancelled(true);
    }

    @EventHandler 
    public void onAtEntityInteract(PlayerInteractAtEntityEvent event) {
        Player player = event.getPlayer();
        if (event.getRightClicked() instanceof ArmorStand armorStand) {
            if (armorStand.getScoreboardTags().contains(NpcHelper.npcTag)) {
                return;
            }
        }
        if (lobbyManager.isOutOfLobby(player.getLocation())) return;
        if (lobbyManager.isInBuildMode(player)) return;
        event.setCancelled(true);
    }

    @EventHandler 
    public void onArmorStandInteract(PlayerArmorStandManipulateEvent event) {
        Player player = event.getPlayer();
        ArmorStand armorStand = event.getRightClicked();
        if (armorStand.getScoreboardTags().contains(NpcHelper.npcTag)) return;
        if (lobbyManager.isOutOfLobby(player.getLocation())) return;
        if (lobbyManager.isInBuildMode(player)) return;
        event.setCancelled(true);
    }

    @EventHandler 
    public void onPlayerInteractBlock(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        Player player = event.getPlayer();
        if (lobbyManager.isOutOfLobby(player.getLocation())) return;
        if (lobbyManager.isInBuildMode(player)) return;
        Block block = event.getClickedBlock();
        if (block.getType().name().contains("BUTTON")) return;
        event.setCancelled(true);
    }
}
