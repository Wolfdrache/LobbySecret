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
import com.wolfdrache.serverapi.gamemodes.GameCmdCategory;
import com.wolfdrache.serverapi.gamemodes.GmLeaderboardCommand;
import com.wolfdrache.serverapi.gamemodes.GmStatsCommand;
import com.wolfdrache.serverapi.reports.ReportCategory;
import com.wolfdrache.serverapi.reports.ReportService;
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

import com.wolfdrache.serverapi.gamemodes.GameService;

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
        coinManager = new CoinManager();
        coinLeaderBoard = new CoinLeaderBoard();
        secretManager = new SecretManager(fileManager, coinManager);

        GameService gameService = ApiService.getGameService();
        GameCmdCategory coinCategory = gameService.registerCommandCategory("Coins", this);
        gameService.registerCommand(coinCategory, GameService.CommandType.STATS, new GmStatsCommand(coinLeaderBoard));
        gameService.registerCommand(coinCategory, GameService.CommandType.LEADERBOARD, new GmLeaderboardCommand(coinLeaderBoard, "§6§lCoins"));
        
        lobbyGuiListener = new LobbyGuiListener(secretManager);
        lobbyManager = new LobbyManager(fileManager);
        teleporterGui = new TeleporterGui(lobbyManager);
        teamMenuManager = new TeamMenuManager(fileManager);
        teamMenuGui = new TeamMenuGui();
        adminToolsGui = new AdminToolsGui(lobbyManager);
        modSupToolsGui = new ModSupToolsGui();
        builderToolsGui = new BuilderToolsGui(aseService);
        devToolsGui = new DevToolsGui();
        onlineStatusGui = new OnlineStatusGui(teamMenuManager);
        getServer().getPluginManager().registerEvents(lobbyGuiListener, this);
        getServer().getPluginManager().registerEvents(teamMenuGui, this);
        getServer().getPluginManager().registerEvents(adminToolsGui, this);
        getServer().getPluginManager().registerEvents(modSupToolsGui, this);
        getServer().getPluginManager().registerEvents(builderToolsGui, this);
        getServer().getPluginManager().registerEvents(new EditGui(), this);
        getServer().getPluginManager().registerEvents(new EditRoundSelectorGui(), this);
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
        
        lobbyConfigManager = new LobbyConfigManager(fileManager);
        lobbyConfigGui = new LobbyConfigGui(lobbyConfigManager);

        petFollowTimer = new PetFollowTimer();
        petManager = new PetManager(lobbyManager, petFollowTimer, fileManager, coinManager);
        titleTimer = new TitleTimer();
        titleManager = new TitleManager(fileManager, titleTimer, coinManager, lobbyManager);
        ggManager = new CustomGgManager(ggService, coinManager);
        gadgetsGuiListener = new GadgetsGuiListener(petManager, titleManager, ggManager);

        lobbyScoreBoard = new LobbyScoreBoard(coinManager, lobbyConfigManager);
        lobbyTab = new LobbyTab(lobbyConfigManager, petManager, titleManager);
        tabTimer = new TabTimer(lobbyTab, lobbyScoreBoard);

        getServer().getPluginManager().registerEvents(teleporterGui, this);
        getServer().getPluginManager().registerEvents(lobbyConfigGui, this);
        getServer().getPluginManager().registerEvents(gadgetsGuiListener, this);
        getServer().getPluginManager().registerEvents(new LobbyProtectionListener(lobbyManager, fileManager, lobbyScoreBoard, lobbyConfigManager, petManager, titleManager, teamMenuManager), this);
        getServer().getPluginManager().registerEvents(new InteractionListener(lobbyManager, teleporterGui, lobbyGuiListener, lobbyConfigGui, gadgetsGuiListener, fileManager), this);

        GameCmdCategory lobbyCategory = gameService.registerCommandCategory("Lobby", this);
        gameService.registerCommand(lobbyCategory, GameService.CommandType.ADMIN, new LobbyAdminCommand(lobbyManager, secretManager, fileManager), Bukkit.getPluginManager().getPermission("lobby.admin"));
        getCommand("lobby").setExecutor(new LobbyCommand(lobbyManager));
        getCommand("discord").setExecutor(new DiscordCommand(fileManager));

        getCommand("teamtool").setExecutor(new TeamToolCommand());
        getCommand("teamchat").setExecutor(new TeamChatCommand());

        new LobbyBossBar(fileManager);
        bossBarTimer = new BossBarTimer();
        bossBarTimer.startBossBarTask();

        ReportService reportService = ApiService.getReportService();
        ReportCategory baseReportCategory = reportService.getBaseCategory();
        reportService.addReason(baseReportCategory, "chat");
        reportService.addReason(baseReportCategory, "skin");
        reportService.addReason(baseReportCategory, "hacking");
        reportService.addReason(baseReportCategory, "spam");

        for (Entity entity : fileManager.getLobbySpawn().getWorld().getEntities()) {
            if (entity instanceof Player) continue;
            if (petManager.isPet(entity)) entity.remove();
            if (titleManager.isDisplayTitle(entity)) entity.remove();
        }

        AchievementHelper.init(secretManager, petManager, titleManager);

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