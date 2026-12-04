package com.wolfdrache.lobbysecret.LobbySecrets.ui;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import com.wolfdrache.lobbysecret.General.helper.ItemHelper;
import com.wolfdrache.lobbysecret.General.items.NavItems;
import com.wolfdrache.lobbysecret.LobbySecrets.helper.LobbyInvHelper;
import com.wolfdrache.serverapi.achievements.Achievement;
import com.wolfdrache.serverapi.achievements.AchievementCategory;
import com.wolfdrache.serverapi.achievements.AchievementService;

public class AchievementsGui {
    private final List<Integer> categorySlots = List.of(
        29, 33, 21, 23, 39, 41
    );
    public final Map<Player, Map<Integer, AchievementCategory>> playerCategoryMap = new HashMap<>();

    private final AchievementService achievementsService;

    public AchievementsGui(AchievementService achievementsService) {
        this.achievementsService = achievementsService;
    }

    public Inventory open(Player player, int page) {
        Inventory inventory = LobbyInvHelper.createBaseInventory(LobbyInvHelper.LobbyInvType.ACHIEVEMENTS, player);

        if (!achievementsService.getCategories().isEmpty()) {
            if (page > 0) {
                inventory.setItem(45, NavItems.PREVIOUS_ARROW);
            }
            if (page < LobbyInvHelper.calculateMaxPages(achievementsService.getCategories(), categorySlots)) {
                inventory.setItem(53, NavItems.NEXT_ARROW);
            }

            List<AchievementCategory> categories;
            int firstCategory = page * categorySlots.size();
            int lastCategory = Math.min(firstCategory + categorySlots.size(), achievementsService.getCategories().size());
            categories = achievementsService.getCategories().subList(firstCategory, lastCategory);
            for (int i = 0; i < categories.size(); i++) {
                AchievementCategory category = categories.get(i);
                inventory.setItem(categorySlots.get(i), ItemHelper.createAchievementCategoryItem(category, achievementsService.getAmountDone(player, category), achievementsService.getAchievements(category).size()));
                playerCategoryMap.computeIfAbsent(player, _ -> new HashMap<>()).put(categorySlots.get(i), category);
            }
        } else {
            inventory.setItem(31, ItemHelper.createProfItem(Material.BARRIER, "§cEs gibt keine Erfolge"));
        }
        player.openInventory(inventory);
        return inventory; 
    }

    public Inventory openCategoryMenu(Player player, AchievementCategory category, int page) {
        Inventory inventory = LobbyInvHelper.createBaseInventory(LobbyInvHelper.LobbyInvType.ACHIEVEMENTS, player);
        inventory.setItem(LobbyInvHelper.LobbyInvType.ACHIEVEMENTS.slot, ItemHelper.createAchievementCategoryItem(category, achievementsService.getAmountDone(player, category), achievementsService.getAchievements(category).size()));
        if (!achievementsService.getAchievements(category).isEmpty()) {
            if (page > 0) {
                inventory.setItem(45, NavItems.PREVIOUS_ARROW);
            }
            if (page < LobbyInvHelper.calculateMaxPages(achievementsService.getAchievements(category))) {
                inventory.setItem(53, NavItems.NEXT_ARROW);
            }

            List<Achievement> achievements;
            int firstAchievement = page * LobbyInvHelper.freeSlots.size();
            int lastAchievement = Math.min(firstAchievement + LobbyInvHelper.freeSlots.size(), achievementsService.getAchievements(category).size());
            achievements = achievementsService.getAchievements(category).subList(firstAchievement, lastAchievement);
            for (int i = 0; i < achievements.size(); i++) {
                Achievement achievement = achievements.get(i);
                inventory.setItem(LobbyInvHelper.freeSlots.get(i), ItemHelper.createAchievementItem(category, achievement, player));
            }
        } else {
            inventory.setItem(31, ItemHelper.createProfItem(Material.BARRIER, "§cEs gibt keine Erfolge"));
        }
        player.openInventory(inventory);
        return inventory; 
    }
}
