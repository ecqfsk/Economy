package br.ecq.Economy;

import br.ecq.Economy.commands.EconomyCommand;
import br.ecq.Economy.commands.PayCommand;
import br.ecq.Economy.listeners.JoinListener;
import br.ecq.Economy.managers.AccountManager;
import br.ecq.Economy.managers.ConfigManager;
import br.ecq.Economy.placeholders.EconomyPlaceholders;
import br.ecq.Economy.vault.EcqVaultEconomy;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

public class EcqEconomyPlugin extends JavaPlugin {

    private static EcqEconomyPlugin instance;

    private ConfigManager configManager;
    private AccountManager accountManager;
    private EcqVaultEconomy vaultEconomy;

    @Override
    public void onEnable() {
        instance = this;

        if (Bukkit.getPluginManager().getPlugin("Vault") == null) {
            getLogger().severe("Vault nao encontrado! Desabilitando...");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        saveDefaultConfig();

        configManager = new ConfigManager(this);
        accountManager = new AccountManager(this);
        vaultEconomy = new EcqVaultEconomy(this);

        accountManager.load();

        getServer().getServicesManager().register(Economy.class, vaultEconomy, this, ServicePriority.Highest);

        EconomyCommand economyCommand = new EconomyCommand(this);
        getCommand("money").setExecutor(economyCommand);
        getCommand("money").setTabCompleter(economyCommand);
        getCommand("pay").setExecutor(new PayCommand(this));

        Bukkit.getPluginManager().registerEvents(new JoinListener(this), this);

        setupPlaceholders();

        long interval = configManager.getAutoSaveInterval() * 20L;
        Bukkit.getScheduler().runTaskTimerAsynchronously(this, () -> accountManager.save(), interval, interval);

        getLogger().info("EcqEconomy ativado! Integrado com Vault.");
    }

    @Override
    public void onDisable() {
        if (accountManager != null) {
            accountManager.save();
        }
        if (vaultEconomy != null) {
            getServer().getServicesManager().unregister(Economy.class, vaultEconomy);
        }
        getLogger().info("EcqEconomy desativado.");
    }

    public void reload() {
        reloadConfig();
        configManager.reload();
        accountManager.load();
    }

    public static EcqEconomyPlugin getInstance() {
        return instance;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public AccountManager getAccountManager() {
        return accountManager;
    }

    public EcqVaultEconomy getVaultEconomy() {
        return vaultEconomy;
    }

    private void setupPlaceholders() {
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new EconomyPlaceholders(this).register();
            getLogger().info("PlaceholderAPI integrado!");
        }
    }
}