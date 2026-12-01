package com.wolfdrache.lobbysecret.armorstandeditor;

import com.wolfdrache.helper.Helper;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.HashMap;
import java.util.Map;

public class ArmorstandEditorGui {
    private final ArmorstandEditorManager aseManager;

    private final Map<Player, Inventory> playerInventories = new HashMap<>();

    public ArmorstandEditorGui(ArmorstandEditorManager aseManager) {
        this.aseManager = aseManager;
    }

    public void open(Player player) {
        Inventory gui = Bukkit.createInventory(null, 54, Helper.createComponent("§6Armorstand Editor Menu"));
        gui.setItem(0, ASEditorItems.xAxisItem);
        gui.setItem(1, ASEditorItems.yAxisItem);
        gui.setItem(2, ASEditorItems.zAxisItem);
        gui.setItem(4, ASEditorItems.coarseAdjustmentItem);
        gui.setItem(5, ASEditorItems.fineAdjustmentItem);
        gui.setItem(7, ASEditorItems.rotationItem);
        gui.setItem(8, ASEditorItems.placementItem);

        gui.setItem(10, ASEditorItems.headPoseItem);
        gui.setItem(18, ASEditorItems.rightArmPoseItem);
        gui.setItem(19, ASEditorItems.bodyPoseItem);
        gui.setItem(20, ASEditorItems.leftArmPoseItem);
        gui.setItem(21, ASEditorItems.resetPoseItem);
        gui.setItem(27, ASEditorItems.rightLegPoseItem);
        gui.setItem(28, ASEditorItems.equipmentItem);
        gui.setItem(29, ASEditorItems.leftLegPoseItem);

        gui.setItem(37, ASEditorItems.copyItem);
        gui.setItem(38, ASEditorItems.pasteItem);

        gui.setItem(24, ASEditorItems.showArmsItem);
        gui.setItem(25, ASEditorItems.visibilityItem);
        gui.setItem(26, ASEditorItems.sizeItem);
        gui.setItem(34, ASEditorItems.gravityItem);
        gui.setItem(35, ASEditorItems.showBasePlateItem);

        playerInventories.put(player, gui);
        player.openInventory(gui);
    }
}
