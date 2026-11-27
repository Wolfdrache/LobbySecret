package com.wolfdrache.lobbysecret.General.manager;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.wolfdrache.helper.Helper;
import com.wolfdrache.lobbysecret.General.gadgets.Pets.Pets;
import com.wolfdrache.lobbysecret.General.gadgets.Pets.PlayerPets;
import com.wolfdrache.lobbysecret.General.gadgets.Titles.LobbyTitle;
import com.wolfdrache.lobbysecret.General.gadgets.Titles.PlayerTitles;
import com.wolfdrache.lobbysecret.General.teamMenu.TeamMenuItems;
import com.wolfdrache.lobbysecret.General.teamMenu.TeamMenuManager;
import org.bukkit.*;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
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
    private final File playerDataFile;
    private final File minecartRoadsFile;
    private final File danceFloorsFile;
    private final File lobbyFile;
    private final File titlesFile;
    private final File petPricesFile;

    public FileManager(LobbySecret plugin) {
        this.plugin = plugin;
        this.secretsFile = new File(plugin.getDataFolder(), "lobbysecrets.yml");
        this.playerDataFile = new File(plugin.getDataFolder(), "playersecrets.yml");
        this.minecartRoadsFile = new File(plugin.getDataFolder(), "minecartroads.yml");
        this.danceFloorsFile = new File(plugin.getDataFolder(), "dancefloors.yml");
        this.lobbyFile = new File(plugin.getDataFolder(), "lobby.yml");
        this.titlesFile = new File(plugin.getDataFolder(), "titles.yml");
        this.petPricesFile = new File(plugin.getDataFolder(), "petPrices.yml");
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

    public PlayerSecret loadPlayerSecret(OfflinePlayer player, List<LobbySecretData> allSecrets) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(playerDataFile);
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

    public void savePlayerSecret(OfflinePlayer player, PlayerSecret playerSecret) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(playerDataFile);
        String uuid = player.getUniqueId().toString();
        List<Integer> foundIds = new ArrayList<>();
        for (LobbySecretData secret : playerSecret.foundSecrets()) {
            foundIds.add(secret.number());
        }
        config.set(uuid + ".name", player.getName());
        config.set(uuid + ".found", foundIds);
        try {
            config.save(playerDataFile);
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
        if (world == null) {
            world = plugin.getServer().getWorlds().get(0);
        }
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
        world.setDifficulty(Difficulty.EASY);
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
                    Helper.hideAttributes(item);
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
        YamlConfiguration config = YamlConfiguration.loadConfiguration(playerDataFile);
        UUID uuid = player.getUniqueId();
        return config.getInt(uuid.toString() + ".playTime", player.getStatistic(Statistic.PLAY_ONE_MINUTE));
    }

    public void savePlayTime(OfflinePlayer player) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(playerDataFile);
        UUID uuid = player.getUniqueId();
        config.set(uuid.toString() + ".playTime", player.getStatistic(Statistic.PLAY_ONE_MINUTE));
        try {
            config.save(playerDataFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public PlayerLobbyConfig loadPlayerLobbyConfig(OfflinePlayer player) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(playerDataFile);
        UUID uuid = player.getUniqueId();
        String path = uuid.toString() + ".lobbySettings";
        String playerVisibilityStrg = config.getString(path + ".playerVisibility", "ALL");
        PlayerVisibility playerVisibility = PlayerVisibility.valueOf(playerVisibilityStrg);
        String scoreBoardVisibilityStrg = config.getString(path + ".scoreBoardVisibility", "ON");
        ScoreBoardVisibility scoreBoardVisibility = ScoreBoardVisibility.valueOf(scoreBoardVisibilityStrg);
        return new PlayerLobbyConfig(playerVisibility, scoreBoardVisibility );
    }

    public void savePlayerLobbyConfig(OfflinePlayer player, PlayerLobbyConfig config) {
        YamlConfiguration yamlConfig = YamlConfiguration.loadConfiguration(playerDataFile);
        UUID uuid = player.getUniqueId();
        String path = uuid.toString() + ".lobbySettings";
        yamlConfig.set(path + ".playerVisibility", config.playerVisibility.name());
        yamlConfig.set(path + ".scoreBoardVisibility", config.scoreBoardVisibility.name());
        try {
            yamlConfig.save(playerDataFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public List<LobbyTitle> loadTitles() {
        List<LobbyTitle> titles = new ArrayList<>();
        YamlConfiguration config = YamlConfiguration.loadConfiguration(titlesFile);
        ConfigurationSection section = config.getConfigurationSection("titles");
        if (section == null) {
            plugin.getLogger().warning("No titles found in titles.yml");
            return titles;
        }
        for (String key : section.getKeys(false)) {
            ConfigurationSection titleSection = section.getConfigurationSection(key);
            if (titleSection == null) {
                plugin.getLogger().warning("Invalid title configuration for key " + key);
                continue;
            }
            String title = titleSection.getString("title");
            String materialStrg = titleSection.getString("material");
            Material material = Material.getMaterial(materialStrg.toUpperCase());
            int price = titleSection.getInt("price");
            if (title == null || material == null) {
                plugin.getLogger().warning("Invalid title configuration for entry " + titleSection);
                continue;
            }
            title = title.replace("&", "§");
            titles.add(new LobbyTitle(Integer.parseInt(key), title, material, price));
        }
        return titles;
    }

    public PlayerTitles loadPlayerTitles(OfflinePlayer player, List<LobbyTitle> allTitles) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(playerDataFile);
        UUID uuid = player.getUniqueId();
        String path = uuid.toString() + ".lobbyTitles";
        List<Integer> unlockedTitleIds = config.getIntegerList(path + ".unlockedTitles");
        List<LobbyTitle> unlockedTitles = new ArrayList<>();
        for (Integer id : unlockedTitleIds) {
            for (LobbyTitle title : allTitles) {
                if (title.id == id) {
                    unlockedTitles.add(title);
                    break;
                }
            }
        }
        int selectedTitleId = config.getInt(path + ".selectedTitle", -1);
        LobbyTitle selectedTitle = null;
        for (LobbyTitle title : allTitles) {
            if (title.id == selectedTitleId) {
                selectedTitle = title;
                break;
            }
        }
        return new PlayerTitles(selectedTitle, unlockedTitles);
    }

    public void savePlayerTitles(OfflinePlayer player, PlayerTitles playerTitles) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(playerDataFile);
        UUID uuid = player.getUniqueId();
        String path = uuid.toString() + ".lobbyTitles";
        List<Integer> unlockedTitleIds = new ArrayList<>();
        for (LobbyTitle title : playerTitles.boughtTitles) {
            unlockedTitleIds.add(title.id);
        }
        config.set(path + ".unlockedTitles", unlockedTitleIds);
        if (playerTitles.selectedTitle != null) {
            config.set(path + ".selectedTitle", playerTitles.selectedTitle.id);
        } else {
            config.set(path + ".selectedTitle", -1);
        }
        try {
            config.save(playerDataFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public Integer getPetPrice(Pets pet) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(petPricesFile);
        return config.getInt("petPrices." + pet.name(), 1000);
    }

    public PlayerPets loadPlayerPets(OfflinePlayer player) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(playerDataFile);
        UUID uuid = player.getUniqueId();
        String path = uuid.toString() + ".lobbyPets";
        String selectedPetStrg = config.getString(path + ".selectedPet", null);
        Pets selectedPet = null;
        if (selectedPetStrg != null) {
            selectedPet = Pets.valueOf(selectedPetStrg);
        }
        List<String> unlockedPetStrgs = config.getStringList(path + ".unlockedPets");
        List<Pets> unlockedPets = new ArrayList<>();
        for (String petStrg : unlockedPetStrgs) {
            try {
                Pets pet = Pets.valueOf(petStrg);
                unlockedPets.add(pet);
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Invalid pet name in player data for player " + player.getName() + ": " + petStrg);
            }
        }
        return new PlayerPets(selectedPet, unlockedPets);
    }

    public void savePlayerPets(OfflinePlayer player, PlayerPets playerPets) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(playerDataFile);
        UUID uuid = player.getUniqueId();
        String path = uuid.toString() + ".lobbyPets";
        if (playerPets.selectedPet != null) {
            config.set(path + ".selectedPet", playerPets.selectedPet.name());
        } else {
            config.set(path + ".selectedPet", null);
        }
        List<String> unlockedPetStrgs = new ArrayList<>();
        for (Pets pet : playerPets.boughtPets) {
            unlockedPetStrgs.add(pet.name());
        }
        config.set(path + ".unlockedPets", unlockedPetStrgs);
        try {
            config.save(playerDataFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public TeamMenuManager.TeamMemberConfig loadTeamMemberConfig(OfflinePlayer teamMember) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(playerDataFile);
        UUID uuid = teamMember.getUniqueId();
        String path = uuid.toString() + ".teamMemberConfig.onlineStatusVisibility";
        String adminStrg = config.getString(path + ".admin", "ON");
        TeamMenuItems.JoinMessageVisibility admin = TeamMenuItems.JoinMessageVisibility.valueOf(adminStrg);
        String modStrg = config.getString(path + ".mod", "ON");
        TeamMenuItems.JoinMessageVisibility mod = TeamMenuItems.JoinMessageVisibility.valueOf(modStrg);
        String supStrg = config.getString(path + ".sup", "ON");
        TeamMenuItems.JoinMessageVisibility sup = TeamMenuItems.JoinMessageVisibility.valueOf(supStrg);
        String devStrg = config.getString(path + ".dev", "ON");
        TeamMenuItems.JoinMessageVisibility dev = TeamMenuItems.JoinMessageVisibility.valueOf(devStrg);
        String builderStrg = config.getString(path + ".builder", "ON");
        TeamMenuItems.JoinMessageVisibility builder = TeamMenuItems.JoinMessageVisibility.valueOf(builderStrg);

        return new TeamMenuManager.TeamMemberConfig(admin, mod, sup, dev, builder);
    }

    public void saveTeamMemberConfig(OfflinePlayer teamMember, TeamMenuManager.TeamMemberConfig config) {
        YamlConfiguration yamlConfig = YamlConfiguration.loadConfiguration(playerDataFile);
        UUID uuid = teamMember.getUniqueId();
        String path = uuid.toString() + ".teamMemberConfig.onlineStatusVisibility";
        yamlConfig.set(path + ".admin", config.admin.name());
        yamlConfig.set(path + ".mod", config.mod.name());
        yamlConfig.set(path + ".sup", config.sup.name());
        yamlConfig.set(path + ".dev", config.dev.name());
        yamlConfig.set(path + ".builder", config.builder.name());
        try {
            yamlConfig.save(playerDataFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
