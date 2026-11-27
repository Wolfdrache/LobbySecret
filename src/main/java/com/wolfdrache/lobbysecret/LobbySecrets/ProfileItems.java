package com.wolfdrache.lobbysecret.LobbySecrets;

import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.inventory.ItemStack;

import com.wolfdrache.lobbysecret.General.helper.ItemHelper;
import com.wolfdrache.serverapi.configuration.ConfigurationService.ConfigurationKey;
import org.jetbrains.annotations.Nullable;

public class ProfileItems {
    public static final ItemStack SECRET_ITEM = ItemHelper.createProfItem(Material.TOTEM_OF_UNDYING, "§6Lobby Secrets");
    public static final ItemStack PARTY_ITEM = ItemHelper.createProfItem(Material.CAKE, "§9Party");
    public static final ItemStack FRIENDS_ITEM = ItemHelper.createProfItem(ItemHelper.createTexturedHead("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzZjYmFlNzI0NmNjMmM2ZTg4ODU4NzE5OGM3OTU5OTc5NjY2YjRmNWE0MDg4ZjI0ZTI2ZTA3NWYxNDBhZTZjMyJ9fX0="), "§aFreunde");

    public static ItemStack PROFILE_ITEM(OfflinePlayer player) {
        return ItemHelper.createProfItem(ItemHelper.createPlayerHead(player), "§5Dein Profil");
    }
    public static final ItemStack CONFIGURATION_ITEM = ItemHelper.createProfItem(Material.COMPARATOR, "§3Einstellungen");
    public static final ItemStack ACHIEVEMENTS_ITEM = ItemHelper.createProfItem(Material.ENCHANTED_BOOK, "§dErfolge");

    public static final ItemStack PARTY_INVITE_ITEM = ItemHelper.createProfItem(Material.CAKE, "§9In Party einladen");
    public static final ItemStack PARTY_INVITE_ITEM_Disabled = ItemHelper.createProfItem(Material.BARRIER, "§cIn Party einladen");
    public static final ItemStack REMOVE_FRIEND_ITEM = ItemHelper.createProfItem(Material.MAGMA_BLOCK, "§cFreund entfernen");
    public static final ItemStack Friend_REQUEST_ITEM = ItemHelper.createProfItem(Material.WRITABLE_BOOK, "§eFreundschaftsanfragen");
    public static final ItemStack DENY_FRIEND_REQUEST_ITEM = ItemHelper.createProfItem(Material.RED_WOOL, "§cFreundschaftsanfrage ablehnen");
    public static final ItemStack ACCEPT_FRIEND_REQUEST_ITEM = ItemHelper.createProfItem(Material.GREEN_WOOL, "§aFreundschaftsanfrage annehmen");
    public static final ItemStack KICK_PARTY_MEMBER_ITEM = ItemHelper.createProfItem(Material.MAGMA_BLOCK, "§cParty-Mitglied kicken");

    public static final ItemStack FRIEND_REQUEST_CONFIGURATION_ITEM = ItemHelper.createConfigurationIcon(Material.WRITABLE_BOOK, "§eFreundschaftsanfragen §7erhalten", ConfigurationKey.FRIEND);
    public static final ItemStack MSG_CONFIGURATION_ITEM = ItemHelper.createConfigurationIcon(Material.NAME_TAG, "§3MSG§7-§bNachrichten §7erhalten", ConfigurationKey.MSG);
    public static final ItemStack PARTY_CONFIGURATION_ITEM = ItemHelper.createConfigurationIcon(Material.CAKE, "§9Party§7-§9Einladungen §7erhalten", ConfigurationKey.PARTY);
}
