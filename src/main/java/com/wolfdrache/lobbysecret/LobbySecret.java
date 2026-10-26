package com.wolfdrache.lobbysecret;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

import com.wolfdrache.lobbysecret.Dancefloor.*;
import com.wolfdrache.lobbysecret.General.listener.ProtectionListener;
import com.wolfdrache.lobbysecret.General.manager.*;
import com.wolfdrache.lobbysecret.LobbySecrets.*;
import com.wolfdrache.lobbysecret.LobbySecrets.commands.*;
import com.wolfdrache.lobbysecret.LobbySecrets.helper.NpcHelper;
import com.wolfdrache.lobbysecret.LobbySecrets.listener.*;
import com.wolfdrache.lobbysecret.MinecartRoad.*;

import com.wolfdrache.friends.FriendsService;
import com.wolfdrache.party.api.PartyService;
import net.milkbowl.vault.economy.Economy;

public class LobbySecret extends JavaPlugin {

    private Economy economy;
    private PartyService partyService;
    private FriendsService friendsService;

    private FileManager fileManager;
    private CoinManager coinManager;
    private SecretManager secretManager;

    private LobbyGuiListener lobbyGuiListener;

    private RoadManager roadManager;

    private FloorManager floorManager;
    private FloorTimer floorTimer;

    @Override
    public void onEnable(){
        if (!setupService(economy)) {
            getLogger().severe("Vault not found! Disabling plugin.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        if (!setupService(partyService)) {
            getLogger().severe("Party API not found! Disabling plugin.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        if (!setupService(friendsService)) {
            getLogger().severe("FriendsService not found! Disabling plugin.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        fileManager = new FileManager(this);
        coinManager = new CoinManager(economy);

        secretManager = new SecretManager(fileManager, coinManager);

        lobbyGuiListener = new LobbyGuiListener(secretManager, friendsService, partyService);

        getServer().getPluginManager().registerEvents(lobbyGuiListener, this);
        getServer().getPluginManager().registerEvents(new LobbySecretListener(secretManager, this, lobbyGuiListener), this);
        getServer().getPluginManager().registerEvents(new ProtectionListener(), this);

        getCommand("lobbysecretui").setExecutor(new LobbySecretCommand(lobbyGuiListener));
        getCommand("secrethead").setExecutor(new SecretHeadCommand());
        getCommand("npcreload").setExecutor(new NpcReloadCommand(fileManager));

        Location npcLocation = fileManager.getNpcLocation();
        NpcHelper.summonArmorStandNpc(npcLocation);
        
        roadManager = new RoadManager(fileManager);
        getServer().getPluginManager().registerEvents(new RoadListener(roadManager, this), this);
        
        floorManager = new FloorManager(this);
        floorTimer = floorManager.getFloorTimer();

        for (FloorData floor : fileManager.loadDanceFloors()) {
            floorManager.addFloor(floor);
        }

        floorTimer.startTimers();

        getLogger().info("LobbySecret has been enabled!");
    }
    
    @Override
    public void onDisable() {
        for (Player player : secretManager.playerSecrets.keySet()) {
            secretManager.savePlayerSecrets(player);
        }

        NpcHelper.removeLastSummonedNpc();

        floorTimer.stopTimers();
        getLogger().info("LobbySecret has been disabled!");
    }

    private boolean setupService(Object serviceClass) {
        RegisteredServiceProvider<?> rsp = getServer().getServicesManager().getRegistration(serviceClass.getClass());
        if (rsp == null) {
            return false;
        }

        serviceClass = rsp.getProvider();
        return true;
    }
}