package com.wolfdrache.lobbysecret.General.helper;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import com.wolfdrache.lobbysecret.General.gadgets.Pets.Pets;
import com.wolfdrache.lobbysecret.General.gadgets.Pets.PlayerPets;
import com.wolfdrache.lobbysecret.General.gadgets.Titles.LobbyTitle;
import com.wolfdrache.lobbysecret.General.gadgets.Titles.PlayerTitles;
import com.wolfdrache.lobbysecret.leaderboard.CoinLeaderBoard;
import com.wolfdrache.serverapi.ApiService;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import com.wolfdrache.friends.FriendData;
import com.wolfdrache.helper.Helper;
import com.wolfdrache.lobbysecret.General.items.NavItems.NavMode;
import com.wolfdrache.lobbysecret.General.lobbyConfig.LobbyConfigItems.LobbyConfigMode;
import com.wolfdrache.lobbysecret.General.lobbyConfig.LobbyConfigItems.LobbyConfigType;
import com.wolfdrache.lobbysecret.General.manager.FileManager;
import com.wolfdrache.lobbysecret.LobbySecrets.models.LobbySecretData;
import com.wolfdrache.serverapi.achievements.*;
import com.wolfdrache.serverapi.achievements.Achievement.IAchievementType;
import com.wolfdrache.serverapi.configuration.ConfigurationService.ConfigurationKey;

import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Nullable;

public class ItemHelper {
    private static final NumberFormat format = NumberFormat.getInstance(Locale.GERMANY);

    private static final NamespacedKey navKey = new NamespacedKey("lobbysecret", "nav");
    private static final NamespacedKey teleportKey = new NamespacedKey("lobbysecret", "teleport");
    private static final NamespacedKey configurationKey = new NamespacedKey("lobbysecret", "configuration");
    private static final NamespacedKey lobbyConfigModeKey = new NamespacedKey("lobbysecret", "lobby_config_mode");
    private static final NamespacedKey petKey = new NamespacedKey("lobbysecret", "pet");

