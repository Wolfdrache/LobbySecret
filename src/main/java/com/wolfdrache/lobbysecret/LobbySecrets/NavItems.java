package com.wolfdrache.lobbysecret.LobbySecrets;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import com.wolfdrache.lobbysecret.General.helper.ItemHelper;

public class NavItems {
    public static final ItemStack PREVIOUS_ARROW = ItemHelper.createNextArrow(false);
    public static final ItemStack NEXT_ARROW = ItemHelper.createNextArrow(true);

    public static final ItemStack SECRET_ITEM = ItemHelper.createNavItem(Material.TOTEM_OF_UNDYING, "§6Lobby Secrets");
    public static final ItemStack PARTY_ITEM = ItemHelper.createNavItem(Material.CAKE, "§9Party");
    public static final ItemStack FRIENDS_ITEM = ItemHelper.createNavHead("§aFreunde", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzZjYmFlNzI0NmNjMmM2ZTg4ODU4NzE5OGM3OTU5OTc5NjY2YjRmNWE0MDg4ZjI0ZTI2ZTA3NWYxNDBhZTZjMyJ9fX0=");

    public static final ItemStack PARTY_INVITE_ITEM = ItemHelper.createNavItem(Material.CAKE, "§9In Party einladen");
    public static final ItemStack PARTY_INVITE_ITEM_Disabled = ItemHelper.createNavItem(Material.BARRIER, "§cIn Party einladen");
    public static final ItemStack REMOVE_FRIEND_ITEM = ItemHelper.createNavItem(Material.MAGMA_BLOCK, "§cFreund entfernen");
    public static final ItemStack Friend_REQUEST_ITEM = ItemHelper.createNavItem(Material.WRITABLE_BOOK, "§eFreundschaftsanfragen");
    public static final ItemStack DENY_FRIEND_REQUEST_ITEM = ItemHelper.createNavItem(Material.RED_WOOL, "§cFreundschaftsanfrage ablehnen");
    public static final ItemStack ACCEPT_FRIEND_REQUEST_ITEM = ItemHelper.createNavItem(Material.GREEN_WOOL, "§aFreundschaftsanfrage annehmen");
    public static final ItemStack KICK_PARTY_MEMBER_ITEM = ItemHelper.createNavItem(Material.MAGMA_BLOCK, "§cParty-Mitglied kicken");
}
