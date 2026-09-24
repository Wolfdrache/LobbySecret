package com.wolfdrache.lobbysecret;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

import com.wolfdrache.lobbysecret.Dancefloor.FloorData;
import com.wolfdrache.lobbysecret.Dancefloor.FloorManager;
import com.wolfdrache.lobbysecret.Dancefloor.FloorTimer;
import com.wolfdrache.lobbysecret.General.listener.ProtectionListener;
import com.wolfdrache.lobbysecret.General.manager.CoinManager;
import com.wolfdrache.lobbysecret.General.manager.FileManager;
import com.wolfdrache.lobbysecret.LobbySecrets.LobbySecretListener;
import com.wolfdrache.lobbysecret.LobbySecrets.NpcHelper;
import com.wolfdrache.lobbysecret.LobbySecrets.SecretManager;
import com.wolfdrache.lobbysecret.LobbySecrets.commands.LobbySecretCommand;
import com.wolfdrache.lobbysecret.LobbySecrets.commands.NpcReloadCommand;
import com.wolfdrache.lobbysecret.LobbySecrets.commands.SecretHeadCommand;
import com.wolfdrache.lobbysecret.LobbySecrets.ui.LobbySecretGui;
import com.wolfdrache.lobbysecret.LobbySecrets.ui.PartyGui;
import com.wolfdrache.lobbysecret.MinecartRoad.RoadListener;
import com.wolfdrache.lobbysecret.MinecartRoad.RoadManager;

import com.wolfdrache.party.api.PartyService;
import net.milkbowl.vault.economy.Economy;

public class LobbySecret extends JavaPlugin {

    private Economy economy;
    private PartyService partyService;

    private FileManager fileManager;
    private CoinManager coinManager;
    private SecretManager secretManager;
    private LobbySecretGui lobbySecretGui;

    private PartyGui partyGui;

    private RoadManager roadManager;

    private FloorManager floorManager;
    private FloorTimer floorTimer;

    @Override
    public void onEnable(){
        if (!setupEconomy()) {
            getLogger().severe("Vault not found! Disabling plugin.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        if (!setupPartyService()) {
            getLogger().severe("Party API not found! Disabling plugin.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        fileManager = new FileManager(this);
        coinManager = new CoinManager(economy);

        secretManager = new SecretManager(fileManager, coinManager);

        lobbySecretGui = new LobbySecretGui(secretManager);
        partyGui = new PartyGui(partyService, lobbySecretGui);
        lobbySecretGui.setPartyGui(partyGui);

        getServer().getPluginManager().registerEvents(lobbySecretGui, this);
        getServer().getPluginManager().registerEvents(partyGui, this);
        getServer().getPluginManager().registerEvents(new LobbySecretListener(secretManager, lobbySecretGui, this), this);
        getServer().getPluginManager().registerEvents(new ProtectionListener(), this);

        getCommand("lobbysecretui").setExecutor(new LobbySecretCommand(lobbySecretGui));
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

    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            return false;
        }

        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return false;
        }

        economy = rsp.getProvider();
        return true;
    }

    private boolean setupPartyService() {
        RegisteredServiceProvider<PartyService> rsp = getServer().getServicesManager().getRegistration(PartyService.class);
        if (rsp == null) {
            return false;
        }

        partyService = rsp.getProvider();
        return true;
    }
}