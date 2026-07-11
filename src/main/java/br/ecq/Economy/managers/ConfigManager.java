package br.ecq.Economy.managers;

import br.ecq.Economy.EcqEconomyPlugin;
import org.bukkit.ChatColor;

public class ConfigManager {

    private final EcqEconomyPlugin plugin;

    public ConfigManager(EcqEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    public void reload() {
        plugin.reloadConfig();
    }

    public double getStartingBalance() {
        return plugin.getConfig().getDouble("starting-balance", 1000.0);
    }

    public String getCurrencySingular() {
        return plugin.getConfig().getString("currency-singular", "moeda");
    }

    public String getCurrencyPlural() {
        return plugin.getConfig().getString("currency-plural", "moedas");
    }

    public String getCurrencySymbol() {
        return plugin.getConfig().getString("currency-symbol", "$");
    }

    public String getFormat() {
        return plugin.getConfig().getString("format", "{symbol}{amount}");
    }

    public int getAutoSaveInterval() {
        return plugin.getConfig().getInt("auto-save-interval", 300);
    }

    public double getMaxPayAmount() {
        return plugin.getConfig().getDouble("max-pay-amount", 1000000.0);
    }

    public double getMinPayAmount() {
        return plugin.getConfig().getDouble("min-pay-amount", 1.0);
    }

    public String getMessage(String key) {
        String prefix = color(plugin.getConfig().getString("messages.prefix", "&6[Economia] &r"));
        String message = plugin.getConfig().getString("messages." + key, "&cMensagem nao encontrada: " + key);
        return prefix + color(message);
    }

    public String color(String text) {
        if (text == null) {
            return "";
        }
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}