    public static ItemStack createFillerItem(Material material) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Helper.createComponent(" "));
            item.setItemMeta(meta);
        }
        return item;
    }
    
    public static ItemStack createNextArrow(boolean next) {
        ItemStack item = new ItemStack(Material.ARROW);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            if (next) {
                meta.displayName(Helper.createComponent("§aNächste Seite"));
            } else {
                meta.displayName(Helper.createComponent("§aVorherige Seite"));
            }
            item.setItemMeta(meta);
        }
        return item;
    }
    
    public static ItemStack createHiddenSecret(LobbySecretData secret) {
        ItemStack item = new ItemStack(Material.GRAY_DYE);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Helper.createComponent("§7???"));
            List<Component> lore = new ArrayList<>();
            lore.add(Helper.createComponent("§7Lobby-Secret Nummer #" + MessageHelper.formatNumber(secret.number())));
            lore.add(Helper.createComponent("§7Belohnung: " + Helper.formatNumber(secret.reward()) + " Coins"));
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
                item = createPlayerHead(offlinePlayer);
            }
        } else {
            item = new ItemStack(secret.material());
        }
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Helper.createComponent("§e#" + MessageHelper.formatNumber(secret.number()) + " §3" + secret.name()));
            List<Component> lore = new ArrayList<>();
            lore.add(Helper.createComponent("§7Lobby-Secret Nummer #" + MessageHelper.formatNumber(secret.number())));
            lore.add(Helper.createComponent("§7Belohnung: " + secret.reward() + " Coins"));
            meta.lore(lore);
            item.setItemMeta(meta);
        }
        Helper.hideAttributes(item);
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

    public static ItemStack createFriendHead(FriendData friendData, boolean areFriends) {
        ItemStack item = createPlayerHead(friendData.friend);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            List<Component> lore = new ArrayList<>();
            lore.add(Helper.createComponent(friendData.friend.isOnline() ? "§aOnline" : ("§cZuletzt online§8: §7" + MessageHelper.getLastOnline(friendData.friend))));
            lore.add(Helper.createComponent(areFriends ? "§7Befreundet seit: " + friendData.timeStamp : "§7Anfrage erhalten: " + friendData.timeStamp));
            meta.lore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack createPlayerHead(OfflinePlayer offlinePlayer) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        if (meta != null) {
            meta.setOwningPlayer(offlinePlayer);
                meta.displayName(Helper.createComponent(Helper.getPlayerRankName(offlinePlayer)));
            }
        head.setItemMeta(meta);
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

    public static ItemStack createProfItem(ItemStack item, String displayName) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Helper.createComponent(displayName));
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack createProfItem(Material material, String displayName) {
        return createProfItem(new ItemStack(material), displayName);
    }

    public static ItemStack createNavItem(ItemStack item, String displayName, NavMode navMode) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Helper.createComponent(displayName));
            meta.getPersistentDataContainer().set(navKey, PersistentDataType.STRING, navMode.name());
            if (navMode.isEnchanted) {
                meta.addEnchant(Enchantment.UNBREAKING, 1, true);
                meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
            }
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack createTeleporterItem(Material material, String displayName, String developer, List<String> lore, String teleport) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Helper.createComponent(displayName));
            List<String> loreList = new ArrayList<>(lore);
            if (!developer.isEmpty()) {
                loreList.add("§r§8(§7Plugin by " + developer + "§8)");
                loreList.add("");
                loreList.add("§7Bringt dich zur");
                loreList.add(displayName + "§7-§cLobby");
            }
            meta = setTeleportLore(meta, loreList);
            meta.getPersistentDataContainer().set(teleportKey, PersistentDataType.STRING, teleport);
            item.setItemMeta(meta);
        }
        return item;
    }

    private static ItemMeta setTeleportLore(ItemMeta meta, List<String> lore) {
        if (meta != null) {
            List<Component> loreList = new ArrayList<>();
            if (lore != null) {
                loreList.add(Helper.createComponent(""));
                loreList.addAll(lore.stream().map(Helper::createComponent).toList());
            }
            loreList.add(Helper.createComponent(""));
            loreList.add(Helper.createComponent("§7Klicke zum Teleportieren..."));
            meta.lore(loreList);
        }
        return meta;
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

    public static Location getTeleport(ItemStack clickedItem) {
        ItemMeta meta = clickedItem.getItemMeta();
        if (meta == null) return null;
        String teleportValue = meta.getPersistentDataContainer().get(teleportKey, PersistentDataType.STRING);
        if (teleportValue == null) return null;
        return FileManager.readLocation(teleportValue);
    }

    public static ItemStack createTeamLeaderHead(String playerName, String role) {
        OfflinePlayer player = Bukkit.getOfflinePlayer(playerName);
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        if (head.getItemMeta() instanceof SkullMeta meta) {
            meta.setOwningPlayer(player);
            meta.displayName(Helper.createComponent(role + "§7-Leitung"));
            List<Component> lore = new ArrayList<>();
            lore.add(Helper.createComponent("§4" + player.getName()));
            meta.lore(lore);
            head.setItemMeta(meta);
        }
        return head;
    }

    public static ItemStack createTeamOnlineItem() {
        ItemStack item = new ItemStack(Material.LIME_DYE);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Helper.createComponent("§7Teammitglieder online:"));
            List<Player> onlinePlayers = new ArrayList<>(Bukkit.getOnlinePlayers().stream().filter(p -> p.hasPermission("team.team")).toList());
            List<Component> lore = new ArrayList<>();
            onlinePlayers.sort(
                Comparator.comparingInt((Player player) -> {
                    if (player.hasPermission("team.admin")) return 0;
                    else if (player.hasPermission("team.mod")) return 1;
                    else if (player.hasPermission("team.sup")) return 2;
                    else if (player.hasPermission("team.dev")) return 3;
                    else if (player.hasPermission("team.builder")) return 4;
                    return 5;
                }).thenComparing(Player::getName)
            );
            for (Player onlinePlayer : onlinePlayers) {
                lore.add(Helper.createComponent(Helper.getRankColor(onlinePlayer) + onlinePlayer.getName()));
            }
            meta.lore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack createCoinItem(Player player) {
        ItemStack item = new ItemStack(Material.SUNFLOWER);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Helper.createComponent("§7Deine Coins§8:"));
            List<Component> lore = new ArrayList<>();
            lore.add(Helper.createComponent(""));

            lore.add(Helper.createComponent("§7Coins: §6" + format.format(ApiService.getCoinService().getCoins(player)) + " Coins."));
            lore.add(Helper.createComponent("§7Prozentuale Coins im Umlauf: §e" + ApiService.getCoinService().getPercentage(player) + "%"));
            lore.add(Helper.createComponent("§7Insgesamter Coin-Wert: §6" + format.format(ApiService.getCoinService().getAllTimeCoins(player)) + " Coins."));
            lore.add(Helper.createComponent("§7Prozentualer Coin-Gesamtwert: §e" + ApiService.getCoinService().getAllTimePercentage(player) + "%"));
            lore.add(Helper.createComponent("§7Coins ausgegeben: §a" + format.format(ApiService.getCoinService().getSpentCoins(player)) + " Coins."));
            lore.add(Helper.createComponent(""));
            lore.add(Helper.createComponent("§7Alle Coins im Umlauf: §6" + format.format(ApiService.getCoinService().getCoinsFromAllPlayers()) + " Coins."));
            lore.add(Helper.createComponent("§7Gesamter Coin-Wert aller Spieler: §6" + format.format(ApiService.getCoinService().getAllTimeCoinsFromAllPlayers()) + " Coins."));
            lore.add(Helper.createComponent("§7Rang: §6" + CoinLeaderBoard.getRankOfPlayerStatic(player)));
            meta.lore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack createPlayTimeItem(Player player) {
        ItemStack item = new ItemStack(Material.CLOCK);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Helper.createComponent("§7Deine Spielzeit§8:"));
            List<Component> lore = new ArrayList<>();
            long playTime = player.getStatistic(org.bukkit.Statistic.PLAY_ONE_MINUTE);
            long seconds = playTime / 20;  // Convert ticks to seconds
            long minutes = seconds / 60;
            long hours = minutes / 60;
            long days = hours / 24;
            long remainingHours = hours % 24;
            long remainingMinutes = minutes % 60;
            lore.add(Helper.createComponent("§d" + days + " §7Tage"));
            lore.add(Helper.createComponent("§d" + remainingHours + " §7Std."));
            lore.add(Helper.createComponent("§d" + remainingMinutes + " §7Min."));
            lore.add(Helper.createComponent(""));
            lore.add(Helper.createComponent("§7Spielzeit insgesamt§8:"));
            lore.add(Helper.createComponent("§d" + format.format(minutes) + " §7Min."));
            meta.lore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack createConfigurationIcon(Material material, String displayName, ConfigurationKey configurationKey) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Helper.createComponent(displayName));
            meta.getPersistentDataContainer().set(ItemHelper.configurationKey, PersistentDataType.STRING, configurationKey.name());
            item.setItemMeta(meta);
        }
        return item;
    }
    public static ItemStack createConfigurationIcon(ItemStack item, String displayName, ConfigurationKey configurationKey) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Helper.createComponent(displayName));
            meta.getPersistentDataContainer().set(ItemHelper.configurationKey, PersistentDataType.STRING, configurationKey.name());
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ConfigurationKey getConfigurationKey(ItemStack item) {
        if (item.getItemMeta() != null) {
            PersistentDataContainer container = item.getItemMeta().getPersistentDataContainer();
            if (container.has(configurationKey, PersistentDataType.STRING)) {
                return ConfigurationKey.valueOf(container.get(configurationKey, PersistentDataType.STRING));
            }
        }
        return null;
    }

    public static boolean isConfigurationItem(ItemStack clickedItem) {
        if (clickedItem == null || clickedItem.getItemMeta() == null) {
            return false;
        }
        PersistentDataContainer container = clickedItem.getItemMeta().getPersistentDataContainer();
        return container.has(configurationKey, PersistentDataType.STRING);
    }

    public static ItemStack createPartyMemberHead(Player partyMember, boolean isLeader) {
        ItemStack head = createPlayerHead(partyMember);
        if (isLeader) {
            ItemMeta meta = head.getItemMeta();
            if (meta != null) {
                List<Component> lore = new ArrayList<>();
                lore.add(Helper.createComponent("§aParty Leader"));
                meta.lore(lore);
                head.setItemMeta(meta);
            }
        }
        return head;
    }

    public static ItemStack createAchievementCategoryItem(AchievementCategory category,
            int amountDone, int size) {
        ItemStack item = new ItemStack(category.getMaterial());
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Helper.createComponent(category.getDisplayName()));
            List<Component> lore = new ArrayList<>();
            lore.add(Helper.createComponent("§7Fortschritt§8:"));
            lore.add(Helper.createComponent("§d" + Helper.formatNumber(amountDone) + " §7von §d" + Helper.formatNumber(size)));
            meta.lore(lore);
            item.setItemMeta(meta);
        }
        Helper.hideAttributes(item);
        return item;
    }

    public static ItemStack createAchievementItem(AchievementCategory category,Achievement achievement, Player player) {
        boolean completed = category.isCompleted(player, achievement);
        ItemStack item = new ItemStack(completed? achievement.getMaterial() : Material.GRAY_DYE);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Helper.createComponent(achievement.getName()));
            List<Component> lore = new ArrayList<>();
            lore.add(Helper.createComponent("§7Beschreibung§8:"));
            if (completed || !achievement.isDescriptionHidden()) {
                List<String> descriptionLines = achievement.getDescription();
                for (String line : descriptionLines) {
                    lore.add(Helper.createComponent("§d" + line));
                }
            } else {
                lore.add(Helper.createComponent("§d???"));
            }
            lore.add(Helper.createComponent(""));
            lore.add(Helper.createComponent("§7Status§8:"));
            if (completed) {
                lore.add(Helper.createComponent("§aAbgeschlossen"));
                lore.add(Helper.createComponent("§7Belohnung§8: §6" + Helper.formatNumber(achievement.getReward()) + " Coins"));
            } else {
                AchievementProgress progress = category.getProgress(player);
                int allNeeded = 0;
                int allProgress = 0;
                for (IAchievementType type : achievement.getTypes()) {
                    boolean achieved = achievement.getMaxProgress(type) <= progress.getProgress(type);
                    int needed = achievement.getMaxProgress(type);
                    int progressValue = Math.min(progress.getProgress(type), needed);
                    allNeeded += needed;
                    allProgress += progressValue;
                    String progressBar = achieved ? "§a" : "§c";
                    progressBar += Helper.formatNumber(progressValue) + "§8/§7" + Helper.formatNumber(needed) + " ";
                    int percentage = MessageHelper.getPercentage(progressValue, needed);
                    progressBar += MessageHelper.percentageBar(percentage, 10);
                    lore.add(Helper.createComponent(progressBar));
                }
                lore.add(Helper.createComponent(""));
                lore.add(Helper.createComponent("§7Gesamtfortschritt§8:"));
                int percentage = MessageHelper.getPercentage(allProgress, allNeeded);
                String overallProgressBar = MessageHelper.percentageBar(percentage, 20);
                lore.add(Helper.createComponent(overallProgressBar));
                lore.add(Helper.createComponent("§d" + percentage + "%"));
            }
            meta.lore(lore);
            item.setItemMeta(meta);
        }
        Helper.hideAttributes(item);
        return item;
    }

    public static ItemStack createLobbyConfigItem(LobbyConfigMode mode) {
        ItemStack item = new ItemStack(mode.getMaterial());
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Helper.createComponent(mode.getDisplayName()));
            meta.getPersistentDataContainer().set(lobbyConfigModeKey, PersistentDataType.STRING, mode.getType().name());
            item.setItemMeta(meta);
        }
        return item;
    }

    public static boolean isLobbyConfigItem(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        ItemMeta meta = item.getItemMeta();
        return meta.getPersistentDataContainer().has(lobbyConfigModeKey, PersistentDataType.STRING);
    }
    public static boolean isLobbyConfigItem(ItemStack item, LobbyConfigMode mode) {
        if (item == null || !item.hasItemMeta()) return false;
        ItemMeta meta = item.getItemMeta();
        return meta.getPersistentDataContainer().has(lobbyConfigModeKey, PersistentDataType.STRING) &&
               mode.getType().name().equals(meta.getPersistentDataContainer().get(lobbyConfigModeKey, PersistentDataType.STRING));
    }
    public static LobbyConfigType getLobbyConfigType(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        ItemMeta meta = item.getItemMeta();
        if (!meta.getPersistentDataContainer().has(lobbyConfigModeKey, PersistentDataType.STRING)) return null;
        return LobbyConfigType.valueOf(meta.getPersistentDataContainer().get(lobbyConfigModeKey, PersistentDataType.STRING));
    }

    public static ItemStack createPetItem(Pets pet, PlayerPets playerPets, Player player, int price) {
        ItemStack item = new ItemStack(pet.displayMaterial);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Helper.createComponent(pet.displayName));
            meta.getPersistentDataContainer().set(petKey, PersistentDataType.STRING, pet.name());
            List<Component> lore = new ArrayList<>();
            if (playerPets.selectedPet != null && playerPets.selectedPet == pet) {
                lore.add(Helper.createComponent("§aAusgewählt"));
            } else if (playerPets.boughtPets.contains(pet) || price <= 0 || player.hasPermission("lobby.allpets")) {
                lore.add(Helper.createComponent("§eFreigeschaltet"));
            } else {
                lore.add(Helper.createComponent("§7Preis§8: §6" + Helper.formatNumber(price) + " Coins"));
            }
            meta.lore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static boolean isPetItem(ItemStack item, @Nullable Pets pet) {
        if (item == null || !item.hasItemMeta()) return false;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return false;
        String petValue = meta.getPersistentDataContainer().get(petKey, PersistentDataType.STRING);
        if (petValue == null) return false;
        if (pet == null) return true;
        return petValue.equals(pet.name());
    }

    public static Pets getPetFromItem(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return null;
        String petValue = meta.getPersistentDataContainer().get(petKey, PersistentDataType.STRING);
        if (petValue == null) return null;
        return Pets.valueOf(petValue);
    }

    public static ItemStack createTitleItem(LobbyTitle title, PlayerTitles playerTitles, Player player) {
        ItemStack item = new ItemStack(title.displayMaterial);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Helper.createComponent(title.displayName));
            List<Component> lore = new ArrayList<>();
            if (playerTitles.selectedTitle != null && playerTitles.selectedTitle.id == title.id) {
                lore.add(Helper.createComponent("§aAusgewählt"));
            } else if (playerTitles.boughtTitles.contains(title) || title.price <= 0 || player.hasPermission("lobby.alltitles")) {
                lore.add(Helper.createComponent("§eFreigeschaltet"));
            } else {
                lore.add(Helper.createComponent("§7Preis§8: §6" + Helper.formatNumber(title.price) + " Coins"));
            }
            meta.lore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }
}
