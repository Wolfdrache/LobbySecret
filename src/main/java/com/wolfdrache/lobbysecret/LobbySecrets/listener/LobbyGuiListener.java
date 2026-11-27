package com.wolfdrache.lobbysecret.LobbySecrets.listener;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.wolfdrache.lobbysecret.General.achievements.AchievementHelper;
import com.wolfdrache.lobbysecret.LobbySecret;
import com.wolfdrache.lobbysecret.General.helper.ItemHelper;
import com.wolfdrache.lobbysecret.General.items.NavItems;
import com.wolfdrache.lobbysecret.General.manager.CoinManager;
import com.wolfdrache.serverapi.gamemodes.roundManagement.RoundService;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import com.wolfdrache.friends.FriendData;
import com.wolfdrache.friends.FriendsService;
import com.wolfdrache.friends.FriendsUpdateEvent;
import com.wolfdrache.lobbysecret.LobbySecrets.ProfileItems;
import com.wolfdrache.lobbysecret.LobbySecrets.SecretManager;
import com.wolfdrache.lobbysecret.LobbySecrets.helper.LobbyInvHelper;
import com.wolfdrache.lobbysecret.LobbySecrets.helper.LobbyInvHelper.LobbyInvType;
import com.wolfdrache.lobbysecret.LobbySecrets.ui.AchievementsGui;
import com.wolfdrache.lobbysecret.LobbySecrets.ui.ConfigurationGui;
import com.wolfdrache.lobbysecret.LobbySecrets.ui.FriendsGui;
import com.wolfdrache.lobbysecret.LobbySecrets.ui.LobbySecretGui;
import com.wolfdrache.lobbysecret.LobbySecrets.ui.PartyGui;
import com.wolfdrache.lobbysecret.LobbySecrets.ui.ProfileGui;
import com.wolfdrache.party.api.PartyService;
import com.wolfdrache.party.api.PartyUpdateEvent;
import com.wolfdrache.serverapi.achievements.AchievementCategory;
import com.wolfdrache.serverapi.achievements.AchievementService;
import com.wolfdrache.serverapi.configuration.ConfigurationService;
import com.wolfdrache.serverapi.gamemodes.GameService;

public class LobbyGuiListener implements Listener {
    private interface Data {
        Inventory getInventory();
    }
    private static class GuiData implements Data {
        public int page;
        private final Inventory inventory;
        public LobbyInvHelper.LobbyInvType type;

        @Override
        public Inventory getInventory() {
            return inventory;
        }
        public GuiData(int page, Inventory inventory, LobbyInvHelper.LobbyInvType type) {
            this.page = page;
            this.inventory = inventory;
            this.type = type;
        }
    }
    private static class FriendsMenuData implements Data {
        public FriendData friend;
        private final Inventory inventory;
        public boolean isFriend;

        public FriendsMenuData(FriendData friend, Inventory inventory, boolean isFriend) {
            this.friend = friend;
            this.inventory = inventory;
            this.isFriend = isFriend;
        }
        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }
    private static class PartyMenuData implements Data {
        public OfflinePlayer partyMember;
        private final Inventory inventory;

        public PartyMenuData(OfflinePlayer partyMember, Inventory inventory) {
            this.partyMember = partyMember;
            this.inventory = inventory;
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }
    private static class AchievementsMenuData implements Data {
        public AchievementCategory category;
        private final Inventory inventory;
        public int page;

        public AchievementsMenuData(AchievementCategory category, Inventory inventory, int page) {
            this.category = category;
            this.inventory = inventory;
            this.page = page;
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }

