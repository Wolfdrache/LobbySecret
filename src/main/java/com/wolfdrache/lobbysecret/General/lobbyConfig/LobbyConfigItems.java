package com.wolfdrache.lobbysecret.General.lobbyConfig;

import com.wolfdrache.lobbysecret.LobbySecrets.ProfileItems;
import com.wolfdrache.serverapi.configuration.ConfigurationService;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import com.wolfdrache.lobbysecret.General.helper.ItemHelper;

public class LobbyConfigItems {
    public enum LobbyConfigType {
        PLAYER_VISIBILITY,
        SCOREBOARD_VISIBILITY
    }
    public interface LobbyConfigMode {
        Material getMaterial();
        String getDisplayName();
        LobbyConfigType getType();
    }
    public enum PlayerVisibility implements LobbyConfigMode {
        ALL (Material.LIME_DYE, "§aAlle sichtbar"),
        TEAM (Material.PURPLE_DYE, "§dTeammitglieder sichtbar"),
        FRIENDS (Material.GREEN_DYE, "§2Freunde sichtbar"),
        PARTY (Material.BLUE_DYE, "§9Party sichtbar"),
        PARTY_FRIENDS (Material.CYAN_DYE, "§3Party Freunde sichtbar"),
        NONE (Material.GRAY_DYE, "§7Niemand sichtbar");
        private final Material material;
        private final String displayName;
        PlayerVisibility(Material material, String displayName) {
            this.material = material;
            this.displayName = displayName;
        }
        @Override
        public Material getMaterial() {
            return material;
        }
        @Override
        public String getDisplayName() {
            return displayName;
        }
        @Override
        public LobbyConfigType getType() {
            return LobbyConfigType.PLAYER_VISIBILITY;
        }
    }

    public enum ScoreBoardVisibility implements LobbyConfigMode {
        ON (Material.LIME_DYE, "§aScoreboard sichtbar"),
        OFF (Material.GRAY_DYE, "§7Scoreboard unsichtbar");
        private final Material material;
        private final String displayName;
        ScoreBoardVisibility(Material material, String displayName) {
            this.material = material;
            this.displayName = displayName;
        }
        @Override
        public Material getMaterial() {
            return material;
        }
        @Override
        public String getDisplayName() {
            return displayName;
        }
        @Override
        public LobbyConfigType getType() {
            return LobbyConfigType.SCOREBOARD_VISIBILITY;
        }
    }

    public static final ItemStack PLAYER_VISIBILITY_ITEM = ItemHelper.createProfItem(Material.ENDER_EYE, "§eSpielersichtbarkeit");
    public static final ItemStack SCOREBOARD_VISIBILITY_ITEM = ItemHelper.createProfItem(Material.PAINTING, "§eScoreboard anzeigen");

    public static final ItemStack NOT_IMPLEMENTED_ITEM = ItemHelper.createProfItem(Material.BARRIER, "§c§lNoch nicht verfügbar");
    public static final ItemStack NOT_IMPLEMENTED_MODE = ItemHelper.createProfItem(Material.GRAY_DYE, "§cNoch nicht verfügbar");

    public static final ItemStack FRIENDS_ONLINE_STATUS_CONFIGURATION_ITEM = ItemHelper.createConfigurationIcon(ProfileItems.FRIENDS_ITEM.clone(), "§eFreunde Online Status Nachricht", ConfigurationService.ConfigurationKey.FRIEND_ONLINE_STATUS);
}
