package com.wolfdrache.lobbysecret.General.manager;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.GameRule;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.Statistic;
import org.bukkit.World;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.wolfdrache.lobbysecret.LobbySecret;
import com.wolfdrache.lobbysecret.Dancefloor.FloorData;
import com.wolfdrache.lobbysecret.Dancefloor.FloorData.FloorArea;
import com.wolfdrache.lobbysecret.General.helper.ItemHelper;
import com.wolfdrache.lobbysecret.General.lobbyConfig.LobbyConfigItems.PlayerVisibility;
import com.wolfdrache.lobbysecret.General.lobbyConfig.LobbyConfigItems.ScoreBoardVisibility;
import com.wolfdrache.lobbysecret.General.lobbyConfig.PlayerLobbyConfig;
import com.wolfdrache.lobbysecret.General.ui.LobbyBossBar.LobbyBarData;
import com.wolfdrache.lobbysecret.LobbySecrets.models.LobbySecretData;
import com.wolfdrache.lobbysecret.LobbySecrets.models.PlayerSecret;
import com.wolfdrache.lobbysecret.MinecartRoad.RoadModel;

public class FileManager {
    private final LobbySecret plugin;

    private final File secretsFile;
    private final File playerSecretsFile;
    private final File minecartRoadsFile;
    private final File danceFloorsFile;
    private final File lobbyFile;
    private final File playerTimesFile;
    private final File lobbyConfigFile;

    public FileManager(LobbySecret plugin) {
        this.plugin = plugin;
        this.secretsFile = new File(plugin.getDataFolder(), "lobbysecrets.yml");
        this.playerSecretsFile = new File(plugin.getDataFolder(), "playersecrets.yml");
        this.minecartRoadsFile = new File(plugin.getDataFolder(), "minecartroads.yml");
        this.danceFloorsFile = new File(plugin.getDataFolder(), "dancefloors.yml");
        this.lobbyFile = new File(plugin.getDataFolder(), "lobby.yml");
        this.lobbyConfigFile = new File(plugin.getDataFolder(), "lobbyconfig.yml");
        this.playerTimesFile = new File(plugin.getDataFolder(), "playerTimes.yml");
    }

    public List<LobbySecretData> loadSecrets() {
        List<LobbySecretData> secrets = new ArrayList<>();

        YamlConfiguration config = YamlConfiguration.loadConfiguration(secretsFile);
        ConfigurationSection section = config.getConfigurationSection("secrets");
        if (section != null) {
            for (String key : section.getKeys(false)) {
                int number = Integer.parseInt(key);
                ConfigurationSection secretSection = section.getConfigurationSection(key);
                if (secretSection != null) {
                    String name = secretSection.getString("name");
                    Location location = readLocation(secretSection.getString("location"));
                    location.setWorld(getSecretsWorld());
                    int reward = secretSection.getInt("reward");
                    Material material = Material.valueOf(secretSection.getString("material"));
                    String headTexture = secretSection.getString("headTexture");
                    if (headTexture != null && headTexture.isEmpty()) {
                        headTexture = null;
                    }
                    String playerName = secretSection.getString("playerName");
                    if (playerName != null && playerName.isEmpty()) {
                        playerName = null;
                    }
                    int radius = secretSection.getInt("radius");

                    secrets.add(new LobbySecretData(number, name, location, reward, material, headTexture, playerName, radius));
                }
            }
        }
        secrets.sort((a, b) -> Integer.compare(a.number(), b.number()));
        return secrets;
    }

    public static Location readLocation(String string) {
        String[] parts = string.split(" ");
        double x = Double.parseDouble(parts[0]);
        double y = Double.parseDouble(parts[1]);
        double z = Double.parseDouble(parts[2]);
        double yaw = parts.length >= 4 ? Double.parseDouble(parts[3]) : 0.0;
        double pitch = parts.length >= 5 ? Double.parseDouble(parts[4]) : 0.0;
        String worldName = parts.length >= 6 ? parts[5] : "world";
        return new Location(Bukkit.getWorld(worldName), x, y, z, (float) yaw, (float) pitch);
    }

