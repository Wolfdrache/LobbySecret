package com.wolfdrache.lobbysecret;

import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

import com.wolfdrache.lobbysecret.commands.LobbySecretCommand;
import com.wolfdrache.lobbysecret.listener.ConnectionListener;
import com.wolfdrache.lobbysecret.listener.LobbySecretListener;
import com.wolfdrache.lobbysecret.manager.CoinManager;
import com.wolfdrache.lobbysecret.manager.FileManager;
import com.wolfdrache.lobbysecret.manager.SecretManager;
import com.wolfdrache.lobbysecret.ui.LobbySecretGui;

import net.milkbowl.vault.economy.Economy;

public class LobbySecret extends JavaPlugin {

    private Economy economy;

    private FileManager fileManager;
    private CoinManager coinManager;
    private SecretManager secretManager;

    private LobbySecretGui lobbySecretGui;

    @Override
    public void onEnable(){
        if (!setupEconomy()) {
            getLogger().severe("Vault not found! Disabling plugin.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        fileManager = new FileManager(this);
        coinManager = new CoinManager(economy);

        secretManager = new SecretManager(fileManager, coinManager);

        lobbySecretGui = new LobbySecretGui(secretManager);

        getServer().getPluginManager().registerEvents(lobbySecretGui, this);
        getServer().getPluginManager().registerEvents(new LobbySecretListener(secretManager), this);
        getServer().getPluginManager().registerEvents(new ConnectionListener(secretManager), this);

        getCommand("lobbysecretui").setExecutor(new LobbySecretCommand(lobbySecretGui));

        getLogger().info("LobbySecret has been enabled!");
    }
    
    @Override
    public void onDisable() {
        for (Player player : secretManager.playerSecrets.keySet()) {
            secretManager.savePlayerSecrets(player);
        }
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
}