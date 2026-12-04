package com.wolfdrache.lobbysecret.General.gadgets.helper;

import com.wolfdrache.lobbysecret.General.gadgets.GadgetItems;
import com.wolfdrache.lobbysecret.General.gadgets.Pets.PetManager;
import com.wolfdrache.lobbysecret.General.gadgets.Pets.Pets;
import com.wolfdrache.lobbysecret.General.gadgets.Pets.PetsGui;
import com.wolfdrache.lobbysecret.General.gadgets.Pets.PlayerPets;
import com.wolfdrache.lobbysecret.General.gadgets.Titles.LobbyTitle;
import com.wolfdrache.lobbysecret.General.gadgets.Titles.PlayerTitles;
import com.wolfdrache.lobbysecret.General.gadgets.Titles.TitleGui;
import com.wolfdrache.lobbysecret.General.gadgets.Titles.TitleManager;
import com.wolfdrache.lobbysecret.General.gadgets.customggbg.CustomGgGui;
import com.wolfdrache.lobbysecret.General.gadgets.customggbg.CustomGgManager;
import com.wolfdrache.lobbysecret.General.helper.ItemHelper;
import com.wolfdrache.lobbysecret.General.helper.MessageHelper;
import com.wolfdrache.lobbysecret.General.items.NavItems;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

public class GadgetsGuiListener implements Listener {
    private record GuiData(Inventory inventory, int page, GadgetsGuiHelper.Gadgets gadgetType) {
    }

    private final PetManager petManager;
    private final TitleManager titleManager;
    private final CustomGgManager ggManager;
    private final PetsGui petsGui;
    private final TitleGui titleGui;
    private final CustomGgGui ggGui;

    private final Map<Player, GuiData> playerInventories = new HashMap<>();

    public GadgetsGuiListener(PetManager petManager, TitleManager titleManager, CustomGgManager ggManager) {
        this.petManager = petManager;
        this.titleManager = titleManager;
        this.ggManager = ggManager;
        this.petsGui = new PetsGui(petManager);
        this.titleGui = new TitleGui(titleManager);
        this.ggGui = new CustomGgGui(ggManager);
    }