    private final List<FriendsUpdateEvent.FriendsUpdateType> friendsPageUpdateTypes = List.of(
        FriendsUpdateEvent.FriendsUpdateType.FRIEND_OFFLINE, FriendsUpdateEvent.FriendsUpdateType.FRIEND_ONLINE, FriendsUpdateEvent.FriendsUpdateType.REQUEST_ACCEPTED, FriendsUpdateEvent.FriendsUpdateType.FRIEND_REMOVED);
    private final List<FriendsUpdateEvent.FriendsUpdateType> friendRequestsPageUpdateTypes = List.of(
        FriendsUpdateEvent.FriendsUpdateType.REQUEST_SENT, FriendsUpdateEvent.FriendsUpdateType.REQUEST_CANCELLED);
    private final List<FriendsUpdateEvent.FriendsUpdateType> friendMenuUpdateTypes = List.of(
        FriendsUpdateEvent.FriendsUpdateType.FRIEND_OFFLINE, FriendsUpdateEvent.FriendsUpdateType.FRIEND_ONLINE, FriendsUpdateEvent.FriendsUpdateType.FRIEND_REMOVED, FriendsUpdateEvent.FriendsUpdateType.REQUEST_CANCELLED);
    private final List<PartyUpdateEvent.PartyUpdateType> partyPageUpdateTypes = List.of(
        PartyUpdateEvent.PartyUpdateType.INVITE_ACCEPTED, PartyUpdateEvent.PartyUpdateType.PARTY_LEFT, PartyUpdateEvent.PartyUpdateType.PARTY_DISBANDED);

    private final FriendsService friendsService;
    private final PartyService partyService;

    private final LobbySecretGui lobbySecretGui;
    private final FriendsGui friendsGui;
    private final PartyGui partyGui;
    private final ProfileGui profileGui;
    private final ConfigurationGui configurationGui;
    private final AchievementsGui achievementsGui;

    private final Map<Player, Data> playerDataMap = new HashMap<>();

    public LobbyGuiListener(SecretManager secretManager, FriendsService friendsService, PartyService partyService, GameService gameService, ConfigurationService configurationService, AchievementService achievementService) {
        this.friendsService = friendsService;
        this.partyService = partyService;

        this.lobbySecretGui = new LobbySecretGui(secretManager);
        this.friendsGui = new FriendsGui(friendsService);
        this.partyGui = new PartyGui(partyService);
        this.profileGui = new ProfileGui(gameService);
        this.configurationGui = new ConfigurationGui(configurationService);
        this.achievementsGui = new AchievementsGui(achievementService);
    }
    
    public void openGui(LobbyInvHelper.LobbyInvType type, Player player, int page) {
        Inventory inventory = switch (type) {
            case SECRET -> lobbySecretGui.open(player, page);
            case FRIENDS -> friendsGui.open(player, page);
            case PARTY -> partyGui.open(player, page);
            case FRIEND_REQUESTS -> friendsGui.openFriendRequests(player, page);
            case PROFILE -> profileGui.open(player, page);
            case CONFIGURATION -> configurationGui.open(player);
            case ACHIEVEMENTS -> achievementsGui.open(player, page);
        };
        playerDataMap.put(player, new GuiData(page, inventory, type));
    }

    @EventHandler 
    public void onInventoryClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        if (!playerDataMap.containsKey(player)) return;
        Data data = playerDataMap.get(player);
        
        Inventory topInventory = event.getView().getTopInventory();
        if (!topInventory.equals(data.getInventory())) return;

        event.setCancelled(true);
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null) return;
        if (clickedItem.equals(NavItems.PREVIOUS_ARROW)) {
            if (data instanceof GuiData guiData) {
                openGui(guiData.type, player, guiData.page - 1);
            }
        } else if (clickedItem.equals(NavItems.NEXT_ARROW)) {
            if (data instanceof GuiData guiData) {
                openGui(guiData.type, player, guiData.page + 1);
            }
        } else if (clickedItem.equals(ProfileItems.SECRET_ITEM)) {
            openGui(LobbyInvHelper.LobbyInvType.SECRET, player, 0);
        } else if (clickedItem.equals(ProfileItems.FRIENDS_ITEM)) {
            openGui(LobbyInvHelper.LobbyInvType.FRIENDS, player, 0);
        } else if (clickedItem.equals(ProfileItems.PARTY_ITEM)) {
            openGui(LobbyInvHelper.LobbyInvType.PARTY, player, 0);
        } else if (clickedItem.equals(ProfileItems.Friend_REQUEST_ITEM)) {
            openGui(LobbyInvHelper.LobbyInvType.FRIEND_REQUESTS, player, 0);
        } else if (clickedItem.equals(ProfileItems.PROFILE_ITEM(player))) {
            openGui(LobbyInvHelper.LobbyInvType.PROFILE, player, 0);
        } else if (clickedItem.equals(ProfileItems.CONFIGURATION_ITEM)) {
            openGui(LobbyInvHelper.LobbyInvType.CONFIGURATION, player, 0);
        } else if (ItemHelper.isConfigurationItem(clickedItem)) {
            configurationGui.handleConfigurationClick(player, clickedItem, event.isLeftClick());
            openGui(LobbyInvHelper.LobbyInvType.CONFIGURATION, player, 0);
        } else if (clickedItem.equals(ProfileItems.ACHIEVEMENTS_ITEM)) {
            openGui(LobbyInvHelper.LobbyInvType.ACHIEVEMENTS, player, 0);
        }
    }
    
