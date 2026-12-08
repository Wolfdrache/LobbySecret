package com.wolfdrache.lobbysecret;

import com.wolfdrache.aseAPI.ArmorstandEditorService;
import com.wolfdrache.customggbg.api.CustomGgService;
import com.wolfdrache.lobbysecret.General.achievements.AchievementHelper;
import com.wolfdrache.lobbysecret.General.gadgets.Pets.PetManager;
import com.wolfdrache.lobbysecret.General.gadgets.Titles.TitleTimer;
import com.wolfdrache.lobbysecret.General.gadgets.customggbg.CustomGgManager;
import com.wolfdrache.lobbysecret.General.gadgets.helper.GadgetsGuiListener;
import com.wolfdrache.lobbysecret.General.gadgets.Titles.TitleManager;
import com.wolfdrache.lobbysecret.General.gadgets.Pets.PetFollowTimer;
import com.wolfdrache.lobbysecret.General.teamMenu.TeamMenuManager;
import com.wolfdrache.lobbysecret.General.teamMenu.teamui.builder.BuilderToolsGui;
import com.wolfdrache.lobbysecret.General.teamMenu.teamui.builder.EditGui;
import com.wolfdrache.lobbysecret.General.teamMenu.teamui.builder.EditRoundSelectorGui;
import com.wolfdrache.lobbysecret.leaderboard.CoinLeaderBoard;
import com.wolfdrache.lobbysecret.leaderboard.CoinUpdateListener;
import com.wolfdrache.serverapi.ApiService;
import com.wolfdrache.serverapi.coins.CoinService;
import com.wolfdrache.serverapi.gamemodes.roundManagement.RoundService;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

import com.wolfdrache.lobbysecret.Dancefloor.*;
import com.wolfdrache.lobbysecret.General.commands.*;
import com.wolfdrache.lobbysecret.General.listener.*;
import com.wolfdrache.lobbysecret.General.lobbyConfig.LobbyConfigGui;
import com.wolfdrache.lobbysecret.General.lobbyConfig.LobbyConfigManager;
import com.wolfdrache.lobbysecret.General.manager.*;
import com.wolfdrache.lobbysecret.General.timer.*;
import com.wolfdrache.lobbysecret.General.ui.*;
import com.wolfdrache.lobbysecret.General.teamMenu.teamui.*;
import com.wolfdrache.lobbysecret.LobbySecrets.*;
import com.wolfdrache.lobbysecret.LobbySecrets.helper.NpcHelper;
import com.wolfdrache.lobbysecret.LobbySecrets.listener.*;
import com.wolfdrache.lobbysecret.MinecartRoad.*;

import com.wolfdrache.friends.FriendsService;
import com.wolfdrache.party.api.PartyService;
import com.wolfdrache.serverapi.achievements.AchievementService;
import com.wolfdrache.serverapi.configuration.ConfigurationService;
import com.wolfdrache.serverapi.gamemodes.GameService;
import com.wolfdrache.serverapi.reports.ReportService;

public class LobbySecret extends JavaPlugin {

    public static LobbySecret getInstance() {
        return instance;
    }
    private static LobbySecret instance;

    private CustomGgService ggService;
    private ArmorstandEditorService aseService;

    private FileManager fileManager;
    private CoinManager coinManager;
    private SecretManager secretManager;
    private LobbyManager lobbyManager;

    private PetManager petManager;
    private PetFollowTimer petFollowTimer;
    private TitleManager titleManager;
    private TitleTimer titleTimer;
    private CustomGgManager ggManager;
    private GadgetsGuiListener gadgetsGuiListener;

    private TeamMenuManager teamMenuManager;

    private LobbyGuiListener lobbyGuiListener;
    private TeleporterGui teleporterGui;
    private TeamMenuGui teamMenuGui;
    private AdminToolsGui adminToolsGui;
    private ModSupToolsGui modSupToolsGui;
    private BuilderToolsGui builderToolsGui;
    private DevToolsGui devToolsGui;
    private OnlineStatusGui onlineStatusGui;

    private LobbyScoreBoard lobbyScoreBoard;
    private LobbyTab lobbyTab;

    private LobbyConfigGui lobbyConfigGui;
    private LobbyConfigManager lobbyConfigManager;

    private RoadManager roadManager;

    private FloorManager floorManager;
    private FloorTimer floorTimer;
    private TabTimer tabTimer;
    private BossBarTimer bossBarTimer;

