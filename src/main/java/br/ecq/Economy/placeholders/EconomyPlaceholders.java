package br.ecq.Economy.placeholders;

import br.ecq.Economy.EcqEconomyPlugin;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class EconomyPlaceholders extends PlaceholderExpansion {

    private final EcqEconomyPlugin plugin;

    public EconomyPlaceholders(EcqEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getIdentifier() {
        return "ecqeconomy";
    }

    @Override
    public String getAuthor() {
        return "ecq";
    }

    @Override
    public String getVersion() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onRequest(OfflinePlayer player, String params) {
        if (params == null || params.isEmpty()) {
            return null;
        }

        String lower = params.toLowerCase();

        if (lower.equals("symbol")) {
            return plugin.getConfigManager().getCurrencySymbol();
        }

        if (lower.equals("currency_singular")) {
            return plugin.getConfigManager().getCurrencySingular();
        }

        if (lower.equals("currency_plural")) {
            return plugin.getConfigManager().getCurrencyPlural();
        }

        if (lower.equals("total_accounts")) {
            return String.valueOf(plugin.getAccountManager().getTotalAccounts());
        }

        if (lower.startsWith("top_name_")) {
            return getTopName(lower.replace("top_name_", ""));
        }

        if (lower.startsWith("top_balance_raw_")) {
            return getTopBalanceRaw(lower.replace("top_balance_raw_", ""));
        }

        if (lower.startsWith("top_balance_")) {
            return getTopBalance(lower.replace("top_balance_", ""));
        }

        if (lower.startsWith("balance_raw_")) {
            String targetName = params.substring("balance_raw_".length());
            return getBalanceRawForName(targetName);
        }

        if (lower.startsWith("balance_")) {
            String targetName = params.substring("balance_".length());
            return getBalanceForName(targetName);
        }

        if (lower.startsWith("rank_")) {
            String targetName = params.substring("rank_".length());
            return getRankForName(targetName);
        }

        if (lower.startsWith("has_account_")) {
            String targetName = params.substring("has_account_".length());
            return getHasAccountForName(targetName);
        }

        if (player == null) {
            return null;
        }

        switch (lower) {
            case "balance":
                return plugin.getVaultEconomy().format(plugin.getAccountManager().getBalance(player));
            case "balance_raw":
                return String.valueOf(plugin.getAccountManager().getBalance(player));
            case "rank":
                return String.valueOf(plugin.getAccountManager().getRank(player.getUniqueId()));
            case "has_account":
                return plugin.getAccountManager().hasAccount(player) ? "true" : "false";
            default:
                return null;
        }
    }

    private String getBalanceForName(String name) {
        OfflinePlayer target = Bukkit.getOfflinePlayer(name);
        return plugin.getVaultEconomy().format(plugin.getAccountManager().getBalance(target));
    }

    private String getBalanceRawForName(String name) {
        OfflinePlayer target = Bukkit.getOfflinePlayer(name);
        return String.valueOf(plugin.getAccountManager().getBalance(target));
    }

    private String getRankForName(String name) {
        OfflinePlayer target = Bukkit.getOfflinePlayer(name);
        return String.valueOf(plugin.getAccountManager().getRank(target.getUniqueId()));
    }

    private String getHasAccountForName(String name) {
        OfflinePlayer target = Bukkit.getOfflinePlayer(name);
        return plugin.getAccountManager().hasAccount(target) ? "true" : "false";
    }

    private String getTopName(String indexStr) {
        int index = parseIndex(indexStr);
        if (index <= 0) {
            return "";
        }
        List<Map.Entry<UUID, Double>> top = plugin.getAccountManager().getTopBalances(index);
        if (top.size() < index) {
            return "";
        }
        OfflinePlayer topPlayer = Bukkit.getOfflinePlayer(top.get(index - 1).getKey());
        return topPlayer.getName() != null ? topPlayer.getName() : "";
    }

    private String getTopBalance(String indexStr) {
        int index = parseIndex(indexStr);
        if (index <= 0) {
            return "0";
        }
        List<Map.Entry<UUID, Double>> top = plugin.getAccountManager().getTopBalances(index);
        if (top.size() < index) {
            return "0";
        }
        return plugin.getVaultEconomy().format(top.get(index - 1).getValue());
    }

    private String getTopBalanceRaw(String indexStr) {
        int index = parseIndex(indexStr);
        if (index <= 0) {
            return "0";
        }
        List<Map.Entry<UUID, Double>> top = plugin.getAccountManager().getTopBalances(index);
        if (top.size() < index) {
            return "0";
        }
        return String.valueOf(top.get(index - 1).getValue());
    }

    private int parseIndex(String indexStr) {
        try {
            return Integer.parseInt(indexStr);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}