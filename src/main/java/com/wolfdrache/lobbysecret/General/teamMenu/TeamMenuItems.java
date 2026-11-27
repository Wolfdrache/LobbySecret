package com.wolfdrache.lobbysecret.General.teamMenu;

import com.wolfdrache.helper.Helper;
import com.wolfdrache.serverapi.gamemodes.roundManagement.IRoundMode;
import com.wolfdrache.serverapi.gamemodes.roundManagement.RoundData;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;

import com.wolfdrache.lobbysecret.General.helper.ItemHelper;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public class TeamMenuItems {
    public static ItemStack createRoundItem(RoundData round) {
        Material material = round.getDisplayItem();
        String displayName = "§3" + round.getRound().getRoundName();
        IRoundMode roundMode = round.getRound().getRoundMode();
        String lore;
        if (roundMode.isEdited()) lore = "§eWird bearbeitet";
        else if (roundMode.isWaiting()) lore = "§dWartet auf Spieler";
        else if (roundMode.isEnding()) lore = "§6Runde wird beendet";
        else lore = "§cRunde läuft";
        return Helper.hideAttributes(Helper.createItemWithLore(material, displayName, lore));
    }

    public static enum JoinMessageVisibility {
        ON (Material.LIME_DYE, "§aAn"),
        OFF (Material.GRAY_DYE, "§7Aus");

        private final Material material;
        private final String displayName;
        JoinMessageVisibility(Material material, String displayName) {
            this.material = material;
            this.displayName = displayName;
        }
        public Material getMaterial() {
            return material;
        }
        public String getDisplayName() {
            return displayName;
        }
    }

    public static enum RankKey {
        Admin, Mod, Sup, Dev, Builder
    }
    private static final NamespacedKey onlineStatusKey = new NamespacedKey("lobbysecret", "online_status");

    public static final ItemStack BuilderTools = Helper.hideAttributes(ItemHelper.createProfItem(Material.GOLDEN_PICKAXE, "§eBuilder §7Tools"));
    public static final ItemStack DevTools = ItemHelper.createProfItem(Material.COMPARATOR, "§9Dev §7Tools");
    public static final ItemStack SupModTools = ItemHelper.createProfItem(Material.FILLED_MAP, "§2Mod§7/§aSup §7Tools");
    public static final ItemStack AdminTools = ItemHelper.createProfItem(Material.COMMAND_BLOCK, "§4Admin §7Tools");
    public static final ItemStack notAllowed = ItemHelper.createProfItem(Material.BARRIER, "§cNicht erlaubt");

    public static final ItemStack reportsItem = ItemHelper.createProfItem(Material.PAPER, "§cReports");
    public static final ItemStack lobbyBuildItem = ItemHelper.createProfItem(Material.BRICKS, "§6Lobby §eBuild");
    public static final ItemStack editItem = Helper.hideAttributes(ItemHelper.createProfItem(Material.GOLDEN_PICKAXE, "§eMap Edit"));

    public static final ItemStack onlineStatusItem = Helper.createNamedItem(Material.HEART_OF_THE_SEA, "§3Online Status Updates");

    public static ItemStack createJoinMessageVisibilityItem(JoinMessageVisibility visibility, RankKey key) {
        ItemStack item = Helper.createNamedItem(visibility.getMaterial(), visibility.getDisplayName());
        ItemMeta meta = item.getItemMeta();
        meta.getPersistentDataContainer().set(onlineStatusKey, PersistentDataType.STRING, key.name());
        item.setItemMeta(meta);
        return item;
    }

    public static boolean isJoinMessageVisibilityItem(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        return meta.getPersistentDataContainer().has(onlineStatusKey, PersistentDataType.STRING);
    }

    public static RankKey getRankKeyFromItem(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return null;
        }
        ItemMeta meta = item.getItemMeta();
        String keyName = meta.getPersistentDataContainer().get(onlineStatusKey, PersistentDataType.STRING);
        if (keyName == null) {
            return null;
        }
        try {
            return RankKey.valueOf(keyName);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