    public void openGui (Player player, int page, GadgetsGuiHelper.Gadgets gadgetType) {
        Inventory gui;
        switch (gadgetType) {
            case Pets:
                gui = petsGui.openPets(player, page);
                break;
            case Titles:
                gui = titleGui.open(player, page);
                break;
            case Armors:
                gui = GadgetsGuiHelper.createBaseInventory(GadgetsGuiHelper.Gadgets.Armors);
                gui.setItem(23, GadgetItems.notImplementedItem);
                player.openInventory(gui);
                break;
            case Effects:
                gui = GadgetsGuiHelper.createBaseInventory(GadgetsGuiHelper.Gadgets.Effects);
                gui.setItem(23, GadgetItems.notImplementedItem);
                player.openInventory(gui);
                break;
            case GG:
                gui = ggGui.open(player, page, true);
                break;
            case BG:
                gui = ggGui.open(player, page, false);
                break;
            default:
                MessageHelper.sendMessage(player, "§cNoch nicht implementiert");
                return;
        }
        playerInventories.put(player, new GuiData(gui, page, gadgetType));
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        if (!playerInventories.containsKey(player)) return;
        Inventory topInventory = event.getView().getTopInventory();
        GuiData data = playerInventories.get(player);
        if (!topInventory.equals(data.inventory)) return;
        event.setCancelled(true);
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || clickedItem.getType() == Material.AIR) return;
        if (clickedItem.equals(NavItems.PREVIOUS_ARROW)) {
            openGui(player, playerInventories.get(player).page - 1, playerInventories.get(player).gadgetType);
        }
        else if (clickedItem.equals(NavItems.NEXT_ARROW)) {
            openGui(player, playerInventories.get(player).page + 1, playerInventories.get(player).gadgetType);
        }
        else if (clickedItem.equals(GadgetItems.ggItem)) {
            openGui(player, 0, GadgetsGuiHelper.Gadgets.GG);
        }
        else if (clickedItem.equals(GadgetItems.bgItem)) {
            openGui(player, 0, GadgetsGuiHelper.Gadgets.BG);
        }
        else if (clickedItem.equals(GadgetItems.armorItem)) {
            openGui(player, 0, GadgetsGuiHelper.Gadgets.Armors);
        }
        else if (clickedItem.equals(GadgetItems.petsItem)) {
            openGui(player, 0, GadgetsGuiHelper.Gadgets.Pets);
        }
        else if (clickedItem.equals(GadgetItems.effectItem)) {
            openGui(player, 0, GadgetsGuiHelper.Gadgets.Effects);
        }
        else if (clickedItem.equals(GadgetItems.titleItem)) {
            openGui(player, 0, GadgetsGuiHelper.Gadgets.Titles);
        }
        else if (clickedItem.equals(GadgetItems.resetAllItem)) {
            petManager.removePet(player);
            titleManager.deselectTitle(player);
            player.closeInventory();
        }
        else if (data.gadgetType == GadgetsGuiHelper.Gadgets.Pets) {
            if (ItemHelper.isPetItem(clickedItem, null)) {
                Pets pet = ItemHelper.getPetFromItem(clickedItem);
                if (pet == null) return;
                PlayerPets playerPets = petManager.getPlayerPets(player);
                if (playerPets.selectedPet == pet) {
                    petManager.removePet(player);
                    player.closeInventory();
                } else if (playerPets.boughtPets.contains(pet) || petManager.getPetPrice(pet) <= 0 || player.hasPermission("lobby.allpets")) {
                    petManager.setPet(player, pet);
                    player.closeInventory();
                } else {
                    petManager.buyPet(player, pet);
                    openGui(player, data.page, data.gadgetType);
                }
            }
        }
        else if (data.gadgetType == GadgetsGuiHelper.Gadgets.Titles) {
            if (!event.getInventory().equals(data.inventory)) return;
            int slot = event.getSlot();
            LobbyTitle title = titleGui.getTitleForSlot(player, slot);
            if (title != null) {
                PlayerTitles playerTitles = titleManager.getPlayerTitles(player);
                if (playerTitles.selectedTitle != null && playerTitles.selectedTitle.equals(title)) {
                    titleManager.deselectTitle(player);
                    player.closeInventory();
                } else if (playerTitles.boughtTitles.contains(title) || title.price <= 0 || player.hasPermission("lobby.alltitles")) {
                    titleManager.selectTitle(player, title);
                    player.closeInventory();
                } else {
                    titleManager.buyTitle(player, title);
                    openGui(player, data.page, data.gadgetType);
                }
            }
        }
        else if (data.gadgetType == GadgetsGuiHelper.Gadgets.GG || data.gadgetType == GadgetsGuiHelper.Gadgets.BG) {
            if (clickedItem.equals(GadgetItems.ownGgBgItem)) {
                boolean isGg = data.gadgetType == GadgetsGuiHelper.Gadgets.GG;
                ggManager.openOwnOptionsGui(player, isGg);
                return;
            }
            String option = ggManager.getOptionFromItem(clickedItem);
            if (option == null) return;
            boolean isGg = data.gadgetType == GadgetsGuiHelper.Gadgets.GG;
            if (ggManager.isOptionAvailable(player, option, isGg)) {
                if (event.isLeftClick()) {
                    ggManager.updateFavorite(player, option, isGg);
                    openGui(player, data.page, data.gadgetType);
                } else if (event.isRightClick()) {
                    ggManager.selectOption(player, option, isGg);
                    openGui(player, data.page, data.gadgetType);
                }
            } else {
                ggManager.buyOption(player, option, isGg);
                openGui(player, data.page, data.gadgetType);
            }
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        if (!playerInventories.containsKey(player)) return;
        if (event.getInventory().equals(playerInventories.get(player).inventory)) {
            playerInventories.remove(player);
        }
    }
}
