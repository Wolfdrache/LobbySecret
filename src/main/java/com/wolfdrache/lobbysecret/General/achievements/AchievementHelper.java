package com.wolfdrache.lobbysecret.General.achievements;

import com.wolfdrache.friends.FriendsService;
import com.wolfdrache.lobbysecret.General.gadgets.Pets.PetManager;
import com.wolfdrache.lobbysecret.General.gadgets.Pets.Pets;
import com.wolfdrache.lobbysecret.General.gadgets.Titles.TitleManager;
import com.wolfdrache.lobbysecret.LobbySecrets.SecretManager;
import com.wolfdrache.serverapi.achievements.Achievement;
import com.wolfdrache.serverapi.achievements.AchievementCategory;
import com.wolfdrache.serverapi.achievements.AchievementService;
import com.wolfdrache.serverapi.coins.CoinService;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Set;
import java.util.function.Function;

public class AchievementHelper {
    private static AchievementService achievementService;
    private static FriendsService friendsService;
    private static CoinService coinService;
    private static SecretManager secretManager;
    private static PetManager petManager;
    private static TitleManager titleManager;

    public enum AchievementType implements Achievement.IAchievementType {
        FRIEND(p -> friendsService.getFriendCount(p)),
        COINS(p -> coinService.getCoins(p)),
        COINS_SPENT(p -> coinService.getSpentCoins(p)),
        COIN_VALUE(p -> coinService.getAllTimeCoins(p)),
        SECRETS(p -> secretManager.getPlayerSecrets(p).foundSecrets().size()),
        TRAIN(null),
        PETS(p -> petManager.getAmountBoughtPets(p)),
        TITLES(p -> titleManager.getAmountBoughtTitle(p));

        private final @Nullable Function<OfflinePlayer, Integer> syncFunction;
        AchievementType (@Nullable Function<OfflinePlayer, Integer> syncFunction) {
            this.syncFunction = syncFunction;
        }
        @Override
        public String getName() {
            return this.name();
        }
        @Override
        public @Nullable Function<OfflinePlayer, Integer> getSyncFunction() {
            return this.syncFunction;
        }
    }

    private static AchievementCategory achievementCategory;

