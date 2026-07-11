package br.ecq.Economy.managers;

import br.ecq.Economy.EcqEconomyPlugin;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class AccountManager {

    private final EcqEconomyPlugin plugin;
    private final File dataFile;
    private final Map<UUID, Double> balances = new ConcurrentHashMap<>();

    public AccountManager(EcqEconomyPlugin plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "balances.yml");
    }

    public void load() {
        balances.clear();

        if (!dataFile.exists()) {
            return;
        }

        FileConfiguration data = YamlConfiguration.loadConfiguration(dataFile);
        if (!data.isConfigurationSection("balances")) {
            return;
        }

        for (String key : data.getConfigurationSection("balances").getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                double balance = data.getDouble("balances." + key, 0.0);
                balances.put(uuid, Math.max(0.0, balance));
            } catch (IllegalArgumentException ignored) {
                plugin.getLogger().warning("UUID invalido em balances.yml: " + key);
            }
        }
    }

    public void save() {
        FileConfiguration data = new YamlConfiguration();

        for (Map.Entry<UUID, Double> entry : balances.entrySet()) {
            data.set("balances." + entry.getKey().toString(), round(entry.getValue()));
        }

        try {
            if (!plugin.getDataFolder().exists()) {
                plugin.getDataFolder().mkdirs();
            }
            data.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Erro ao salvar balances.yml: " + e.getMessage());
        }
    }

    public boolean hasAccount(OfflinePlayer player) {
        return balances.containsKey(player.getUniqueId());
    }

    public boolean createAccount(OfflinePlayer player) {
        return createAccount(player, plugin.getConfigManager().getStartingBalance());
    }

    public boolean createAccount(OfflinePlayer player, double startingBalance) {
        UUID uuid = player.getUniqueId();
        if (balances.containsKey(uuid)) {
            return false;
        }
        balances.put(uuid, round(Math.max(0.0, startingBalance)));
        return true;
    }

    public double getBalance(OfflinePlayer player) {
        return round(balances.getOrDefault(player.getUniqueId(), 0.0));
    }

    public boolean has(OfflinePlayer player, double amount) {
        return getBalance(player) >= round(amount);
    }

    public boolean deposit(OfflinePlayer player, double amount) {
        if (amount < 0) {
            return false;
        }
        ensureAccount(player);
        UUID uuid = player.getUniqueId();
        balances.put(uuid, round(getBalance(player) + amount));
        return true;
    }

    public boolean withdraw(OfflinePlayer player, double amount) {
        if (amount < 0) {
            return false;
        }
        ensureAccount(player);
        if (!has(player, amount)) {
            return false;
        }
        UUID uuid = player.getUniqueId();
        balances.put(uuid, round(getBalance(player) - amount));
        return true;
    }

    public boolean setBalance(OfflinePlayer player, double amount) {
        if (amount < 0) {
            return false;
        }
        ensureAccount(player);
        balances.put(player.getUniqueId(), round(amount));
        return true;
    }

    public List<Map.Entry<UUID, Double>> getTopBalances(int limit) {
        List<Map.Entry<UUID, Double>> top = new ArrayList<>(balances.entrySet());
        top.sort(Comparator.comparingDouble((Map.Entry<UUID, Double> e) -> e.getValue()).reversed());
        if (limit > 0 && top.size() > limit) {
            return new ArrayList<>(top.subList(0, limit));
        }
        return top;
    }

    public int getRank(UUID uuid) {
        if (!balances.containsKey(uuid)) {
            return 0;
        }
        List<Map.Entry<UUID, Double>> top = getTopBalances(0);
        for (int i = 0; i < top.size(); i++) {
            if (top.get(i).getKey().equals(uuid)) {
                return i + 1;
            }
        }
        return 0;
    }

    public int getTotalAccounts() {
        return balances.size();
    }

    private void ensureAccount(OfflinePlayer player) {
        if (!hasAccount(player)) {
            createAccount(player);
        }
    }

    public double round(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }
}