    @EventHandler 
    public void onInventoryClose(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        if (!playerDataMap.containsKey(player)) return;
        if (event.getView().getTopInventory().equals(playerDataMap.get(player).getInventory())) {
            playerDataMap.remove(player);
        }
    }

    @EventHandler 
    public void onAchievementCategoryClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        if (!playerDataMap.containsKey(player)) return;
        Data data = playerDataMap.get(player);
        if (!(data instanceof GuiData guiData)) return;
        if (!event.getView().getTopInventory().equals(guiData.inventory)) return;
        if (guiData.type != LobbyInvHelper.LobbyInvType.ACHIEVEMENTS) return;
        event.setCancelled(true);
        int slot = event.getSlot();
        if (!event.getInventory().equals(guiData.inventory)) return;

        Map<Integer, AchievementCategory> categoryPage = achievementsGui.playerCategoryMap.get(player);
        if (categoryPage == null) return;
        AchievementCategory category = categoryPage.get(slot);
        if (category == null) return;
        Inventory inventory = achievementsGui.openCategoryMenu(player, category, 0);
        playerDataMap.put(player, new AchievementsMenuData(category, inventory, 0));
        achievementsGui.playerCategoryMap.remove(player);
    }
    @EventHandler 
    public void onAchievementsMenuClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        if (!playerDataMap.containsKey(player)) return;
        Data data = playerDataMap.get(player);
        if (!(data instanceof AchievementsMenuData achievementsMenuData)) return;
        if (!event.getView().getTopInventory().equals(achievementsMenuData.getInventory())) return;
        event.setCancelled(true);
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null) return;
        if (clickedItem.equals(NavItems.PREVIOUS_ARROW)) {
            int currentPage = achievementsMenuData.page;
            if (currentPage > 0) {
                Inventory inventory = achievementsGui.openCategoryMenu(player, achievementsMenuData.category, currentPage - 1);
                playerDataMap.put(player, new AchievementsMenuData(achievementsMenuData.category, inventory, currentPage - 1));
            }
        } else if (clickedItem.equals(NavItems.NEXT_ARROW)) {
            int currentPage = achievementsMenuData.page;
            Inventory inventory = achievementsGui.openCategoryMenu(player, achievementsMenuData.category, currentPage + 1);
            playerDataMap.put(player, new AchievementsMenuData(achievementsMenuData.category, inventory, currentPage + 1));
        }
    }

    @EventHandler 
    public void onFriendClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        if (!playerDataMap.containsKey(player)) return;
        Data data = playerDataMap.get(player);
        if (!(data instanceof GuiData guiData)) return;
        if (!event.getView().getTopInventory().equals(guiData.inventory)) return;
        if (guiData.type != LobbyInvHelper.LobbyInvType.FRIENDS && guiData.type != LobbyInvHelper.LobbyInvType.FRIEND_REQUESTS) return;
        event.setCancelled(true);
        int slot = event.getSlot();
        if (!event.getInventory().equals(guiData.inventory)) return;

        Map<Integer, FriendData> friendsPage = friendsGui.friendsPages.get(player);
        if (friendsPage == null) return;
        FriendData friend = friendsPage.get(slot);
        if (friend == null) return;
        boolean canInvite = friend.friend.isOnline() && (partyService.isInParty(player) == partyService.isPartyLeader(player)) && !partyService.areSameParty(player, friend.friend.getPlayer());
        Inventory inventory = friendsGui.openFriendsMenu(player, friend, canInvite, guiData.type == LobbyInvHelper.LobbyInvType.FRIENDS);
        playerDataMap.put(player, new FriendsMenuData(friend, inventory, guiData.type == LobbyInvHelper.LobbyInvType.FRIENDS));
        friendsGui.friendsPages.remove(player);
    }

    @EventHandler 
    public void onFriendsMenuClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        if (!playerDataMap.containsKey(player)) return;
        Data data = playerDataMap.get(player);
        if (!(data instanceof FriendsMenuData friendsMenuData)) return;
        if (!event.getView().getTopInventory().equals(friendsMenuData.inventory)) return;
        event.setCancelled(true);
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null) return;
        if (clickedItem.equals(ProfileItems.REMOVE_FRIEND_ITEM)) {
            FriendData friend = friendsMenuData.friend;
            friendsService.removeFriend(player, friend.friend);
            openGui(LobbyInvType.FRIENDS, player, 0);
        } else if (clickedItem.equals(ProfileItems.PARTY_INVITE_ITEM)) {
            FriendData friend = friendsMenuData.friend;
            Player onlineFriend = friend.friend.getPlayer();
            if (onlineFriend != null) {
                partyService.invitePlayer(player, onlineFriend);
            }
            player.closeInventory();
            playerDataMap.remove(player);
        } else if (clickedItem.equals(ProfileItems.DENY_FRIEND_REQUEST_ITEM)) {
            FriendData friend = friendsMenuData.friend;
            friendsService.replyFriendRequest(player, friend.friend, false);
            openGui(LobbyInvType.FRIEND_REQUESTS, player, 0);
        } else if (clickedItem.equals(ProfileItems.ACCEPT_FRIEND_REQUEST_ITEM)) {
            FriendData friend = friendsMenuData.friend;
            friendsService.replyFriendRequest(player, friend.friend, true);
            openGui(LobbyInvType.FRIEND_REQUESTS, player, 0);
        }
    }

    @EventHandler 
    public void onPartyClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        if (!playerDataMap.containsKey(player)) return;
        Data data = playerDataMap.get(player);
        if (!(data instanceof GuiData guiData)) return;
        if (!event.getView().getTopInventory().equals(guiData.inventory)) return;
        if (guiData.type != LobbyInvHelper.LobbyInvType.PARTY) return;
        event.setCancelled(true);
        if (!partyService.isInParty(player)) return;
        if (!partyService.isPartyLeader(player)) return;
        int slot = event.getSlot();
        if (!event.getInventory().equals(guiData.inventory)) return;
        Map<Integer, Player> partyPage = partyGui.partyPages.get(player);
        if (partyPage == null) return;
        Player partyMember = partyPage.get(slot);
        if (partyMember == null) return;
        Inventory inventory = partyGui.openPartyMemberMenu(player, partyMember);
        playerDataMap.put(player, new PartyMenuData(partyMember, inventory));
        partyGui.partyPages.remove(player);
    }

    @EventHandler 
    public void onPartyMemberClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        if (!playerDataMap.containsKey(player)) return;
        Data data = playerDataMap.get(player);
        if (!(data instanceof PartyMenuData friendsMenuData)) return;
        if (!event.getView().getTopInventory().equals(friendsMenuData.getInventory())) return;
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null) return;
        if (clickedItem.equals(ProfileItems.KICK_PARTY_MEMBER_ITEM)) {
            Player partyMember = (Player) friendsMenuData.partyMember;
            partyService.kickPlayer(player, partyMember);
            openGui(LobbyInvType.PARTY, player, 0);
        }
    }

    @EventHandler 
    public void onFriendsUpdate(FriendsUpdateEvent event) {
        Player player = event.getPlayer();
        if (event.getUpdateType() == FriendsUpdateEvent.FriendsUpdateType.FRIEND_REMOVED || event.getUpdateType() == FriendsUpdateEvent.FriendsUpdateType.REQUEST_ACCEPTED) {
            AchievementHelper.UpdateAchievementProgress(player, 0, AchievementHelper.AchievementType.FRIEND);
            AchievementHelper.UpdateAchievementProgress(event.getTarget(), 0, AchievementHelper.AchievementType.FRIEND);
        }
        Data data = playerDataMap.get(player);
        if (data == null) return;
        if (data instanceof GuiData guiData) {
            if (guiData.type == LobbyInvHelper.LobbyInvType.FRIENDS) {
                if (friendsPageUpdateTypes.contains(event.getUpdateType())) {
                    Bukkit.getScheduler().runTaskLater(LobbySecret.getInstance(), () -> openGui(LobbyInvType.FRIENDS, player, guiData.page), 1L);
                }
            } else if (guiData.type == LobbyInvHelper.LobbyInvType.FRIEND_REQUESTS) {
                if (friendRequestsPageUpdateTypes.contains(event.getUpdateType())) {
                    Bukkit.getScheduler().runTaskLater(LobbySecret.getInstance(), () -> openGui(LobbyInvType.FRIEND_REQUESTS, player, guiData.page), 1L);
                }
            }
        } else if (data instanceof FriendsMenuData friendsMenuData) {
            if (friendsMenuData.friend.friend.equals(event.getTarget())) {
                if (friendMenuUpdateTypes.contains(event.getUpdateType())) {
                    if (friendsMenuData.isFriend) {
                        if (event.getUpdateType() == FriendsUpdateEvent.FriendsUpdateType.FRIEND_ONLINE ||
                            event.getUpdateType() == FriendsUpdateEvent.FriendsUpdateType.FRIEND_OFFLINE) {
                                FriendData friend = friendsMenuData.friend;
                                Bukkit.getScheduler().runTaskLater(LobbySecret.getInstance(), () -> {
                                    boolean canInvite = friend.friend.isOnline() && (partyService.isInParty(player) == partyService.isPartyLeader(player)) && !partyService.areSameParty(player, friend.friend.getPlayer());
                                    Inventory inventory = friendsGui.openFriendsMenu(player, friend, canInvite, true);
                                    playerDataMap.put(player, new FriendsMenuData(friend, inventory, true));
                                }, 1L);
                        } else if (event.getUpdateType() == FriendsUpdateEvent.FriendsUpdateType.FRIEND_REMOVED) {
                            Bukkit.getScheduler().runTaskLater(LobbySecret.getInstance(), () -> openGui(LobbyInvType.FRIENDS, player, 0), 1L);
                        }
                    } else {
                        if (event.getUpdateType() == FriendsUpdateEvent.FriendsUpdateType.REQUEST_CANCELLED) {
                            Bukkit.getScheduler().runTaskLater(LobbySecret.getInstance(), () -> openGui(LobbyInvType.FRIEND_REQUESTS, player, 0), 1L);
                        }
                    }
                } 
            }
        }
    }

    @EventHandler 
    public void onPartyUpdate(PartyUpdateEvent event) {
        Player player = event.getPlayer();
        Data data = playerDataMap.get(player);
        if (data == null) return;
        if (data instanceof GuiData guiData) {
            if (guiData.type == LobbyInvHelper.LobbyInvType.PARTY) {
                if (partyPageUpdateTypes.contains(event.getUpdateType())) {
                    Bukkit.getScheduler().runTaskLater(LobbySecret.getInstance(), () -> openGui(LobbyInvType.PARTY, player, guiData.page), 1L);
                }
            }
        } else if (data instanceof PartyMenuData partyMenuData) {
            if (partyMenuData.partyMember.equals(event.getTarget())) {
                if (event.getUpdateType() == PartyUpdateEvent.PartyUpdateType.PARTY_LEFT ||
                    event.getUpdateType() == PartyUpdateEvent.PartyUpdateType.PARTY_DISBANDED) {
                    Bukkit.getScheduler().runTaskLater(LobbySecret.getInstance(), () -> openGui(LobbyInvType.PARTY, player, 0), 1L);
                }
            }
        }
    }
}
