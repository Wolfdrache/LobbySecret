package com.wolfdrache.lobbysecret.armorstandeditor;

import com.wolfdrache.helper.Helper;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class ASEditorItems {
    private static final NamespacedKey editorItemKey = new NamespacedKey("lobbysecret", "armorstand_editor_item");
    public static final ItemStack editorItem = createEditorItem(Material.ARMOR_STAND, "§6Armorstand Editor", "§7Klicke um den Armorstand Editor zu öffnen");

    private static ItemStack createEditorItem(Material material, String displayName, String... lore) {
        ItemStack item = Helper.createItemWithLore(material, displayName, lore);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.getPersistentDataContainer().set(editorItemKey, org.bukkit.persistence.PersistentDataType.BYTE, (byte) 1);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static final ItemStack xAxisItem = Helper.createItemWithLore(Material.RED_WOOL, "§2§nX-Achse", "§7Rotiert die Körperteile um die X-Achse");
    public static final ItemStack yAxisItem = Helper.createItemWithLore(Material.GREEN_WOOL, "§2§nY-Achse", "§7Rotiert die Körperteile um die Y-Achse");
    public static final ItemStack zAxisItem = Helper.createItemWithLore(Material.BLUE_WOOL, "§2§nZ-Achse", "§7Rotiert die Körperteile um die Z-Achse");

    public static final ItemStack headPoseItem = Helper.createItemWithLore(Material.LEATHER_HELMET, "§2§nKopf Pose", "§7Bearbeitet die Pose des Kopfes");
    public static final ItemStack bodyPoseItem = Helper.createItemWithLore(Material.LEATHER_CHESTPLATE, "§2§nKörper Pose", "§7Bearbeitet die Pose des Körpers");
    public static final ItemStack rightArmPoseItem = Helper.createItemWithLore(Material.STICK, "§2§nRechter Arm Pose", "§7Bearbeitet die Pose des rechten Arms");
    public static final ItemStack leftArmPoseItem = Helper.createItemWithLore(Material.STICK, "§2§nLinker Arm Pose", "§7Bearbeitet die Pose des linken Arms");
    public static final ItemStack rightLegPoseItem = Helper.createItemWithLore(Material.LEATHER_LEGGINGS, "§2§nRechter Bein Pose", "§7Bearbeitet die Pose des rechten Beins");
    public static final ItemStack leftLegPoseItem = Helper.createItemWithLore(Material.LEATHER_LEGGINGS, "§2§nLinker Bein Pose", "§7Bearbeitet die Pose des linken Beins");

    public static final ItemStack resetPoseItem = Helper.createItemWithLore(Material.ARMOR_STAND, "§c§nPose zurücksetzen", "§7Setzt alle Posen des Armor Stands zurück");

    public static final ItemStack placementItem = Helper.createItemWithLore(Material.MINECART, "§2§nPositionieren", "§7Bewegt den gesamten Armorstand");
    public static final ItemStack rotationItem = Helper.createItemWithLore(Material.COMPASS, "§2§nRotation", "§7Rotiert den gesamten Armorstand");
    public static final ItemStack equipmentItem = Helper.createItemWithLore(Material.CHEST, "§2§nAusrüstung", "§7Bearbeitet die Ausrüstung des Armor Stands");

    public static final ItemStack showArmsItem = Helper.createItemWithLore(Material.STICK, "§2§nArme anzeigen", "§7Zeigt die Arme des Armor Stands an");
    public static final ItemStack showBasePlateItem = Helper.createItemWithLore(Material.SMOOTH_STONE_SLAB, "§2§nBodenplatte anzeigen", "§7Zeigt die Bodenplatte des Armor Stands an");
    public static final ItemStack visibilityItem = Helper.createItemWithLore(Material.POTION, "§2§nSichtbarkeit", "§7Macht den Armor Stand sichtbar oder unsichtbar");
    public static final ItemStack gravityItem = Helper.createItemWithLore(Material.GRAVEL, "§2§nSchwerkraft", "§7Aktiviert oder deaktiviert die Schwerkraft des Armor Stands");
    public static final ItemStack sizeItem = Helper.createItemWithLore(Material.PUFFERFISH, "§2§nGröße", "§7Macht den Armor Stand groß oder klein");

    public static final ItemStack copyItem = Helper.createItemWithLore(Material.WRITABLE_BOOK, "§2§nKopieren", "§7Kopiert den Armorstand");
    public static final ItemStack pasteItem = Helper.createItemWithLore(Material.WRITTEN_BOOK, "§2§nEinfügen", "§7Fügt den kopierten Armorstand ein");

    public static final ItemStack coarseAdjustmentItem = Helper.createItemWithLore(Material.COARSE_DIRT, "§2§nGrobe Anpassung", "§7Bewegt den Armorstand in großen Schritten");
    public static final ItemStack fineAdjustmentItem = Helper.createItemWithLore(Material.SAND, "§2§nFeine Anpassung", "§7Bewegt den Armorstand in kleinen Schritten");
    // fine: xyz = 1/32   yaw = 3   rotation = 3
    // coarse: xyz = 1    yaw = 30  rotation = 30
}
