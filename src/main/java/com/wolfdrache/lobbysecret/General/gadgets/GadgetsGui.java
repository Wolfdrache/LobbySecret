package com.wolfdrache.lobbysecret.General.gadgets;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.wolfdrache.lobbysecret.General.helper.MessageHelper;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;

import com.wolfdrache.helper.Helper;
import com.wolfdrache.lobbysecret.General.helper.ItemHelper;
import org.bukkit.inventory.ItemStack;

public class GadgetsGui implements Listener {
    private final List<Integer> categorySlots = List.of(9, 18, 27, 47, 48, 49, 50, 51, 52, 53);
    private final List<Integer> freeSlots = List.of(11, 12, 13, 14, 15, 16, 17,
                                                   20, 21, 22, 23, 24, 25, 26,
                                                   29, 30, 31, 32, 33, 34, 35);

    private final PetManager petManager;
    private final Map<Player, Inventory> playerInventories = new HashMap<>();

    public GadgetsGui(PetManager petManager) {
        this.petManager = petManager;
    }

    public void open(Player player) {
        Inventory gui = createBaseInventory();
        gui.setItem(10, ItemHelper.createFillerItem(Material.LIME_STAINED_GLASS_PANE));

        gui.setItem(11, ItemHelper.createPetItem(Pets.DOG));
        gui.setItem(12, ItemHelper.createPetItem(Pets.CREEPER));
        gui.setItem(13, ItemHelper.createPetItem(Pets.PIG));
        gui.setItem(14, ItemHelper.createPetItem(Pets.IRON_GOLEM));
        playerInventories.put(player, gui);
        player.openInventory(gui);
    }

    private Inventory createBaseInventory() {
        Inventory gui = Bukkit.createInventory(null, 54, Helper.createComponent("§cDeine Gadgets"));
        for (int i = 0; i < gui.getSize(); i++) {
            if (!freeSlots.contains(i) && !categorySlots.contains(i)) {
                gui.setItem(i, ItemHelper.createFillerItem(Material.BLACK_STAINED_GLASS_PANE));
            }
        }
        gui.setItem(2, ItemHelper.createFillerItem(Material.WHITE_STAINED_GLASS_PANE));
        gui.setItem(8, ItemHelper.createFillerItem(Material.WHITE_STAINED_GLASS_PANE));
        gui.setItem(45, ItemHelper.createFillerItem(Material.BARRIER));

        gui.setItem(9, GadgetItems.petsItem);
        gui.setItem(18, GadgetItems.armorItem);
        gui.setItem(27, GadgetItems.effectItem);
        gui.setItem(47, GadgetItems.titleItem);
        gui.setItem(48, GadgetItems.ggItem);
        return gui;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        if (!playerInventories.containsKey(player)) return;
        Inventory topInventory = event.getView().getTopInventory();
        if (!topInventory.equals(playerInventories.get(player))) return;
        event.setCancelled(true);
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || clickedItem.getType() == Material.AIR) return;
        if (clickedItem.equals(GadgetItems.ggItem)) {
            player.performCommand("gg");
            return;
        } else if (clickedItem.equals(GadgetItems.armorItem)) {
            MessageHelper.sendMessage(player, "§cNoch nict implementiert");
            return;
        } else if (clickedItem.equals(GadgetItems.petsItem)) {
            open(player);
        } else if (clickedItem.equals(GadgetItems.effectItem)) {
            MessageHelper.sendMessage(player, "§cNoch nict implementiert");
            return;
        } else if (clickedItem.equals(GadgetItems.titleItem)) {
            MessageHelper.sendMessage(player, "§cNoch nict implementiert");
            return;
        } else if (ItemHelper.isPetItem(clickedItem, null)) {
            Pets pet = ItemHelper.getPetFromItem(clickedItem);
            if (pet != null) {
                petManager.setPet(player, pet);
                player.closeInventory();
            }
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        if (!playerInventories.containsKey(player)) return;
        if (event.getInventory().equals(playerInventories.get(player))) {
            playerInventories.remove(player);
        }
    }
}