    public PlayerSecret loadPlayerSecret(Player player, List<LobbySecretData> allSecrets) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(playerSecretsFile);
        String uuid = player.getUniqueId().toString();
        if (!config.contains(uuid)) {
            return new PlayerSecret(new ArrayList<>());
        }
        List<Integer> foundIds = config.getIntegerList(uuid + ".found");
        List<LobbySecretData> found = new ArrayList<>();
        for (Integer id : foundIds) {
            for (LobbySecretData secret : allSecrets) {
                if (secret.number() == id) {
                    found.add(secret);
                    break;
                }
            }
        }
        return new PlayerSecret(found);
    }

    public void savePlayerSecret(Player player, PlayerSecret playerSecret) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(playerSecretsFile);
        String uuid = player.getUniqueId().toString();
        List<Integer> foundIds = new ArrayList<>();
        for (LobbySecretData secret : playerSecret.foundSecrets()) {
            foundIds.add(secret.number());
        }
        config.set(uuid + ".name", player.getName());
        config.set(uuid + ".found", foundIds);
        try {
            config.save(playerSecretsFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public World getSecretsWorld() {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(secretsFile);
        String worldName = config.getString("world");
        return plugin.getServer().getWorld(worldName);
    }

    public Location getNpcLocation() {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(secretsFile);
        String locationString = config.getString("npc.location");
        if (locationString == null) {
            return null;
        }
        Location location = readLocation(locationString);
        String worldName = config.getString("npc.world");
        World world = plugin.getServer().getWorld(worldName);
        location.setWorld(world);
        return location;
    }

    public List<RoadModel> loadMinecartRoads() {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(minecartRoadsFile);
        List<RoadModel> roads = new ArrayList<>();
        List<Map<?, ?>> roadMaps = config.getMapList("roads");
        for (Map<?, ?> roadMap : roadMaps) {
            String worldName = (String) roadMap.get("worldName");
            World world = plugin.getServer().getWorld(worldName);
            Location start = readLocation((String) roadMap.get("start"));
            Location end = readLocation((String) roadMap.get("end"));
            Location button = readLocation((String) roadMap.get("button"));
            Location wrongWay = readLocation((String) roadMap.get("wrongWay"));
            start.setWorld(world);
            end.setWorld(world);
            button.setWorld(world);
            wrongWay.setWorld(world);
            roads.add(new RoadModel(start.add(0, 0.0625, 0), end.add(0, 0.0625, 0), button, wrongWay.add(0, 0.0625, 0)));
        }
        return roads;
    }

    public List<FloorData> loadDanceFloors() {
        List<FloorData> floors = new ArrayList<>();
        YamlConfiguration config = YamlConfiguration.loadConfiguration(danceFloorsFile);
        List<Map<?, ?>> floorMaps = config.getMapList("floors");
        for (Map<?, ?> floorMap : floorMaps) {
            String worldName = (String) floorMap.get("worldName");
            World world = plugin.getServer().getWorld(worldName);
            Location corner1 = readLocation((String) floorMap.get("corner1"));
            corner1.setWorld(world);
            Location corner2 = readLocation((String) floorMap.get("corner2"));
            corner2.setWorld(world);
            FloorArea floor = new FloorArea(corner1, corner2);

            Location detectioncorner1 = readLocation((String) floorMap.get("detectioncorner1"));
            detectioncorner1.setWorld(world);
            Location detectioncorner2 = readLocation((String) floorMap.get("detectioncorner2"));
            detectioncorner2.setWorld(world);
            FloorArea detection = new FloorArea(detectioncorner1, detectioncorner2);
            floors.add(new FloorData(floor, detection));
        }
        return floors;
    }

    public Location getLobbySpawn() {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(lobbyFile);
        String locationString = config.getString("lobbySpawn");
        Location location = readLocation(locationString);
        World world = plugin.getServer().getWorld(config.getString("worldName"));
        world.setAutoSave(true);
        world.setGameRule(GameRule.ANNOUNCE_ADVANCEMENTS, false);
        world.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, false);
        world.setGameRule(GameRule.DO_WEATHER_CYCLE, false);
        world.setGameRule(GameRule.DO_MOB_SPAWNING, false);
        world.setGameRule(GameRule.SPAWN_RADIUS, 0);
        world.setGameRule(GameRule.DO_FIRE_TICK, false);
        world.setGameRule(GameRule.DO_TILE_DROPS, false);
        world.setGameRule(GameRule.KEEP_INVENTORY, true);
        world.setGameRule(GameRule.DO_IMMEDIATE_RESPAWN, true);
        world.setGameRule(GameRule.DISABLE_RAIDS, true);
        world.setGameRule(GameRule.DO_INSOMNIA, false);
        world.setGameRule(GameRule.COMMAND_BLOCK_OUTPUT, false);
        world.setGameRule(GameRule.LOG_ADMIN_COMMANDS, false);
        world.setGameRule(GameRule.SHOW_DEATH_MESSAGES, false);
        world.setGameRule(GameRule.MOB_GRIEFING, false);
        world.setGameRule(GameRule.NATURAL_REGENERATION, true);
        world.setGameRule(GameRule.SEND_COMMAND_FEEDBACK, false);
        world.setGameRule(GameRule.RANDOM_TICK_SPEED, 0);
        location.setWorld(world);
        return location;
    }

    public Map<Integer, ItemStack> getTeleporterItems() {
        Map<Integer, ItemStack> items = new HashMap<>();
        YamlConfiguration config = YamlConfiguration.loadConfiguration(lobbyFile);
        ConfigurationSection section = config.getConfigurationSection("teleporterItems");
        if (section != null) {
            for (String key : section.getKeys(false)) {
                int slot = Integer.parseInt(key);
                ConfigurationSection itemSection = section.getConfigurationSection(key);
                if (itemSection != null) {
                    String materialName = itemSection.getString("material");
                    Material material = Material.getMaterial(materialName.toUpperCase());
                    if (material == null) {
                        plugin.getLogger().warning("Invalid material: " + materialName + " in teleporterItems slot " + slot);
                        continue;
                    }
                    String name = itemSection.getString("name");
                    String developer = itemSection.getString("developer");
                    List<String> lore = itemSection.getStringList("lore");
                    String teleport = itemSection.getString("teleport");
                    if (developer == null) developer = "";
                    developer = developer.replace("&", "§");
                    if (name == null) {
                        plugin.getLogger().warning("Invalid name in teleporterItems slot " + slot);
                        continue;
                    }
                    name = name.replace("&", "§");
                    if (teleport == null) {
                        Location lobbySpawn = getLobbySpawn();
                        teleport = lobbySpawn.getX() + " " + lobbySpawn.getY() + " " + lobbySpawn.getZ() + " " + lobbySpawn.getYaw() + " " + lobbySpawn.getPitch() + " " + lobbySpawn.getWorld().getName();
                    }
                    lore = lore.stream().map(s -> s.replace("&", "§")).toList();
                    ItemStack item = ItemHelper.createTeleporterItem(material, name, developer, lore, teleport);
                    items.put(slot, item);
                }
            }
        }
        return items;
    }

    public List<LobbyBarData> loadBossBars() {
        List<LobbyBarData> bossBars = new ArrayList<>();
        YamlConfiguration config = YamlConfiguration.loadConfiguration(lobbyFile);
        List<Map<?,?>> section = config.getMapList("bossBars");
        for (Map<?, ?> barMap : section) {
            if (barMap != null) {
                String text = (String) barMap.get("text");
                String colorName = (String) barMap.get("color");
                String styleName = (String) barMap.get("style");
                int time = (int) barMap.get("time");
                if (text == null || colorName == null || styleName == null) {
                    plugin.getLogger().warning("Invalid boss bar configuration for entry " + barMap);
                    continue;
                }
                text = text.replace("&", "§");
                BarColor color = BarColor.valueOf(colorName.toUpperCase());
                BarStyle style = BarStyle.valueOf(styleName.toUpperCase());
                BossBar bossBar = plugin.getServer().createBossBar(text, color, style);
                bossBars.add(new LobbyBarData(bossBar, time));
            }
        }
        return bossBars;
    }

    public void saveNewSecret(LobbySecretData secret) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(secretsFile);
        ConfigurationSection section = config.getConfigurationSection("secrets");
        if (section == null) {
            section = config.createSection("secrets");
        }

        int number = secret.number();
        String locationString = secret.location().getX() + " " + secret.location().getY() + " " + secret.location().getZ();

        ConfigurationSection secretSection = section.createSection(String.valueOf(number));
        secretSection.set("name", secret.name());
        secretSection.set("location", locationString);
        secretSection.set("reward", secret.reward());
        secretSection.set("material", secret.material() == null ? "" : secret.material().toString());
        secretSection.set("headTexture", secret.headTexture() == null ? "" : secret.headTexture());
        secretSection.set("playerName", secret.playerName() == null ? "" : secret.playerName());
        secretSection.set("radius", secret.radius());

        try {
            config.save(secretsFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public String getDiscordLink() {
        return YamlConfiguration.loadConfiguration(lobbyFile).getString("discord", "https://discord.gg/aQwCaXYTRQ");
    }

    public int getPlayTime(OfflinePlayer player) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(playerTimesFile);
        UUID uuid = player.getUniqueId();
        return config.getInt(uuid.toString() + ".playTime", player.getStatistic(Statistic.PLAY_ONE_MINUTE));
    }

    public void savePlayTime(OfflinePlayer player) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(playerTimesFile);
        UUID uuid = player.getUniqueId();
        config.set(uuid.toString() + ".playTime", player.getStatistic(Statistic.PLAY_ONE_MINUTE));
        try {
            config.save(playerTimesFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public PlayerLobbyConfig loadPlayerLobbyConfig(Player player) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(lobbyConfigFile);
        UUID uuid = player.getUniqueId();
        String playerVisibilityStrg = config.getString(uuid.toString() + ".playerVisibility", "ALL");
        PlayerVisibility playerVisibility = PlayerVisibility.valueOf(playerVisibilityStrg);
        String scoreBoardVisibilityStrg = config.getString(uuid.toString() + ".scoreBoardVisibility", "ON");
        ScoreBoardVisibility scoreBoardVisibility = ScoreBoardVisibility.valueOf(scoreBoardVisibilityStrg);
        return new PlayerLobbyConfig(playerVisibility, scoreBoardVisibility );
    }

    public void savePlayerLobbyConfig(Player player, PlayerLobbyConfig config) {
        YamlConfiguration yamlConfig = YamlConfiguration.loadConfiguration(lobbyConfigFile);
        UUID uuid = player.getUniqueId();
        yamlConfig.set(uuid.toString() + ".playerVisibility", config.playerVisibility.name());
        yamlConfig.set(uuid.toString() + ".scoreBoardVisibility", config.scoreBoardVisibility.name());
        try {
            yamlConfig.save(lobbyConfigFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
