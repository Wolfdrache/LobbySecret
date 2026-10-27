package com.wolfdrache.lobbysecret.General.helper;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.annotation.Nullable;

import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import com.wolfdrache.lobbysecret.General.items.NavItems.NavMode;
import com.wolfdrache.lobbysecret.LobbySecrets.models.LobbySecretData;

import net.kyori.adventure.text.Component;

public class ItemHelper {
    private static final NamespacedKey navKey = new NamespacedKey("lobbysecret", "nav");

    public static ItemStack createFillerItem(Material material) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(MessageHelper.createComponent(" "));
            item.setItemMeta(meta);
        }
        return item;
    }
    
    public static ItemStack createNextArrow(boolean next) {
        ItemStack item = new ItemStack(Material.ARROW);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            if (next) {
                meta.displayName(MessageHelper.createComponent("§aNexte Seite"));
            } else {
                meta.displayName(MessageHelper.createComponent("§aVorherige Seite"));
            }
            item.setItemMeta(meta);
        }
        return item;
    }
    
    public static ItemStack createHiddenSecret(LobbySecretData secret) {
        ItemStack item = new ItemStack(Material.GRAY_DYE);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(MessageHelper.createComponent("§7???"));
            List<Component> lore = new ArrayList<>();
            lore.add(MessageHelper.createComponent("§7Lobby-Secret Nummer #" + MessageHelper.formatNumber(secret.number())));
            lore.add(MessageHelper.createComponent("§7Belohnung: " + secret.reward() + " Coins"));
            meta.lore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack lobbySecretItem(LobbySecretData secret) {
        ItemStack item;
        if (secret.material() == null || secret.material() == Material.AIR) {
            item = new ItemStack(Material.LIME_DYE);
        } else if (secret.material() == Material.PLAYER_HEAD) {
            if (secret.headTexture() != null && !secret.headTexture().isEmpty()) {
                item = createTexturedHead(secret.headTexture());
            } else {
                OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(secret.playerName());
                item = createPlayerHead(offlinePlayer, false);
            }
        } else {
            item = new ItemStack(secret.material());
        }
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(MessageHelper.createComponent("§e#" + MessageHelper.formatNumber(secret.number()) + " §3" + secret.name()));
            List<Component> lore = new ArrayList<>();
            lore.add(MessageHelper.createComponent("§7Lobby-Secret Nummer #" + MessageHelper.formatNumber(secret.number())));
            lore.add(MessageHelper.createComponent("§7Belohnung: " + secret.reward() + " Coins"));
            meta.lore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack createTexturedHead(String texture) {
        ItemStack item = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) item.getItemMeta();

        PlayerProfile profile = Bukkit.createProfile(UUID.randomUUID());
        profile.setProperty(new ProfileProperty("textures", texture));

        meta.setPlayerProfile(profile);
        item.setItemMeta(meta);
        return item;
    }

    public static ItemStack createPlayerHead(OfflinePlayer offlinePlayer, boolean showOnline) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        if (meta != null) {
            meta.setOwningPlayer(offlinePlayer);
            if (showOnline) {
                meta.displayName(MessageHelper.createComponent((offlinePlayer.isOnline() ? "§a" : "§c") + offlinePlayer.getName()));
                List<Component> lore = new ArrayList<>();
                if (offlinePlayer.isOnline()) {
                    lore.add(MessageHelper.createComponent("§7Spieler ist online"));
                } else {
                    lore.add(MessageHelper.createComponent("§cOffline"));
                    lore.add(MessageHelper.createComponent("§7Zuletzt Online: " + MessageHelper.getLastOnline(offlinePlayer)));
                }
                meta.lore(lore);
            } else {
                meta.displayName(MessageHelper.createComponent(offlinePlayer.getName()));
            }
            head.setItemMeta(meta);
        }
        return head;
    }

    public static ItemStack createLeatherArmor(Material material, Color color) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta instanceof LeatherArmorMeta leatherMeta) {
            leatherMeta.setColor(color);
            item.setItemMeta(leatherMeta);
        }
        return item;
    }

    public static ItemStack getSecretPresent() {
        return createTexturedHead("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOTcxNWY1MzdmZTdhZjZmNWFhNmViOThhZDY5MDJjMTNkMDVmYjM2YzE2YjMxMWVkODMyYjA5YjU5ODgyOCJ9fX0=");
    }

    public static ItemStack createProfItem(Material material, String displayName) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(MessageHelper.createComponent(displayName));
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack createProfNavHead(String name, String texture) {
        ItemStack item = createTexturedHead(texture);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(MessageHelper.createComponent(name));
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack createNavItem(Material material, String displayName, NavMode navMode) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(MessageHelper.createComponent(displayName));
            meta.getPersistentDataContainer().set(navKey, PersistentDataType.STRING, navMode.name());
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack createGameModeItem(Material material, String displayName, String developer) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(MessageHelper.createComponent(displayName));
            meta.lore(List.of(MessageHelper.createComponent("§7Entwickler: " + developer)));
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack createTeleporterItem(Material material, String displayName, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(MessageHelper.createComponent(displayName));
            meta.lore(lore.stream().map(MessageHelper::createComponent).toList());
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack createNavHead(String name, Player player, NavMode navMode) {
        ItemStack head = createPlayerHead(player, false);
        ItemMeta meta = head.getItemMeta();
        if (meta != null) {
            meta.displayName(MessageHelper.createComponent(name));
            meta.getPersistentDataContainer().set(navKey, PersistentDataType.STRING, navMode.name());
            head.setItemMeta(meta);
        }
        return head;
    }

    public static boolean isNavItem(ItemStack item, @Nullable NavMode navMode) {
        if (item == null || !item.hasItemMeta()) return false;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return false;
        String navValue = meta.getPersistentDataContainer().get(navKey, PersistentDataType.STRING);
        if (navValue == null) return false;
        if (navMode == null) return true;
        return navValue.equals(navMode.name());
    }
}
