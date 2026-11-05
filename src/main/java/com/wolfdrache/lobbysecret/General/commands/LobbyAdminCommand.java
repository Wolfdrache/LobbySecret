package com.wolfdrache.lobbysecret.General.commands;

import java.util.Arrays;
import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import com.wolfdrache.lobbysecret.General.helper.ItemHelper;
import com.wolfdrache.lobbysecret.General.helper.MessageHelper;
import com.wolfdrache.lobbysecret.General.manager.FileManager;
import com.wolfdrache.lobbysecret.General.manager.LobbyManager;
import com.wolfdrache.lobbysecret.LobbySecrets.SecretManager;
import com.wolfdrache.lobbysecret.LobbySecrets.helper.NpcHelper;
import com.wolfdrache.lobbysecret.LobbySecrets.models.LobbySecretData;

public class LobbyAdminCommand implements TabExecutor {
    private enum SecretItemMode {
        item, player, custom
    }

    private final LobbyManager lobbyManager;
    private final SecretManager secretManager;
    private final FileManager fileManager;

    private final List<String> subCommands = List.of("build", "newsecret", "npcreload", "secrethead");

    public LobbyAdminCommand(LobbyManager lobbyManager, SecretManager secretManager, FileManager fileManager) {
        this.lobbyManager = lobbyManager;
        this.secretManager = secretManager;
        this.fileManager = fileManager;
    }

    @Override 
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }

        if (!lobbyManager.isInLobby(player.getLocation())) {
            player.sendMessage("You are not in the lobby.");
            return true;
        }

        String subCommand = args.length > 0 ? args[0] : "";
        if (subCommand.equalsIgnoreCase("build")) {
            if (!player.hasPermission("lobby.admin.build")) {
                player.sendMessage("You do not have permission to use this command.");
                return true;
            }
            lobbyManager.toggleBuildMode(player);
        } else if (subCommand.equalsIgnoreCase("newsecret")) {
            if (!player.hasPermission("lobby.admin.newsecret")) {
                player.sendMessage("You do not have permission to use this command.");
                return true;
            }
            
            if (args.length < 9) {
                player.sendMessage("Du hast was vergessen.");
                return true;
            }
            String type = args[1];
            SecretItemMode mode;
            try {
                mode = SecretItemMode.valueOf(type.toLowerCase());
            } catch (IllegalArgumentException e) {
                player.sendMessage("Invalid secret item mode.");
                return true;
            }
            Material material = Material.PLAYER_HEAD;
            String playerName = null;
            String customTexture = null;
            switch (mode) {
                case player -> playerName = args[2];
                case custom -> customTexture = args[2].equalsIgnoreCase("none") ? null : args[2];
                case item -> material = Material.valueOf(args[2].toUpperCase());
            }
            int reward = Integer.parseInt(args[3]);
            int radius = Integer.parseInt(args[4]);
            int signX = Integer.parseInt(args[5]);
            int signY = Integer.parseInt(args[6]);
            int signZ = Integer.parseInt(args[7]);
            String name = String.join(" ", Arrays.copyOfRange(args, 8, args.length));
            int id = secretManager.getNextSecretNumber();
            Location location = new Location(null, signX, signY, signZ);
            OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(playerName);
            if (offlinePlayer != null) playerName = offlinePlayer.getUniqueId().toString();
            
            LobbySecretData newSecret = new LobbySecretData(id, name, location, reward, material, customTexture, playerName, radius);
            secretManager.addNewSecret(newSecret);
        } else if (subCommand.equalsIgnoreCase("npcreload")) {
            if (!player.hasPermission("lobby.admin.npcreload")) {
                player.sendMessage("You do not have permission to use this command.");
                return true;
            }
            
            Location npcLocation = fileManager.getNpcLocation();
            NpcHelper.removeAllSummonedNpcs();
            NpcHelper.summonArmorStandNpc(npcLocation);
            MessageHelper.sendMessage(player, "NPC reloaded successfully.");
        } else if (subCommand.equalsIgnoreCase("secrethead")) {
            if (!player.hasPermission("lobby.admin.secrethead")) {
                player.sendMessage("You do not have permission to use this command.");
                return true;
            }
            player.getInventory().addItem(ItemHelper.getSecretPresent());
            MessageHelper.sendMessage(player, "You have received the lobbysecret head.");
        }
        else {
            player.sendMessage("Unknown subcommand.");
        }
        return true;
    }
    
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return subCommands.stream()
                    .filter(sub -> sub.toLowerCase().startsWith(args[0].toLowerCase()))
                    .toList();
        }
        
        if (args.length > 1 && args[0].equalsIgnoreCase("newsecret")) {
            if (sender instanceof Player player) {
                return completeNewsecretArgs(args, player);
            }
            return completeNewsecretArgs(args, null);
        }
        
        // npcreload has no additional arguments
        
        return List.of();
    }
    
    private List<String> completeNewsecretArgs(String[] args, Player player) {
        switch (args.length) {
            case 2: // SecretItemMode
                return Arrays.stream(SecretItemMode.values())
                        .map(Enum::name)
                        .filter(mode -> mode.toLowerCase().startsWith(args[1].toLowerCase()))
                        .toList();
            
            case 3: // Depends on mode
                if (args[1].equalsIgnoreCase("item")) {
                    return Arrays.stream(Material.values())
                            .map(Material::name)
                            .filter(mat -> mat.toLowerCase().startsWith(args[2].toLowerCase()))
                            .limit(50) // Limit suggestions to avoid spam
                            .toList();
                } else if (args[1].equalsIgnoreCase("player")) {
                    return List.of(Bukkit.getOfflinePlayers()).stream()
                            .map(OfflinePlayer::getName)
                            .filter(name -> name.toLowerCase().startsWith(args[2].toLowerCase()))
                            .toList();
                } else if (args[1].equalsIgnoreCase("custom")) {
                    return List.of("none");
                }
                break;
            
            case 4: // Reward (numeric)
                return List.of("<reward>", "100", "75", "150");
            
            case 5: // Radius (numeric)
                return List.of("<radius>", "1", "2", "3");
            
            case 6: // signX (numeric)
                if (player != null) {
                    Location targetBlock = getTargetBlockLocation(player);
                    return List.of(String.valueOf(targetBlock.getBlockX()), "<signX>");
                }
                return List.of("<signX>");
            
            case 7: // signY (numeric)
                if (player != null) {
                    Location targetBlock = getTargetBlockLocation(player);
                    return List.of(String.valueOf(targetBlock.getBlockY()), "<signY>");
                }
                return List.of("<signY>");
            
            case 8: // signZ (numeric)
                if (player != null) {
                    Location targetBlock = getTargetBlockLocation(player);
                    return List.of(String.valueOf(targetBlock.getBlockZ()), "<signZ>");
                }
                return List.of("<signZ>");
            
            case 9: // Name (text)
                if (args[8] == null || args[8].isEmpty()) {
                    return List.of(args[8], "<name>");
                }
        }
        
        return List.of();
    }
    
    private Location getTargetBlockLocation(Player player) {
        var targetBlock = player.getTargetBlockExact(100);
        if (targetBlock != null) {
            return targetBlock.getLocation();
        }
        return player.getLocation();
    }
    
}
