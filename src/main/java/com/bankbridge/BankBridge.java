package com.bankbridge;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;

public final class BankBridge extends JavaPlugin {

    private static BankBridge instance;
    private static Economy economy;
    private static ProtocolManager protocolManager;

    @Override
    public void onEnable() {
        instance = this;  // сохраняем экземпляр для статического доступа

        if (!setupEconomy()) {
            getLogger().severe("Vault Economy not found! Disabling.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        protocolManager = ProtocolLibrary.getProtocolManager();
        if (protocolManager == null) {
            getLogger().severe("ProtocolLib not found! Disabling.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        // Регистрируем перехватчик пакетов
        protocolManager.addPacketListener(new BalanceInterceptor(this));

        getCommand("towallet").setExecutor(new ToWalletCommand());
        getCommand("tobank").setExecutor(new ToBankCommand());

        getLogger().info("BankBridge enabled.");
    }

    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) return false;
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) return false;
        economy = rsp.getProvider();
        return economy != null;
    }

    public static BankBridge getInstance() {
        return instance;
    }

    public static Economy getEconomy() {
        return economy;
    }

    public static ProtocolManager getProtocolManager() {
        return protocolManager;
    }
}