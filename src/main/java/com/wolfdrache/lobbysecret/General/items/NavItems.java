package com.wolfdrache.lobbysecret.General.items;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.wolfdrache.lobbysecret.General.helper.ItemHelper;

public class NavItems {
    public static enum NavMode {
        PROFILE(false),
        TELEPORTER(false),
        TEAM_MENU(true),
        DISCORD(false),
        NICK(false),
        GADGETS(false),
        MUSIC(false),
        LOBBY_SETTINGS(false);

        public final boolean isEnchanted;
        NavMode(boolean isEnchanted) {
            this.isEnchanted = isEnchanted;
        }
    }
    
    public static final ItemStack PREVIOUS_ARROW = ItemHelper.createNextArrow(false);
    public static final ItemStack NEXT_ARROW = ItemHelper.createNextArrow(true);
    public static final ItemStack returnItem = ItemHelper.createProfItem(Material.SPECTRAL_ARROW, "§cZurück");

    public static ItemStack PROFILE_ITEM (Player player) {
        return ItemHelper.createNavItem(ItemHelper.createPlayerHead(player),"§a§lMein Profil §7(Rechtsklick)", NavMode.PROFILE);
    }

    public static final ItemStack TELEPORTER_ITEM = ItemHelper.createNavItem(new ItemStack(Material.COMPASS), "§e§lTeleporter §7(Rechtsklick)", NavMode.TELEPORTER);
    public static final ItemStack TEAM_MENU_ITEM = ItemHelper.createNavItem(new ItemStack(Material.TNT), "§6§lTeam§7§l-§e§lMenü §7(Rechtsklick)", NavMode.TEAM_MENU);
    public static final ItemStack DISCORD_ITEM = ItemHelper.createNavItem(ItemHelper.createTexturedHead("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMzYyYTFiNDczYmEzYzI1ZTZlYjE0NThkZmM5NTM5MjFmNWQ5MTQ3OGFmOWQ2ZGRhMDdjMDMyZjkyOGMifX19"), "§5§lDiscord §7(Rechtsklick)", NavMode.DISCORD);
    public static ItemStack NICK_ITEM (Player player) {
        return ItemHelper.createNavItem(new ItemStack(Material.NAME_TAG), "§b§lNickname §7(§cDeaktiviert§7)", NavMode.NICK);
    }
    public static final ItemStack GADGETS_ITEM = ItemHelper.createNavItem(new ItemStack(Material.NAUTILUS_SHELL), "§c§lMeine Gadgets §7(Rechtsklick)", NavMode.GADGETS);
    public static final ItemStack MUSIC_ITEM = ItemHelper.createNavItem(new ItemStack(Material.MUSIC_DISC_CHIRP), "§5§lServer§7§l-§d§lMusik §7(Rechtsklick)", NavMode.MUSIC);
    public static final ItemStack LOBBY_SETTINGS_ITEM = ItemHelper.createNavItem(new ItemStack(Material.CLOCK), "§3§lLobby§7§l-§b§lEinstellungen §7(Rechtsklick)", NavMode.LOBBY_SETTINGS);
}