    public static void init(AchievementService achievementService, FriendsService friendsService, CoinService coinService, SecretManager secretManager, PetManager petManager, TitleManager titleManager) {
        AchievementHelper.achievementService = achievementService;
        AchievementHelper.friendsService = friendsService;
        AchievementHelper.coinService = coinService;
        AchievementHelper.secretManager = secretManager;
        AchievementHelper.petManager = petManager;
        AchievementHelper.titleManager = titleManager;

        int id = 1;
        Achievement iLikeTrains = new Achievement(id++, "§7Ich mag Züge!", "Fahre 100x mit der Lobby-Bahn.", Material.MINECART, Map.of(AchievementType.TRAIN, () -> 100), 100);

        Achievement coins500 = new Achievement(id++, "§6Coins-Sammler 500", "Sammle 500 Coins.", Material.GOLD_INGOT, Map.of(AchievementType.COINS, () -> 500), 100);
        Achievement coins1000 = new Achievement(id++, "§6Coins-Sammler 1.000", "Sammle 1.000 Coins.", Material.DIAMOND, Map.of(AchievementType.COINS, () -> 1000), 200);
        Achievement coins10000 = new Achievement(id++, "§6Coins-Sammler 10.000", "Sammle 10.000 Coins.", Material.NETHERITE_INGOT, Map.of(AchievementType.COINS, () -> 10000), 500);
        Achievement coins100000 = new Achievement(id++, "§6Coins-Sammler 100.000", "Sammle 100.000 Coins.", Material.NETHER_STAR, Map.of(AchievementType.COINS, () -> 100000), 1000);

        Achievement spentCoins500 = new Achievement(id++, "§6Coins-Ausgeber 500", "Gib 500 Coins aus.", Material.GOLD_INGOT, Map.of(AchievementType.COINS_SPENT, () -> 500), 100);
        Achievement spentCoins1000 = new Achievement(id++, "§6Coins-Ausgeber 1.000", "Gib 1.000 Coins aus.", Material.GOLD_INGOT, Map.of(AchievementType.COINS_SPENT, () -> 1000), 100);
        Achievement spentCoins5000 = new Achievement(id++, "§6Coins-Ausgeber 5.000", "Gib 5.000 Coins aus.", Material.GOLD_INGOT, Map.of(AchievementType.COINS_SPENT, () -> 5000), 100);
        Achievement spentCoins10000 = new Achievement(id++, "§6Coins-Ausgeber 10.000", "Gib 10.000 Coins aus.", Material.GOLD_INGOT, Map.of(AchievementType.COINS_SPENT, () -> 10000), 100);

        Achievement coinValue5000 = new Achievement(id++, "§6Coin-Wert 5.000", "Erreiche einen Gesamtwert von 5.000 Coins.", Material.GOLD_INGOT, Map.of(AchievementType.COIN_VALUE, () -> 5000), 100);
        Achievement coinValue10000 = new Achievement(id++, "§6Coin-Wert 10.000", "Erreiche einen Gesamtwert von 10.000 Coins.", Material.GOLD_INGOT, Map.of(AchievementType.COIN_VALUE, () -> 10000), 100);
        Achievement coinValue50000 = new Achievement(id++, "§6Coin-Wert 50.000", "Erreiche einen Gesamtwert von 50.000 Coins.", Material.GOLD_INGOT, Map.of(AchievementType.COIN_VALUE, () -> 50000), 100);
        Achievement coinValue100000 = new Achievement(id++, "§6Coin-Wert 100.000", "Erreiche einen Gesamtwert von 100.000 Coins.", Material.GOLD_INGOT, Map.of(AchievementType.COIN_VALUE, () -> 100000), 100);
        Achievement coinValue500000 = new Achievement(id++, "§6Coin-Wert 500.000", "Erreiche einen Gesamtwert von 500.000 Coins.", Material.GOLD_INGOT, Map.of(AchievementType.COIN_VALUE, () -> 500000), 100);

        Achievement friend1 = new Achievement(id++, "§aIch hab Freunde", "Füge 1 Freund hinzu.", Material.PIGLIN_HEAD, Map.of(AchievementType.FRIEND, () -> 1), 100);
        Achievement friendsMaxed = new Achievement(id++, "§2Ich bin beliebt", "Erreiche das Limit der Freundesliste.", Material.PLAYER_HEAD, Map.of(AchievementType.FRIEND, friendsService::getMaxFriends), 500);

        Achievement secrets10 = new Achievement(id++, "§3Das war versteckt", "Finde 10 Lobby-Secrets.", Material.TOTEM_OF_UNDYING, Map.of(AchievementType.SECRETS, () -> 10), 100);
        Achievement allSecrets = new Achievement(id++, "§5Ich kenne die gesamte Lobby?", "Finde alle Lobby-Secrets.", Material.TOTEM_OF_UNDYING, Map.of(AchievementType.SECRETS, secretManager.secrets::size), 1000);

        Achievement firstPet = new Achievement(id++, "§dIch hab ein Haustier!", "Kaufe dein erstes Haustier.", Material.PARROT_SPAWN_EGG, Map.of(AchievementType.PETS, () -> 1), 100);
        Achievement allPets = new Achievement(id++, "§dIch hab alle Haustiere!", "Kaufe alle Haustiere.", Material.PARROT_SPAWN_EGG, Map.of(AchievementType.PETS, petManager::getAmountBuyablePets), 100);

        Achievement firstTitle = new Achievement(id++, "§bIch hab einen Titel!", "Kaufe deinen ersten Titel.", Material.NAME_TAG, Map.of(AchievementType.TITLES, () -> 1), 100);
        Achievement allTitles = new Achievement(id++, "§bIch hab alle Titel!", "Kaufe alle Titel.", Material.NAME_TAG, Map.of(AchievementType.TITLES, titleManager::getAmountBuyableTitle), 100);

        achievementCategory = achievementService.registerAchievementCategory("Lobby", Material.NETHER_STAR, "§3§lLobby", Set.of(AchievementType.values()));
        achievementService.registerAchievement(iLikeTrains, achievementCategory);

        achievementService.registerAchievement(coins500, achievementCategory);
        achievementService.registerAchievement(coins1000, achievementCategory);
        achievementService.registerAchievement(coins10000, achievementCategory);
        achievementService.registerAchievement(coins100000, achievementCategory);

        achievementService.registerAchievement(spentCoins500, achievementCategory);
        achievementService.registerAchievement(spentCoins1000, achievementCategory);
        achievementService.registerAchievement(spentCoins5000, achievementCategory);
        achievementService.registerAchievement(spentCoins10000, achievementCategory);

        achievementService.registerAchievement(coinValue5000, achievementCategory);
        achievementService.registerAchievement(coinValue10000, achievementCategory);
        achievementService.registerAchievement(coinValue50000, achievementCategory);
        achievementService.registerAchievement(coinValue100000, achievementCategory);
        achievementService.registerAchievement(coinValue500000, achievementCategory);

        achievementService.registerAchievement(friend1, achievementCategory);
        achievementService.registerAchievement(friendsMaxed, achievementCategory);

        achievementService.registerAchievement(secrets10, achievementCategory);
        achievementService.registerAchievement(allSecrets, achievementCategory);

        achievementService.registerAchievement(firstPet, achievementCategory);
        achievementService.registerAchievement(allPets, achievementCategory);

        achievementService.registerAchievement(firstTitle, achievementCategory);
        achievementService.registerAchievement(allTitles, achievementCategory);
    }

    public static void UpdateAchievementProgress(OfflinePlayer player, int progress, AchievementType achievementType) {
        achievementService.updateAchievementTypeProgress(player, achievementCategory, achievementType, progress);
    }
}