    private CoinLeaderBoard coinLeaderBoard;

    @Override
    public void onEnable(){
        instance = this;

        PartyService partyService = ApiService.getPartyService();
        FriendsService friendsService = ApiService.getFriendsService();
        ReportService reportService = ApiService.getReportService();
        GameService gameService = ApiService.getGameService();
        RoundService roundService = ApiService.getRoundService();
        ConfigurationService configurationService = ApiService.getConfigurationService();
        AchievementService achievementService = ApiService.getAchievementService();
        CoinService coinService = ApiService.getCoinService();

//        coinService = setupService(CoinService.class);
//        if (coinService == null) {
//            getLogger().severe("CoinService not found! Disabling plugin.");
//            getServer().getPluginManager().disablePlugin(this);
//            return;
//        }
//
//        partyService = setupService(PartyService.class);
//        if (partyService == null) {
//            getLogger().severe("Party API service not found! Disabling plugin.");
//            getServer().getPluginManager().disablePlugin(this);
//            return;
//        }
//
//        reportService = setupService(ReportService.class);
//        if (reportService == null) {
//            getLogger().severe("ReportService not found! Disabling plugin.");
//            getServer().getPluginManager().disablePlugin(this);
//            return;
//        }
//
//        friendsService = setupService(FriendsService.class);
//        if (friendsService == null) {
//            getLogger().severe("FriendsService not found! Disabling plugin.");
//            getServer().getPluginManager().disablePlugin(this);
//            return;
//        }
//
//        gameService = setupService(GameService.class);
//        if (gameService == null) {
//            getLogger().severe("GameService not found! Disabling plugin.");
//            getServer().getPluginManager().disablePlugin(this);
//            return;
//        }
//        roundService = setupService(RoundService.class);
//        if (roundService == null) {
//            getLogger().severe("RoundService not found! Disabling plugin.");
//            getServer().getPluginManager().disablePlugin(this);
//            return;
//        }
//
//        configurationService = setupService(ConfigurationService.class);
//        if (configurationService == null) {
//            getLogger().severe("ConfigurationService not found! Disabling plugin.");
//            getServer().getPluginManager().disablePlugin(this);
//            return;
//        }
//
//        achievementService = setupService(AchievementService.class);
//        if (achievementService == null) {
//            getLogger().severe("AchievementService not found! Disabling plugin.");
//            getServer().getPluginManager().disablePlugin(this);
//            return;
//        }

        ggService = setupService(CustomGgService.class);
        if (ggService == null) {
            getLogger().severe("CustomGgService not found! Disabling plugin.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        aseService = setupService(ArmorstandEditorService.class);
        if (aseService == null) {
            getLogger().severe("ArmorstandEditorService not found! Disabling plugin.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        fileManager = new FileManager(this);
        coinManager = new CoinManager(coinService);
        coinLeaderBoard = new CoinLeaderBoard();
        secretManager = new SecretManager(fileManager, coinManager);
        
        lobbyGuiListener = new LobbyGuiListener(secretManager, friendsService, partyService, gameService, configurationService, achievementService);
        lobbyManager = new LobbyManager(fileManager);
        teleporterGui = new TeleporterGui(lobbyManager);
        teamMenuManager = new TeamMenuManager(fileManager);
        teamMenuGui = new TeamMenuGui();
        adminToolsGui = new AdminToolsGui(lobbyManager);
        modSupToolsGui = new ModSupToolsGui(reportService);
        builderToolsGui = new BuilderToolsGui(aseService);
        devToolsGui = new DevToolsGui();
        onlineStatusGui = new OnlineStatusGui(teamMenuManager);
        getServer().getPluginManager().registerEvents(lobbyGuiListener, this);
        getServer().getPluginManager().registerEvents(teamMenuGui, this);
        getServer().getPluginManager().registerEvents(adminToolsGui, this);
        getServer().getPluginManager().registerEvents(modSupToolsGui, this);
        getServer().getPluginManager().registerEvents(builderToolsGui, this);
        getServer().getPluginManager().registerEvents(new EditGui(roundService), this);
        getServer().getPluginManager().registerEvents(new EditRoundSelectorGui(roundService), this);
        getServer().getPluginManager().registerEvents(devToolsGui, this);
        getServer().getPluginManager().registerEvents(onlineStatusGui, this);
        getServer().getPluginManager().registerEvents(new LobbySecretListener(secretManager, lobbyGuiListener), this);
        getServer().getPluginManager().registerEvents(new HangingListener(lobbyManager), this);
        getServer().getPluginManager().registerEvents(new CoinUpdateListener(coinLeaderBoard), this);
        
        Location npcLocation = fileManager.getNpcLocation();
        NpcHelper.summonArmorStandNpc(npcLocation);

        roadManager = new RoadManager(fileManager);
        getServer().getPluginManager().registerEvents(new RoadListener(roadManager), this);

        floorManager = new FloorManager();
        floorTimer = floorManager.getFloorTimer();
        
        for (FloorData floor : fileManager.loadDanceFloors()) {
            floorManager.addFloor(floor);
        }
        
        floorTimer.startTimers();
        
        lobbyConfigManager = new LobbyConfigManager(fileManager, configurationService);
        lobbyConfigGui = new LobbyConfigGui(lobbyConfigManager, configurationService);

        petFollowTimer = new PetFollowTimer();
        petManager = new PetManager(lobbyManager, petFollowTimer, fileManager, coinManager);
        titleTimer = new TitleTimer();
        titleManager = new TitleManager(fileManager, titleTimer, coinManager, lobbyManager);
        ggManager = new CustomGgManager(ggService, coinManager);
        gadgetsGuiListener = new GadgetsGuiListener(petManager, titleManager, ggManager);

        lobbyScoreBoard = new LobbyScoreBoard(coinManager, lobbyConfigManager);
        lobbyTab = new LobbyTab(lobbyConfigManager, friendsService, partyService, petManager, titleManager);
        tabTimer = new TabTimer(lobbyTab, lobbyScoreBoard);

        getServer().getPluginManager().registerEvents(teleporterGui, this);
        getServer().getPluginManager().registerEvents(lobbyConfigGui, this);
        getServer().getPluginManager().registerEvents(gadgetsGuiListener, this);
        getServer().getPluginManager().registerEvents(new LobbyProtectionListener(lobbyManager, fileManager, lobbyScoreBoard, lobbyConfigManager, petManager, titleManager, teamMenuManager), this);
        getServer().getPluginManager().registerEvents(new InteractionListener(lobbyManager, teleporterGui, lobbyGuiListener, lobbyConfigGui, gadgetsGuiListener, fileManager), this);
        
        gameService.registerCommand(this, GameService.CommandType.ADMIN, new LobbyAdminCommand(lobbyManager, secretManager, fileManager), Bukkit.getPluginManager().getPermission("lobby.admin"));
        gameService.registerPluginAlias(this, "Lobby");
        getCommand("lobby").setExecutor(new LobbyCommand(lobbyManager));
        getCommand("discord").setExecutor(new DiscordCommand(fileManager));

        getCommand("teamtool").setExecutor(new TeamToolCommand());
        getCommand("teamchat").setExecutor(new TeamChatCommand());

        new LobbyBossBar(fileManager);
        bossBarTimer = new BossBarTimer();
        bossBarTimer.startBossBarTask();

        String baseReportCategory = reportService.getBaseCategoryName();
        reportService.addReason(baseReportCategory, "chat");
        reportService.addReason(baseReportCategory, "skin");
        reportService.addReason(baseReportCategory, "hacking");
        reportService.addReason(baseReportCategory, "spam");

        for (Entity entity : fileManager.getLobbySpawn().getWorld().getEntities()) {
            if (entity instanceof Player) continue;
            if (petManager.isPet(entity)) entity.remove();
            if (titleManager.isDisplayTitle(entity)) entity.remove();
        }

        AchievementHelper.init(achievementService, friendsService, coinService, secretManager, petManager, titleManager);

        getLogger().info("LobbySecret has been enabled!");
    }
    
    @Override
    public void onDisable() {
        for (Player player : secretManager.playerSecrets.keySet()) {
            secretManager.savePlayerSecrets(player);
        }

        NpcHelper.removeLastSummonedNpc();

        floorTimer.stopTimers();

        if (tabTimer != null) {
            tabTimer.stop();
            tabTimer = null;
        }

        coinLeaderBoard.despawnArmorstands();

        getLogger().info("LobbySecret has been disabled!");
    }

    private <T> T setupService(Class<T> serviceClass) {
        RegisteredServiceProvider<T> rsp =
                getServer().getServicesManager().getRegistration(serviceClass);

        if (rsp == null) {
            return null;
        }

        return rsp.getProvider();
    }
}